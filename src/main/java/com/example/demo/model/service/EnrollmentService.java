package com.example.demo.model.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.TreeSet;
import java.util.List;
import com.example.demo.model.domain.*;
import com.example.demo.model.repository.*;
import com.example.demo.model.dto.SeatMessage;
import com.example.demo.model.dto.Notification;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher eventPublisher;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, PostRepository postRepository,
                             MemberRepository memberRepository, ApplicationEventPublisher eventPublisher) {
        this.enrollmentRepository = enrollmentRepository;
        this.postRepository = postRepository;
        this.memberRepository = memberRepository;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("isAuthenticated()")
    public List<Enrollment> findMine(String username) {
        return enrollmentRepository.findByMember_UsernameOrderByIdDesc(username);
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public int confirm(String username, Collection<Long> postIds) {
        if (postIds == null || postIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("모집글 번호는 양의 정수로 입력하세요.");
        }
        // [13주차 연습] 모든 요청이 같은 순서로 잠그도록 정렬하고 중복 번호도 제거한다.
        var ids = new TreeSet<>(postIds);
        if (ids.isEmpty()) throw new IllegalStateException("바구니가 비어 있습니다.");
        Member member = memberRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalStateException("회원이 존재하지 않습니다."));
        for (Long id : ids) {
            Post post = postRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalStateException("삭제된 모집글이 바구니에 있습니다."));
            if (!post.isRecruit()) throw new IllegalStateException("모집글이 아닙니다 : " + post.getTitle());
            if (enrollmentRepository.existsByMemberAndPost(member, post)) {
                throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle());
            }
            if (post.isFull()) throw new IllegalStateException("정원이 마감되었습니다 : " + post.getTitle());
            Enrollment enrollment = new Enrollment();
            enrollment.setMember(member);
            enrollment.setPost(post);
            enrollment.setCreatedAt(LocalDateTime.now());
            try {
                // UNIQUE 검사를 트랜잭션 안에서 실행하여 중복 오류를 안내로 바꾼다.
                enrollmentRepository.saveAndFlush(enrollment);
            } catch (DataIntegrityViolationException exception) {
                throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle(), exception);
            }
            post.setAppliedCount(post.getAppliedCount() + 1);
            postRepository.save(post);
            eventPublisher.publishEvent(SeatMessage.from(post));
            String writer = post.getAuthor().getUsername();
            if (!writer.equals(username)) {
                eventPublisher.publishEvent(new Notification(writer,
                    member.getName() + "님이 '" + post.getTitle() + "' 에 신청했습니다. ("
                    + post.getAppliedCount() + "/" + post.getCapacity() + ")", post.getId()));
            }
        }
        return ids.size();
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public void cancel(Long id) {
        Long postId = enrollmentRepository.findPostIdById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역이 존재하지 않습니다."));
        // 신청과 동일하게 모집글 → 신청 내역 순서로 잠근다. 인원 변경과 이중 취소를 보호한다.
        Post post = postRepository.findByIdForUpdate(postId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "모집글이 존재하지 않습니다."));
        Enrollment enrollment = enrollmentRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역이 존재하지 않습니다."));
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!enrollment.getMember().getUsername().equals(username)) {
            throw new AccessDeniedException("본인의 신청만 취소할 수 있습니다.");
        }
        if (post.getAppliedCount() <= 0) throw new IllegalStateException("신청 인원을 확인할 수 없습니다.");
        enrollmentRepository.delete(enrollment);
        post.setAppliedCount(post.getAppliedCount() - 1);
        eventPublisher.publishEvent(SeatMessage.from(post));
        String writer = post.getAuthor().getUsername();
        if (!writer.equals(username)) {
            eventPublisher.publishEvent(new Notification(writer,
                enrollment.getMember().getName() + "님이 '" + post.getTitle()
                + "' 신청을 취소했습니다.", post.getId()));
        }
    }
}
