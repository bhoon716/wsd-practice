# Practice 2 — Spring Boot REST API (Posts & Comments)

> ### 웹서비스설계 실습 2 과제
> 백엔드 프레임워크를 이용하여 HTTP 메서드별 API 구현

- HTTP 메소드별 API 구현: 총 8개 엔드포인트 (POST 2, GET 2, PUT 2, DELETE 2)
- 미들웨어(요청 로깅 필터) 적용
- 표준화된 응답 포맷 사용(ApiResponse)
  ```json lines
  {
    "success": true/false,
    "code": ...,
    "message": ...,
    "data": { ... }
  }
  ```
- HTTP 상태 코드(2xx, 4xx, 5xx) 각 2개 이상 사용

## 1) 기술 스택
- Java 21, Spring Boot 3, Gradle
- Spring Web, Spring Data JPA, Spring Security(BCryptPasswordEncoder)
- H2 Database (in-memory)


## 2) 실행 방법
사전 준비: JDK 21 설치

```bash
git clone https://github.com/bhoon716/wsd-practice

cd wsd-practice

./gradlew clean bootRun
```

## 3) 표준 응답

성공 예시
```json
{
  "success": true,
  "code": "200",
  "message": "OK",
  "data": { "id": 1, "title": "...", "content": "...", "username": "..." }
}
```

에러 예시 (전역 예외 처리: `CustomException` 전용)
```json
{
  "success": false,
  "code": "40401",
  "message": "해당 게시글을 찾을 수 없습니다.",
  "data": null
}
```

## 4) 미들웨어 (HTTP Request Logger)
`HttpLoggingFilter`가 모든 요청에 대해 다음 정보를 로그로 남깁니다.
- 메소드, URI(쿼리 포함), HTTP 상태 코드, 처리 시간(ms)
- 로그 예: `[HTTP] POST /api/posts -> res=201, tookMs=12ms`


## 5) API 목록 및 예시
베이스 URL: `http://localhost:8080`
기본 경로: `/api/posts`

- Request DTO
  - PostRequest: `{ title, content, username, password }`
  - CommentRequest: `{ content, username, password }`
  - DeleteRequest: `{ username, password }`

- Response DTO
  - PostResponse: `{ id, title, content, username, comments: CommentResponse[] }`
  - CommentResponse: `{ id, content, username }`

주의: 삭제는 현재 POST 메소드로 구현되어 있습니다(본문에 자격 증명 필요). 과제 요건(DELETE 2개)과 다를 수 있으므로 향후 DELETE로 전환 권장.

### POST (2)
1) 게시글 생성 — 201 Created
- `POST /api/posts`
```bash
curl -i -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{
    "title":"hello",
    "content":"world",
    "username":"alice",
    "password":"pass"
  }'
```

2) 댓글 생성 — 201 Created
- `POST /api/posts/{postId}/comments`
```bash
curl -i -X POST http://localhost:8080/api/posts/1/comments \
  -H "Content-Type: application/json" \
  -d '{
    "content":"nice post",
    "username":"bob",
    "password":"pass"
  }'
```

### GET (2)
3) 게시글 목록 조회(페이지네이션) — 200 OK
- `GET /api/posts`
- 파라미터: `page`, `size`, `sort`
```bash
curl -s "http://localhost:8080/api/posts?page=0&size=10"
```

4) 게시글 단건 조회 — 200 OK, 404 Not Found
- `GET /api/posts/{postId}`
```bash
curl -i http://localhost:8080/api/posts/1
```

### PUT (2)
5) 게시글 수정(비밀번호 검증) — 200 OK, 400/401/404
- `PUT /api/posts/{postId}`
```bash
curl -i -X PUT http://localhost:8080/api/posts/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title":"updated",
    "content":"updated content",
    "username":"alice",
    "password":"pass"
  }'
```

6) 댓글 수정(비밀번호 검증) — 200 OK, 400/401/404
- `PUT /api/posts/{commentId}`
```bash
curl -i -X PUT http://localhost:8080/api/posts/10 \
  -H "Content-Type: application/json" \
  -d '{
    "content":"edited",
    "username":"bob",
    "password":"pass"
  }'
```
### DELETE (2)
7) 게시글 삭제(비밀번호 검증) — 200 OK
- `POST /api/posts/{postId}`
```bash
curl -i -X POST http://localhost:8080/api/posts/1 \
  -H "Content-Type: application/json" \
  -d '{ "username":"alice", "password":"pass" }'
```

8) 댓글 삭제(비밀번호 검증) — 200 OK
- `POST /api/posts/{commentId}`
```bash
curl -i -X POST http://localhost:8080/api/posts/10 \
  -H "Content-Type: application/json" \
  -d '{ "username":"bob", "password":"pass" }'
```

## 8) Notes / 리팩터링 권장 사항
- REST 관례에 맞게 삭제 API를 `DELETE /api/posts/{postId}`, `DELETE /api/comments/{commentId}` 형태로 분리 권장
- 현재 `PUT /api/posts/{commentId}`와 `POST /api/posts/{commentId}` 등 경로 충돌 가능성이 있어 `/api/comments/{id}` 또는 `/api/posts/{postId}/comments/{commentId}`로 분리 추천
- 표준 에러(5xx)에 대해서도 `@ExceptionHandler(Exception.class)`를 추가해 `ApiResponse`로 통일하는 개선 여지 있음
- 엔티티 `@Table` 이름 충돌 여부 확인 필요(Comment가 `posts`를 사용 중)
