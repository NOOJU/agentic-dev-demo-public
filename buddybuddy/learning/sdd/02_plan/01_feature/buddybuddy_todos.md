# 02_plan · 버디버디 메신저 todos

> EARS 명세를 구현 가능한 작업 단위로 분해합니다. Execution Checklist 의 각 구역은
> 서로 의존성이 낮아 병렬로 잡을 수 있습니다. 구역 하나가 대략 PR 하나에 대응됩니다.

## Acceptance Criteria 체크리스트

| AC | 설명 | 테스트 |
| --- | --- | --- |
| AC-U1 | 사용자 등록 → ONLINE 생성 | UserTest, E2E-1 |
| AC-U2 | 사용자 목록 조회 | E2E-1 |
| AC-U3 | 닉네임 멱등 재등록 | UserTest, E2E-2 |
| AC-V1 | 대화방 생성 | ConversationTest, E2E-1 |
| AC-V2 | 대화방 멱등 재시작 | ConversationTest, E2E-3 |
| AC-V3 | 미존재 사용자 대화 거부 | E2E-5 |
| AC-M1 | 메시지 전송·저장·타임스탬프 | MessageTest, E2E-1 |
| AC-M2 | 메시지 시간순 조회 | E2E-1 |
| AC-M3 | since 폴링 파라미터 | E2E-4 |
| AC-M4 | 비참여자 전송 거부 | MessageTest, E2E-6 |

## Execution Checklist

### 1. 공유 커널 (shared)
- [x] ErrorCode 와 HTTP 상태 매핑, DomainException, 전역 예외 핸들러를 만든다.

### 2. 사용자 컨텍스트 (user)
- [x] User 애그리거트와 UserStatus(ONLINE)를 만든다.
- [x] UserRepository 포트와 인메모리 어댑터를 만든다.
- [x] UserService 에 등록(멱등)·목록 조회를 구현한다.
- [x] UserController 로 POST /api/users, GET /api/users 를 노출한다.

### 3. 대화방 컨텍스트 (conversation)
- [x] Conversation 애그리거트(participantA, participantB)를 만든다.
- [x] ConversationRepository 포트와 인메모리 어댑터를 만든다.
- [x] ConversationService 에 대화 시작(멱등)·조회를 구현한다.
- [x] ConversationController 로 POST /api/conversations, GET /api/conversations/{id} 를 노출한다.

### 4. 메시지 컨텍스트 (message)
- [x] Message 애그리거트(conversationId, senderId, content, sentAt)를 만든다.
- [x] MessageRepository 포트와 인메모리 어댑터를 만든다.
- [x] MessageService 에 전송·전체조회·since 조회를 구현한다. 비참여자 전송을 거부한다.
- [x] MessageController 로 POST/GET /api/conversations/{id}/messages 를 노출한다.

### 5. 프론트엔드 UI
- [x] src/main/resources/static/index.html 에 말풍선 UI 를 구현한다.
- [x] 1초 폴링으로 since 파라미터를 사용해 새 메시지를 수신한다.
- [x] 사용자 선택(닉네임 입력), 버디 선택, 메시지 입력·전송을 제공한다.

### 6. 검증 (verify)
- [x] 도메인 단위 테스트(UserTest·ConversationTest·MessageTest)를 작성한다.
- [x] @SpringBootTest + MockMvc E2E 6개 시나리오를 작성한다.
- [x] ./gradlew build 로 12/12 전부 green 을 확인한다.
