package com.example.demo;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.IntConsumer;
import com.example.demo.model.domain.*;
import com.example.demo.model.repository.*;
import com.example.demo.model.service.EnrollmentService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConcurrentEnrollmentTests {
    @Autowired EnrollmentService service;
    @Autowired PostRepository posts;
    @Autowired MemberRepository members;
    @Autowired EnrollmentRepository enrollments;
    @Autowired PlatformTransactionManager manager;
    @Autowired PasswordEncoder encoder;
    @Autowired MockMvc mvc;
    final List<Member> users = new ArrayList<>();
    final List<Long> postIds = new ArrayList<>();
    TransactionTemplate tx;
    Post d, e, f, g, normal;

    @BeforeEach void setup() {
        tx = new TransactionTemplate(manager);
        String hash = encoder.encode("test-password");
        tx.executeWithoutResult(status -> {
            for (int i = 0; i < 30; i++) {
                Member m = new Member(); m.setUsername("concurrent-" + i); m.setName("동시성 회원 " + i);
                m.setPassword(hash); m.setRole("USER"); users.add(members.save(m));
            }
            d = seedPost("정원 1", 1); e = seedPost("정원 5", 5);
            f = seedPost("F", 30); g = seedPost("G", 30); normal = seedPost("일반 글", null);
        });
    }

    @AfterEach void cleanup() {
        SecurityContextHolder.clearContext();
        tx.executeWithoutResult(status -> {
            enrollments.deleteAll(enrollments.findAll().stream().filter(e -> postIds.contains(e.getPost().getId())).toList());
            posts.deleteAllById(postIds); members.deleteAll(users);
        });
    }

    @Test void thirtyApplicantsForOneSeat() throws Exception {
        assertResults(race(30, i -> service.confirm(users.get(i).getUsername(), List.of(d.getId()))), 1, 29);
        assertCounts(d, 1);
    }

    @Test void thirtyApplicantsForFiveSeats() throws Exception {
        assertResults(race(30, i -> service.confirm(users.get(i).getUsername(), List.of(e.getId()))), 5, 25);
        assertCounts(e, 5);
    }

    @Test void sameApplicantFiveTimes() throws Exception {
        assertResults(race(5, i -> service.confirm(users.get(0).getUsername(), List.of(e.getId()))), 1, 4);
        assertCounts(e, 1);
    }

    @Test void reverseOrderCartsAllSucceedWithoutDeadlock() throws Exception {
        assertResults(race(30, i -> service.confirm(users.get(i).getUsername(),
            i % 2 == 0 ? List.of(f.getId(), g.getId()) : List.of(g.getId(), f.getId()))), 30, 0);
        assertCounts(f, 30); assertCounts(g, 30);
    }

    @Test void applicationAndCancellationKeepCountsConsistent() throws Exception {
        login(0); service.confirm(users.get(0).getUsername(), List.of(e.getId()));
        long enrollmentId = enrollments.findAll().getFirst().getId();
        var results = race(2, i -> {
            if (i == 0) service.cancel(enrollmentId);
            else service.confirm(users.get(1).getUsername(), List.of(e.getId()));
        });
        assertResults(results, 2, 0); assertCounts(e, 1);
    }

    @Test void concurrentCancellationOfSameEnrollmentOnlyDecrementsOnce() throws Exception {
        login(0); service.confirm(users.get(0).getUsername(), List.of(e.getId()));
        long enrollmentId = enrollments.findAll().getFirst().getId();
        // 같은 계정으로 두 요청을 보내고 하나만 성공하는지 확인한다.
        var results = race(2, i -> {
            login(0); service.cancel(enrollmentId);
        });
        assertThat(results.stream().filter(Objects::isNull).count()).isEqualTo(1);
        assertThat(results.stream().filter(Objects::nonNull).toList()).allMatch(ex ->
            ex instanceof org.springframework.web.server.ResponseStatusException r && r.getStatusCode().value() == 404);
        assertCounts(e, 0);
    }

    @Test void apiAuthenticationConflictAndValidation() throws Exception {
        mvc.perform(post("/api/enrollments").param("postIds", d.getId().toString())).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/enrollments").header("Authorization", basic(0, "wrong"))
            .param("postIds", d.getId().toString())).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/enrollments").header("Authorization", basic(0, "test-password"))
            .param("postIds", d.getId() + "," + d.getId())).andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value(users.get(0).getUsername()));
        for (int i : List.of(0, 1)) {
            mvc.perform(post("/api/enrollments").header("Authorization", basic(i, "test-password"))
                .param("postIds", d.getId().toString())).andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").isString());
        }
        mvc.perform(post("/api/enrollments").header("Authorization", basic(0, "test-password"))
            .param("postIds", normal.getId().toString())).andExpect(status().isConflict());
        for (String bad : List.of("0", "-1", "abc", ",")) {
            mvc.perform(post("/api/enrollments").header("Authorization", basic(0, "test-password"))
                .param("postIds", bad)).andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/enrollments").header("Authorization", basic(0, "test-password")))
            .andExpect(status().isBadRequest());
    }

    @Test void laterFailureRollsBackEarlierLockedApplication() {
        login(0); service.confirm(users.get(0).getUsername(), List.of(g.getId()));
        assertThatThrownBy(() -> service.confirm(users.get(0).getUsername(), List.of(g.getId(), f.getId())))
            .isInstanceOf(IllegalStateException.class);
        assertCounts(f, 0); assertCounts(g, 1);
    }

    private List<Throwable> race(int n, IntConsumer action) throws Exception {
        var ready = new CountDownLatch(n); var start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(n);
        try {
            var futures = new ArrayList<Future<Throwable>>();
            for (int i = 0; i < n; i++) {
                final int index = i;
                futures.add(executor.submit(() -> {
                    ready.countDown(); start.await(); login(index);
                    try { action.accept(index); return null; }
                    catch (Throwable ex) { return ex; }
                    finally { SecurityContextHolder.clearContext(); }
                }));
            }
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue(); start.countDown();
            var results = new ArrayList<Throwable>();
            for (var future : futures) results.add(future.get(30, TimeUnit.SECONDS));
            return results;
        } finally { start.countDown(); executor.shutdownNow(); assertThat(executor.awaitTermination(10, TimeUnit.SECONDS)).isTrue(); }
    }
    private void assertResults(List<Throwable> results, int success, int conflict) {
        assertThat(results.stream().filter(Objects::isNull).count()).isEqualTo(success);
        assertThat(results.stream().filter(Objects::nonNull).toList()).hasSize(conflict)
            .allMatch(ex -> ex instanceof IllegalStateException);
    }
    private void assertCounts(Post p, int expected) {
        assertThat(posts.findById(p.getId()).orElseThrow().getAppliedCount()).isEqualTo(expected);
        var rows = enrollments.findAll().stream().filter(e -> e.getPost().getId().equals(p.getId())).toList();
        assertThat(rows).hasSize(expected);
        assertThat(rows.stream().map(e -> e.getMember().getId()).distinct().count()).isEqualTo(expected);
    }
    private void login(int i) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
            users.get(i).getUsername(), "unused", AuthorityUtils.createAuthorityList("ROLE_USER")));
    }
    private String basic(int i, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((users.get(i).getUsername() + ":" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    private Post seedPost(String title, Integer capacity) {
        Post p = new Post(); p.setTitle(title); p.setContent("동시성 테스트"); p.setAuthor(users.getFirst());
        p.setCapacity(capacity); p.setCreatedAt(LocalDateTime.now()); posts.save(p); postIds.add(p.getId()); return p;
    }
}
