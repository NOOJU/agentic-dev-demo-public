# 03_build · 버디버디 메신저 current-state

> build 단계가 끝난 현재 구현 상태를 기록합니다. 각 컨텍스트는 domain·application·
> infrastructure·web 네 레이어로 분리되어 있습니다.

## 모듈 구조 (모놀리식 · DDD)

```
src/main/java/kr/elice/buddy
├── BuddyBuddyApplication.java       애플리케이션 진입점
├── shared/                          ErrorCode · DomainException · ApiExceptionHandler
├── user/                            사용자
│   ├── domain/                      User · UserStatus · UserRepository(port)
│   ├── application/                 UserService
│   ├── infrastructure/              InMemoryUserRepository
│   └── web/                         UserController
├── conversation/                    대화방
│   ├── domain/                      Conversation · ConversationRepository(port)
│   ├── application/                 ConversationService
│   ├── infrastructure/              InMemoryConversationRepository
│   └── web/                         ConversationController
└── message/                         메시지
    ├── domain/                      Message · MessageRepository(port)
    ├── application/                 MessageService
    ├── infrastructure/              InMemoryMessageRepository
    └── web/                         MessageController
src/main/resources/static/index.html  말풍선 UI (1초 폴링)
```

## API 표면

| 메서드 | 경로 | 설명 |
| --- | --- | --- |
| POST | /api/users | 사용자 등록 (닉네임 멱등) |
| GET  | /api/users | 사용자 목록 |
| POST | /api/conversations | 대화 시작 (참여자 쌍 멱등) |
| GET  | /api/conversations/{id} | 대화방 조회 |
| POST | /api/conversations/{id}/messages | 메시지 전송 |
| GET  | /api/conversations/{id}/messages?since={msgId} | 메시지 조회 (폴링) |

## 설계 메모

- 모든 비즈니스 규칙은 애그리거트(User·Conversation·Message) 안에 모여 있습니다.
- 저장소는 포트 인터페이스로 추상화되어 인메모리 어댑터로 동작합니다.
- 컨텍스트 간 결합은 단방향입니다: message → conversation → user. 순환 의존 없음.
- since 폴링: 클라이언트가 마지막 수신 메시지 ID 를 넘기면 그 이후만 반환합니다.
  이 메커니즘으로 1초 클라이언트 폴링이 구현됩니다.
- 포트 8081 기동 (ecommerce 8080 과 충돌 방지).
