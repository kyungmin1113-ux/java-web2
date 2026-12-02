# 자바웹프로그래밍 | 2~13주차 실습 기록

**성결대학교 미디어소프트웨어학과 · 20230968 기경민**

개인 포트폴리오에서 MySQL 연동, 로그인·권한 관리, REST API, 게시판·댓글, 모집글·신청 바구니, WebSocket 실시간 알림과 동시성 제어까지 확장한 Spring Boot 프로젝트입니다. 주차별 구현 내용, 연습문제와 실제 실행 화면을 한 페이지에 정리했습니다.

[2주차](#week-02) · [3주차](#week-03) · [4주차](#week-04) · [5주차](#week-05) · [6주차](#week-06) · [7주차](#week-07) · [9주차](#week-09) · [10주차](#week-10) · [11주차](#week-11) · [12주차](#week-12) · [13주차](#week-13) · [실행 방법](#run)

| 개발 환경 | 구성 |
| --- | --- |
| 서버 | Java 26 · Spring Boot 4.1.1 · Maven |
| 화면·실시간 | Thymeleaf · Bootstrap 5 · Bootstrap Icons · JavaScript fetch · WebSocket/STOMP |
| 데이터·보안 | MySQL `spring` · Spring Data JPA · Spring Security · BCrypt |
| 테스트 | JUnit · MockMvc · H2 |

> 2~7주차 화면은 **2026-10-24**, 9주차는 **2026-11-04**, 10주차는 **2026-11-12**, 11주차는 **2026-11-18** 프로젝트를 실행하여 캡처했습니다. 관리자 화면은 기존 `admin` 계정, 회원 검색은 기경민(`rlrudals13`) 데이터를 사용했습니다. 이미지를 클릭하면 원본 크기로 볼 수 있습니다.

<a id="week-02"></a>
## 2주차 | 개발 환경 설정과 기본 테스트

Spring Boot 프로젝트를 실행하고 Controller에서 URL을 연결했습니다. Thymeleaf로 서버 데이터를 화면에 출력하며 요청 → Controller → Model → View 흐름을 확인했습니다.

**연습문제:** `/hello2`에 이름, 학번, 과목, 주차와 메시지를 전달했습니다. 주요 파일: `DemoController.java`, `hello.html`, `hello2.html`.

[![2주차 - hello2 학생 정보와 URL 매핑 결과](docs/images/weeks/week02-hello2.png)](docs/images/weeks/week02-hello2.png)

<a id="week-03"></a>
## 3주차 | 나만의 포트폴리오

템플릿을 개인 포트폴리오로 수정했습니다. 프로필 사진·크기를 조정하고 자기소개와 일대기, 연락 영역, 웹·AI·보안·게임 분야의 상세 페이지와 가격을 구성했습니다.

| 메인 포트폴리오 | 자기소개·일대기 |
| --- | --- |
| [![3주차 - 포트폴리오 메인](docs/images/weeks/week03-portfolio.png)](docs/images/weeks/week03-portfolio.png) | [![3주차 - 자기소개와 일대기](docs/images/weeks/week03-about.png)](docs/images/weeks/week03-about.png) |

<details>
<summary>게임 상세 페이지 보기</summary>

[![3주차 - 게임 분야 상세 페이지](docs/images/weeks/week03-game.png)](docs/images/weeks/week03-game.png)

상세 주소: `/detailed_web.html`, `/detailed_ai.html`, `/detailed_security.html`, `/detailed_game.html`.

</details>

<a id="week-04"></a>
## 4주차 | MySQL 데이터베이스 연동

MySQL의 `spring` DB에 연결하고 Entity → Repository → Service → Controller 구조를 구성했습니다. `/testdb`에서 이름 검색 결과, 전체 데이터 수와 회원 목록을 출력합니다.

**확인:** 실제 DB에서 홍길동 검색 결과와 샘플 데이터 3건을 조회했습니다. 주요 파일: `TestDB.java`, `TestRepository.java`, `TestService.java`, `testdb.html`.

[![4주차 - MySQL에서 조회한 데이터 목록](docs/images/weeks/week04-database.png)](docs/images/weeks/week04-database.png)

<a id="week-05"></a>
## 5주차 | 회원가입·로그인·로그아웃

Spring Security로 회원가입, 세션 로그인·로그아웃과 로그인 상태 유지(remember-me)를 구현했습니다. 회원가입 시 빈 값, 중복 아이디, 비밀번호 확인을 검사하고 비밀번호는 BCrypt 해시로 저장합니다.

| 로그인 · 상태 유지 | 회원가입 · 입력 검증 |
| --- | --- |
| [![5주차 - 로그인 화면](docs/images/weeks/week05-login.png)](docs/images/weeks/week05-login.png) | [![5주차 - 회원가입 화면](docs/images/weeks/week05-signup.png)](docs/images/weeks/week05-signup.png) |

<a id="week-06"></a>
## 6주차 | 권한 관리와 관리자 페이지

USER·MANAGER·ADMIN으로 권한을 구분하고 관리자 회원 목록, 권한 변경·삭제, 내 정보와 403 화면을 구현했습니다. URL 접근 제어와 서비스의 `@PreAuthorize`를 함께 적용했습니다.

**연습문제:** 관리자의 본인 권한 변경·삭제를 차단하고, `/testdb`는 ADMIN·MANAGER만 접근하도록 설정했습니다. 캡처에서는 기존 `admin`의 본인 권한 변경이 차단되어 실제 권한이 ADMIN으로 유지되는 것을 확인했습니다.

| 실제 회원 목록 · 권한 관리 | 관리자 본인 권한 변경 차단 |
| --- | --- |
| [![6주차 - 기존 admin, rlrudals13, guest 회원 목록](docs/images/weeks/week06-admin.png)](docs/images/weeks/week06-admin.png) | [![6주차 - 기존 admin 계정의 본인 권한 변경 차단](docs/images/weeks/week06-self-protection.png)](docs/images/weeks/week06-self-protection.png) |

<details>
<summary>기존 계정의 내 정보 보기</summary>

[![기존 admin 계정의 내 정보 화면](docs/images/weeks/week05-mypage.png)](docs/images/weeks/week05-mypage.png)

</details>

<a id="week-07"></a>
## 7주차 | REST API와 JSON

회원 조회·등록·권한 변경·삭제를 JSON API로 구현하고 제공 코드의 fetch 화면을 연결했습니다. `MemberResponse`로 비밀번호·해시를 응답에서 제외하고 브라우저 세션 인증과 Postman Basic 인증을 지원합니다.

**연습①:** 아이디 또는 이름에 검색어가 포함된 회원 검색. 공백·영문 대소문자를 처리하며 검색어가 없으면 전체 목록을 반환합니다. 실제 이름인 ‘기경민’으로 검색하여 `rlrudals13` 회원을 확인했습니다.

**연습②:** `@RestControllerAdvice`로 오류 처리를 통합하고 잘못된 요청은 `400 + {"error":"메시지"}`로 반환합니다.

| 회원 검색 · 200 JSON 응답 | 필수 값 누락 · 400 오류 응답 |
| --- | --- |
| [![7주차 연습1 - 회원 검색 API 결과](docs/images/weeks/week07-api-search.png)](docs/images/weeks/week07-api-search.png) | [![7주차 연습2 - 공통 오류 처리 결과](docs/images/weeks/week07-api-error.png)](docs/images/weeks/week07-api-error.png) |

<details>
<summary>REST API 주소와 테스트 방법 보기</summary>

| 메서드 | 주소 | 접근 / 응답 |
| --- | --- | --- |
| GET | `/api/hello` | 공개 / 200, 인사·시간 |
| GET | `/api/me` | 로그인 회원 / 200, 내 정보 |
| GET | `/api/admin/members?keyword=기경민` | ADMIN / 200, 목록·검색 |
| GET | `/api/admin/members/{id}` | ADMIN / 200, 없으면 404 |
| POST | `/api/admin/members` | ADMIN / 201 + Location 헤더 |
| PATCH | `/api/admin/members/{id}/role` | ADMIN / 200, 변경된 회원 |
| DELETE | `/api/admin/members/{id}` | ADMIN / 204, 본문 없음 |

등록 JSON은 `username`, `password`, `passwordConfirm`, `name`입니다. 신규 회원은 요청에 `role`을 추가해도 USER로 저장하며, 권한 변경은 `{"role":"MANAGER"}` 형식입니다. 응답에는 `id`, `username`, `name`, `role`만 포함합니다.

Postman은 **Authorization → Basic Auth**에 실제 가입한 계정을 입력하고 **Body → raw → JSON**으로 요청합니다. 미인증 API는 401, 관리자 권한 부족은 403을 반환합니다. 실습 조건에 따라 `/api/**`만 CSRF 검사에서 제외하며 HTML 폼은 검사를 유지합니다. Basic 인증의 외부 서비스 사용에는 HTTPS가 필요합니다.

```bash
curl http://localhost:8080/api/hello
curl -u admin 'http://localhost:8080/api/admin/members?keyword=student'
```

두 번째 명령은 관리자 비밀번호를 별도로 입력받습니다.

</details>

<a id="week-09"></a>
## 9주차 | 게시판 CRUD와 본인 확인

제공된 게시판 화면을 연결하고 글 작성·목록·상세·수정·삭제를 구현했습니다. `posts.member_id`는 `@ManyToOne`으로 회원과 연결하며, 작성자는 입력값이 아니라 로그인한 계정으로 저장합니다. 제목·내용의 빈 값과 제목 100자 제한을 서버에서 검사하고, 잘못 입력하면 내용을 유지한 채 오류를 표시합니다.

수정은 **작성자 본인만**, 삭제는 **작성자 또는 ADMIN**만 가능합니다. 화면에서 버튼을 구분하고 서비스에서도 작성자를 검사하기 때문에 주소를 직접 입력하거나 요청을 보내도 남의 글을 수정할 수 없습니다. 관리자도 다른 사람의 글은 수정할 수 없습니다. 없는 게시글은 404 안내 화면을 표시합니다.

**연습① 조회수:** 상세 화면을 열 때마다 1 증가하며 목록·수정 화면을 열 때는 늘지 않습니다. DB에서 증가 연산을 수행하여 동시 조회 시 증가분 유실을 방지했습니다.

**연습② 내가 쓴 글:** `/board/my`에서 로그인한 회원의 글만 최신순으로 보여줍니다. 목록 화면을 재사용하고 제목을 ‘내가 쓴 글’로 변경했습니다.

| 게시글 목록 | 상세 화면 · 조회수 3회 |
| --- | --- |
| [![9주차 - 게시판 목록](docs/images/weeks/week09-list.png)](docs/images/weeks/week09-list.png) | [![9주차 - 게시글 상세와 조회수](docs/images/weeks/week09-detail.png)](docs/images/weeks/week09-detail.png) |

<details>
<summary>내가 쓴 글·입력 오류·404·모바일 화면 보기</summary>

| 내가 쓴 글 | 제목 누락 검사 |
| --- | --- |
| [![9주차 연습 - 내가 쓴 글](docs/images/weeks/week09-my-posts.png)](docs/images/weeks/week09-my-posts.png) | [![9주차 - 필수 입력값 오류](docs/images/weeks/week09-validation.png)](docs/images/weeks/week09-validation.png) |

| 없는 글 · 404 | 모바일 상세 |
| --- | --- |
| [![9주차 - 없는 게시글 404](docs/images/weeks/week09-not-found.png)](docs/images/weeks/week09-not-found.png) | [![9주차 - 모바일 게시글](docs/images/weeks/week09-mobile.png)](docs/images/weeks/week09-mobile.png) |

</details>

| 기능 | 주소 | 접근 규칙 |
| --- | --- | --- |
| 목록·상세 | `GET /board`, `GET /board/{id}` | 누구나 |
| 작성 | `GET·POST /board/write` | 로그인 회원 |
| 내 글 목록 | `GET /board/my` | 로그인 회원 |
| 수정 | `GET·POST /board/{id}/edit` | 작성자 본인 |
| 삭제 | `POST /board/{id}/delete` | 작성자 또는 ADMIN |

게시판은 HTML 폼 방식으로 구현하여 CSRF 검사를 유지합니다. 제목·본문은 `th:text`로 출력해 입력한 HTML이 실행되지 않게 했습니다. 글은 MySQL에 저장되며 Git에는 코드만 저장됩니다. 9주차에서 남겨 둔 회원 삭제와 게시글의 외래 키 처리는 아래 10주차에서 보완했습니다.

9주차 게시판 자동 테스트 9개를 추가하여 기존 테스트와 합쳐 **16개가 통과**했습니다. 비로그인 접근, 작성자 위조 방지, 남의 글 수정·삭제 차단, 관리자 삭제·수정 제한, 입력 검증, 조회수, 내 글 목록과 HTML 이스케이프를 확인했습니다. 캡처에 사용한 확인용 게시글은 검증 후 삭제했습니다.

<a id="week-10"></a>
## 10주차 | 페이징·검색·댓글

글이 많아져도 한 번에 전부 가져오지 않도록 `PageRequest`와 `Page`로 목록을 **10개씩 최신순**으로 나눴습니다. 주소의 `page`는 0부터 시작하고 화면에는 1부터 표시합니다. 음수 페이지는 첫 페이지로 처리하며 범위를 벗어나면 빈 목록과 첫 페이지 링크를 보여줍니다.

제목·내용 검색은 JPQL 파라미터 바인딩을 사용하고, 페이지를 이동해도 `keyword`와 `type`을 유지합니다. 댓글은 로그인한 계정으로 저장하며 1~500자를 검사합니다. 등록 후에는 상세 화면으로 redirect하여 새로고침 시 중복 등록을 방지했습니다. 댓글은 본인 또는 ADMIN만 삭제할 수 있고, 글 작성자라도 다른 사람의 댓글을 지울 수 없습니다.

**연습① 내가 쓴 글 페이징:** `/board/my?page=0`에서도 내 글만 10개씩 조회하며 페이지 링크가 `/board/my`를 유지합니다.

**연습② 작성자로 검색:** 검색 범위를 ‘작성자’로 선택하면 회원 이름으로 검색합니다. 다음 페이지에서도 `type=writer`와 검색어가 유지됩니다.

| 10개씩 나눈 게시판 · 11페이지 | 댓글 작성·삭제 |
| --- | --- |
| [![10주차 - 페이징 목록](docs/images/weeks/week10-paging.png)](docs/images/weeks/week10-paging.png) | [![10주차 - 댓글 영역](docs/images/weeks/week10-comments.png)](docs/images/weeks/week10-comments.png) |

<details>
<summary>검색·연습문제·모바일 화면과 DB 확인 방법 보기</summary>

| 검색 조건을 유지한 2페이지 | 작성자 검색 |
| --- | --- |
| [![10주차 - 스터디 검색 2페이지](docs/images/weeks/week10-search.png)](docs/images/weeks/week10-search.png) | [![10주차 연습2 - 작성자 검색](docs/images/weeks/week10-writer-search.png)](docs/images/weeks/week10-writer-search.png) |

| 내가 쓴 글 페이징 | 모바일 검색 화면 |
| --- | --- |
| [![10주차 연습1 - 내가 쓴 글 페이징](docs/images/weeks/week10-my-paging.png)](docs/images/weeks/week10-my-paging.png) | [![10주차 - 모바일 페이징과 검색](docs/images/weeks/week10-mobile.png)](docs/images/weeks/week10-mobile.png) |

실습 자료의 테스트 글 105개를 기존 `admin` 계정으로 추가했습니다. 검증 시 기존 글을 포함해 총 108개, ‘스터디’ 검색은 13개였습니다. [실습 SQL](week10-test-posts.sql)은 재실행해도 같은 제목의 테스트 글을 중복으로 추가하지 않습니다.

VS Code의 DB 연결에서도 **`spring` 데이터베이스**를 선택하고 테이블 목록을 새로고침하면 됩니다. 실제 MySQL에서 `member`, `testdb`, `posts`, `comments` 테이블을 확인했습니다.

```sql
SHOW TABLES FROM spring;
DESCRIBE spring.posts;
DESCRIBE spring.comments;
```

</details>

**삭제 처리 보완:** 글을 삭제하면 `CascadeType.REMOVE`로 그 글의 댓글도 함께 삭제합니다. 글이나 댓글을 작성한 회원은 `existsByAuthor`로 먼저 확인하여 삭제를 막고, 관리자 화면에는 안내 메시지, API에는 400 오류를 반환합니다. 외래 키 오류로 500이 발생하던 부분을 보완했습니다.

기존 16개에 페이징·검색·댓글 테스트 9개를 추가해 **총 25개가 통과**했습니다. 검색어가 SQL로 실행되지 않는지, 댓글의 작성자·글 번호를 바꿔 요청해도 권한과 소속 검사가 적용되는지, 글 삭제 시 해당 댓글만 지워지는지도 확인했습니다. 실제 브라우저에서는 페이지 이동, 검색, 내 글, 댓글 등록·삭제·새로고침과 모바일 표시를 확인했습니다. 검증용 게시글과 댓글은 삭제하고, 제공 자료의 페이징 실습 글은 남겨 두었습니다.

<a id="week-11"></a>
## 11주차 | 신청 바구니와 트랜잭션

기존 게시글에 정원, 신청 인원과 포스터 파일명을 추가했습니다. 정원을 비우면 일반 글, 1~100명을 입력하면 모집글이 됩니다. 남은 자리는 정원에서 신청 인원을 빼서 표시하고, 정원이 차면 마감으로 바뀝니다. 기존 검색·페이징·댓글은 그대로 사용합니다.

포스터는 제공된 `FileStore`를 활용해 jpg·jpeg·png·gif·webp 확장자와 파일 시그니처를 확인하고 UUID 이름으로 `uploads/`에 저장했습니다. 파일 하나는 5MB, 요청 전체는 10MB로 제한했습니다. 3MB 사진 업로드, 가짜 이미지 거절, 7MB 요청의 413 응답과 비로그인 상태의 포스터 조회를 확인했습니다. 업로드 파일은 Git에서 제외합니다.

SQL로 만든 모집글에는 이미지가 자동으로 첨부되지 않아 포스터가 비어 있었습니다. 기존 A·B·C 글에 제공 포스터를 연결했고, 수정 화면에서도 이미지를 추가·교체할 수 있도록 보완했습니다. 파일을 선택하지 않은 수정은 기존 포스터를 유지하며, 교체가 커밋된 뒤에만 이전 파일을 삭제합니다. 일반 글에 첨부한 포스터도 상세 화면에 표시합니다.

바구니에는 세션의 `LinkedHashSet`으로 모집글 번호만 저장하여 중복 담기를 막습니다. 자리 수는 DB에서 다시 확인하며, 신청 확정은 **신청 내역 저장 + 신청 인원 증가**를 `@Transactional`로 묶었습니다. 중간에 중복 신청·마감·삭제된 모집글을 만나면 앞선 처리도 롤백되고 바구니는 유지됩니다. 성공했을 때만 바구니를 비웁니다.

**연습① 신청 취소:** 본인의 신청만 취소할 수 있습니다. 신청 내역 삭제와 인원 감소를 한 트랜잭션으로 처리하며, 인원은 `save()` 없이 변경 감지로 반영합니다. 마감된 모집글도 취소 후 자리가 생기면 다시 모집 중으로 표시됩니다. 관리자도 다른 사람의 신청을 대신 취소할 수 없습니다.

**연습② 삭제 정리:** 신청자가 있는 모집글은 삭제를 막고 `?deleteError` 안내를 표시합니다. 신청 내역이 있는 회원도 삭제를 막아 화면에는 메시지, API에는 400을 반환합니다. 신청자가 없는 글을 삭제하면 커밋 후 포스터도 삭제하며, 글 저장이 롤백되면 새로 저장한 포스터를 정리합니다.

| 포스터·모집 정보 | 신청 바구니 |
| --- | --- |
| [![11주차 - 모집글과 포스터](docs/images/weeks/week11-recruit.png)](docs/images/weeks/week11-recruit.png) | [![11주차 - 신청 바구니](docs/images/weeks/week11-cart.png)](docs/images/weeks/week11-cart.png) |

<details>
<summary>신청 확정·롤백·취소·모바일 화면과 테스트 방법 보기</summary>

| 신청 확정과 내 신청 내역 | 중간 실패 · 앞선 신청 롤백 |
| --- | --- |
| [![11주차 - 신청 확정](docs/images/weeks/week11-confirm.png)](docs/images/weeks/week11-confirm.png) | [![11주차 - 중복 신청으로 롤백](docs/images/weeks/week11-rollback.png)](docs/images/weeks/week11-rollback.png) |

| 본인 신청 취소 | 모바일 모집글 |
| --- | --- |
| [![11주차 연습1 - 신청 취소](docs/images/weeks/week11-cancel.png)](docs/images/weeks/week11-cancel.png) | [![11주차 - 모바일 모집글](docs/images/weeks/week11-mobile.png)](docs/images/weeks/week11-mobile.png) |

| 기능 | 주소 | 접근 권한 |
| --- | --- | --- |
| 바구니·내 신청 내역 | `GET /cart` | 로그인 회원 |
| 담기·빼기 | `POST /cart/{postId}`, `POST /cart/{postId}/remove` | 로그인 회원, 본인 세션 |
| 모두 신청 확정 | `POST /cart/confirm` | 로그인 회원 |
| 신청 취소 | `POST /cart/enrollments/{id}/cancel` | 신청자 본인 |
| 포스터 조회 | `GET /uploads/{filename}` | 공개 |

[모집글 테스트 SQL](week11-recruit-test.sql)을 실행하면 기존 `admin` 이름으로 A·B(정원 5), C(정원 1)를 추가합니다. 같은 제목은 중복으로 넣지 않으며 기존 신청 내역을 초기화하지 않습니다. 실제 MySQL에서 `enrollments` 테이블과 `posts`의 새 필드를 확인했습니다.

```sql
SHOW TABLES FROM spring;
DESCRIBE spring.enrollments;
SELECT id, title, capacity, applied_count FROM spring.posts WHERE capacity IS NOT NULL;
```

바구니는 세션이므로 로그아웃하면 사라지고 신청 내역은 DB에 남습니다. 파일은 DB 트랜잭션의 롤백 대상이 아니므로 별도 정리가 필요했습니다. 동시 선착순 신청의 잠금 처리는 13주차에서 다룰 내용입니다.

</details>

기존 25개에 신청·업로드 테스트 9개와 포스터 수정 테스트 2개를 추가하여 **총 36개가 통과**했습니다. 새 테스트는 테스트 자체의 트랜잭션 밖에서 서비스를 호출하여 실제 커밋·롤백을 확인했습니다. 두 번째 글이 마감된 상황에서 첫 글의 신청 내역·인원이 모두 원상 복구되는지 검증했고, 브라우저에서는 중복 신청이 중간에 실패하는 상황의 롤백도 DB에서 확인했습니다. 기존 `admin` 계정으로 검증했으며 촬영용 모집글·신청·포스터는 삭제하고 제공 SQL의 A·B·C 모집글과 연결한 포스터는 남겨 두었습니다.

<a id="week-12"></a>
## 12주차 | WebSocket 실시간 알림

제공 코드의 STOMP 클라이언트와 실시간 스크립트를 사용하고, 기존 게시판·포스터·바구니 화면에 연결 상태와 알림 배지를 추가했습니다. `/ws`로 연결하여 `/topic/seats`를 구독하면 로그인하지 않은 화면에서도 신청 인원, 남은 자리, 진행 막대와 모집·마감 표시가 바뀝니다. 마감되면 담기 버튼도 비활성화됩니다.

신청 처리에서는 `SeatMessage`와 `Notification` 이벤트를 발행하고, `RealtimeNotifier`의 `@TransactionalEventListener`가 **커밋 성공 후** 전송하도록 했습니다. 중간에 정원 초과·중복 신청으로 롤백되면 인원 변경과 알림을 모두 보내지 않습니다. 개인 알림은 `/user/queue/notifications`를 통해 글쓴이의 로그인 아이디로만 전달합니다.

**연습① 취소 실시간:** 본인이 신청을 취소하면 남은 자리가 늘고, 마감된 글이 모집 중으로 바뀌면서 담기 버튼도 다시 활성화됩니다. 모집글 작성자에게 취소 알림을 보냅니다.

**연습② 댓글 알림:** `CommentService.write()`의 쓰기 트랜잭션 안에서 댓글 알림 이벤트를 발행하고, 댓글 저장이 커밋된 뒤 글쓴이에게 전달합니다. 본인 글에 본인이 신청·취소·댓글을 남기면 개인 알림은 생략합니다.

| 다른 창에서 신청 → 새로고침 없이 마감 | 취소 → 남은 자리 1, 모집 재개 |
| --- | --- |
| [![12주차 - 실시간 신청으로 마감](docs/images/weeks/week12-seats.png)](docs/images/weeks/week12-seats.png) | [![12주차 연습1 - 취소 즉시 모집 재개](docs/images/weeks/week12-cancel.png)](docs/images/weeks/week12-cancel.png) |

<details>
<summary>로그인·모바일 화면과 확인 방법 보기</summary>

| 로그인 상태·알림 배지 영역 | 모바일 화면 |
| --- | --- |
| [![12주차 - WebSocket 연결과 다시 활성화된 담기 버튼](docs/images/weeks/week12-connected.png)](docs/images/weeks/week12-connected.png) | [![12주차 - 모바일 실시간 화면](docs/images/weeks/week12-mobile.png)](docs/images/weeks/week12-mobile.png) |

2026-11-25에 기존 `admin` 계정과 비로그인 Chrome 창을 따로 열어 확인했습니다. 정원 1명인 확인용 모집글을 신청하니 비로그인 창의 남은 자리가 1→0으로 바뀌고 ‘마감’이 표시됐습니다. 신청을 취소하니 같은 창에서 0→1, ‘모집 중’으로 돌아왔습니다. 로그인 창의 담기 버튼과 모바일 가로 넘침도 확인했습니다. 캡처 후 확인용 모집글과 신청 내역은 정리했습니다.

| 확인할 내용 | 방법·기대 결과 |
| --- | --- |
| 연결 | 게시판 목록·상세·바구니의 ‘● 실시간 연결됨’, 개발자 도구 Network의 `/ws` 연결 확인 |
| 작성자 개인 알림 | 서로 다른 계정으로 접속 → 다른 사람이 신청·취소·댓글 등록 → 글쓴이에게 토스트와 배지 표시 |
| 롤백 | B와 마감된 C를 순서대로 확정 → 실패하면 B의 남은 자리와 작성자 알림이 그대로 유지 |
| 자기 알림 생략 | 자기 글에 신청·취소·댓글 → 개인 알림 없음 |
| 전송 시점 | 테스트에서 커밋 전·롤백 후·트랜잭션 없는 이벤트는 전송되지 않음을 확인 |

자동 테스트는 **총 43개 통과**했습니다. 새 테스트 7개는 실제 서비스 트랜잭션과 브로커 전송을 관찰하여 신청·취소·댓글 알림, 롤백 시 미전송, 자기 알림 생략과 구독 제한을 검증합니다. 클라이언트의 직접 메시지 발행과 다른 사용자의 내부 큐 구독도 차단했습니다.

알림은 접속 중인 화면에만 전달하며 DB 알림함에 저장하지 않습니다. 화면을 닫거나 새로고침하면 배지 개수는 초기화됩니다. 이번 주에는 단일 서버의 메모리 브로커를 사용하며 선착순 동시성 제어는 다음 주차 범위입니다.

</details>

<a id="week-13"></a>
## 13주차 | 동시성 제어와 선착순 신청

동시에 신청해도 정원을 넘기지 않도록 `PostRepository.findByIdForUpdate()`에 `PESSIMISTIC_WRITE` 잠금을 적용했습니다. 신청 서비스는 모집글을 잠근 뒤 최신 신청 인원으로 마감 여부를 확인하고, 트랜잭션이 끝날 때 잠금을 해제합니다. 기존 `enrollments`의 `(member_id, post_id)` UNIQUE 제약도 실제 MySQL 인덱스에서 확인했습니다.

`POST /api/enrollments?postIds=번호` API를 추가하여 바구니와 같은 신청 서비스를 호출하도록 했습니다. 성공은 200, 이미 신청·정원 마감·일반 글은 409 JSON, 비로그인은 401, 잘못된 번호는 400으로 응답합니다. UNIQUE 위반은 `saveAndFlush()`에서 확인하여 ‘이미 신청한 모집글’ 안내로 바꾸고 전체 신청을 롤백합니다.

**연습① 잠그는 순서:** 전달받은 번호를 `TreeSet`으로 정렬하고 중복을 제거했습니다. F→G, G→F 순서를 섞어 보내도 서버에서는 작은 번호부터 잠그므로 서로의 잠금을 기다리는 교착 상태를 피할 수 있습니다. 신청 취소도 모집글→신청 내역 순으로 잠가 동시 취소·신청 시 인원이 어긋나지 않게 했고, 글 수정·삭제도 같은 모집글 잠금을 사용합니다. 기존 커밋 후 실시간 알림은 유지했습니다.

2026-12-02에 **실제 MySQL(REPEATABLE READ)** 에서 제공된 실험 화면과 API로 확인했습니다. 실험마다 이번에 추가한 13주차 모집글의 신청만 초기화하고, 화면 결과와 DB의 인원·실제 신청·중복 수를 비교했습니다.

| 실험 | 성공 200 | 거절 409 | 서버 오류 | DB 신청 인원 = 실제 신청 | 중복 |
| --- | ---: | ---: | ---: | --- | ---: |
| D 정원 1명 · 서로 다른 30명 | 1 | 29 | 0 | 1 = 1 | 0 |
| E 정원 5명 · 서로 다른 30명 | 5 | 25 | 0 | 5 = 5 | 0 |
| E · 같은 회원이 5회 요청 | 1 | 4 | 0 | 1 = 1 | 0 |
| F·G · 역순 혼합 30명 | 30 | 0 | 0 | 각각 30 = 30 | 0 |

| 정원 5명에 30명 동시 신청 | 연습① F·G 역순 혼합 · 모두 성공 |
| --- | --- |
| [![13주차 - 정원 5명 동시 신청](docs/images/weeks/week13-five-seats.png)](docs/images/weeks/week13-five-seats.png) | [![13주차 연습 - 역순 요청 30명 성공](docs/images/weeks/week13-lock-order.png)](docs/images/weeks/week13-lock-order.png) |

<details>
<summary>정원 1명·중복·모바일 화면과 재실행 방법 보기</summary>

| 정원 1명에 30명 동시 신청 | 같은 회원의 중복 요청 |
| --- | --- |
| [![13주차 - 정원 1명](docs/images/weeks/week13-one-seat.png)](docs/images/weeks/week13-one-seat.png) | [![13주차 - 동일 회원 5회](docs/images/weeks/week13-duplicate.png)](docs/images/weeks/week13-duplicate.png) |

<img src="docs/images/weeks/week13-mobile.png" alt="13주차 모바일 동시 신청 실험 화면" width="300">

1. 서버와 MySQL을 실행하고 [제공 SQL](13주차_동시성테스트.sql)의 ①·②를 실행합니다. 수업용 `user01`~`user30`(비밀번호 `1234`)과 D·E·F·G를 추가합니다. 기존 아이디·동일 제목의 글은 중복 생성하지 않습니다.
2. 기존 계정으로 로그인하고 게시판의 **동시 신청 실험** 버튼 또는 `/rush.html`로 이동합니다. 요청은 화면의 로그인 계정과 별개로 제공된 테스트 회원의 Basic 인증을 사용합니다.
3. 현재 DB의 글 번호는 D=`143`, E=`144`, F=`145`, G=`146`입니다. 다른 PC에서는 SQL ③으로 실제 번호를 조회합니다. F·G는 `145,146` 입력 후 ‘짝수 번째 회원은 모집글 순서를 거꾸로’를 선택합니다.
4. SQL ③으로 정원·신청인원·실제신청·중복을 비교합니다. 반복 실험은 SQL ④의 주석을 풀어 **13주차 실험글만** 초기화한 뒤 실행합니다. 초기화 없이 다시 보내면 이미 신청·정원 마감으로 409가 나오는 것이 정상입니다.
5. SQL ⑤에서 `(member_id, post_id)` UNIQUE 인덱스를 확인합니다. 기존 중복 데이터가 있는 다른 DB에서는 원인을 확인한 뒤 해당 데이터만 정리해야 제약을 적용할 수 있습니다.

[Postman 컬렉션](docs/week13-enrollments.postman_collection.json)도 작성했습니다. 컬렉션 변수 `baseUrl`, `d`, `e`, `f`, `g`, `normal`을 실제 DB 번호에 맞춥니다. D·E·F·G 신청이 비어 있는 상태에서 실행하면 순차 API 응답과 F·G 역순 30명 요청을 함께 검증합니다. 로컬 Postman CLI에서 **38개 요청·14개 검증이 통과**했으며 클라우드 결과 게시를 위한 로그인은 진행하지 않았습니다.

```bash
/Users/km/.local/bin/postman collection run docs/week13-enrollments.postman_collection.json --no-report-events
```

자동 테스트는 기존 43개에 동시성·신청 API 테스트 8개를 추가하여 **총 51개 통과**했습니다. 스레드 시작 신호를 맞춰 실제로 동시에 서비스를 호출하며, 같은 신청의 이중 취소와 여러 글 신청 중 실패 시 전체 롤백도 확인했습니다. H2 테스트 외에 실제 MySQL에서도 정원 1명·5명에 HTTP 요청 30개씩을 한꺼번에 보내 재확인했습니다. 결과는 [검증 기록](docs/week13-validation.json)에 남겼습니다.

13주차 실험글과 제공 테스트 회원은 다시 실습할 수 있도록 남겨 두었습니다. 마지막 실험 결과는 D 1명, E 1명(동일 회원 중복 실험), F·G 각각 30명입니다. HTTP 재검증용 임시 글과 신청은 정리했고, 기존 2~12주차 회원·글·포스터는 유지했습니다.

</details>

<a id="run"></a>
## 실행 및 검증

프로젝트는 VS Code에서 실행했습니다. 먼저 MySQL이 실행 중인지 확인하고, 수업 자료에 맞춰 `spring` 데이터베이스를 사용하도록 설정했습니다. DB 접속 정보는 `src/main/resources/application-secret.properties`에 따로 작성하고 Git에 올라가지 않도록 제외했습니다.

```sql
CREATE DATABASE IF NOT EXISTS spring CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

VS Code 터미널에서 아래 명령으로 서버를 실행한 뒤, 브라우저에서 `http://localhost:8080/`에 접속해 화면을 확인했습니다.

```bash
./mvnw spring-boot:run
```

관리자 기능은 기존 `admin` 계정으로 로그인해서 확인했습니다. 관리자 계정을 처음 설정할 때는 회원가입 후 [관리자 권한 SQL](관리자_권한_부여.sql)을 실행하고, 로그아웃했다가 다시 로그인해야 변경된 권한이 적용됩니다.

| 기능 | 주소 | 접근 권한 |
| --- | --- | --- |
| 포트폴리오·기본 실습 | `/`, `/hello`, `/hello2` | 공개 |
| 회원가입·로그인 | `/signup`, `/login` | 공개 |
| 내 정보 | `/mypage` | 로그인 회원 |
| DB 조회 | `/testdb` | ADMIN·MANAGER |
| 관리자 화면 | `/admin/members`, `/admin/members-api` | ADMIN |
| 게시판 목록·상세 | `/board`, `/board/{id}` | 공개 |
| 글쓰기·내 글 | `/board/write`, `/board/my` | 로그인 회원 |
| 신청 바구니·내 신청 내역 | `/cart` | 로그인 회원 |
| 동시 신청 실험 | `/rush.html` | 로그인 회원 |
| 선착순 신청 API | `POST /api/enrollments?postIds=번호` | 로그인 회원 · Basic 인증 가능 |

**실행하면서 확인한 내용**

로그인한 뒤 DB 조회 화면에서 데이터가 나오는지 확인했습니다. 관리자 화면에서는 실제 회원 목록과 권한을 확인하고, `admin` 자신의 권한을 변경하려고 했을 때 오류 메시지가 나오면서 기존 권한이 유지되는 것도 확인했습니다.

7주차 API 화면에서는 이름에 ‘기경민’을 입력해 제 계정인 `rlrudals13`이 검색되는지 확인했습니다. 검색 요청은 200으로 응답했고, 회원 등록 내용을 비워서 보내면 400과 함께 입력 오류 메시지가 나왔습니다. 화면 오른쪽의 요청·응답 기록을 보면서 결과를 확인할 수 있었습니다.

자동 테스트는 아래 명령으로 실행했으며, 13주차까지 H2·MockMvc·실시간 브로커·동시 신청을 검증하는 테스트 총 51개가 통과했습니다.

```bash
./mvnw test
```

**실습 중 수정한 부분**

프로필 사진이 적용되지 않거나 크기가 맞지 않는 문제는 이미지 경로와 크기 설정을 수정했습니다. 회원가입 화면 오류는 HTML 속성의 따옴표 누락을 수정했고, DB 연결은 기존 설정을 확인해 수업에서 사용하는 `spring` DB에 맞췄습니다.

API에서는 로그인하지 않았을 때 로그인 화면 HTML 대신 401을 반환하도록 설정했습니다. 회원 엔티티를 그대로 반환하면 비밀번호 해시까지 나갈 수 있어서 응답 DTO에는 필요한 정보만 담았습니다. 이번 실습을 통해 화면이 정상적으로 보이는지뿐 아니라 권한과 응답 데이터, 상태 코드도 함께 확인해야 한다는 점을 정리할 수 있었습니다.
