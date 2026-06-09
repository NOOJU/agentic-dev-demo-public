# 01_planning · 버디버디 메신저 EARS 명세

> 요구사항 원문(`00_sources/02_requirements/buddybuddy.md`)을 EARS 패턴으로
> 검증 가능한 AC 로 옮깁니다. 각 AC 는 테스트 한 케이스와 1:1로 매핑됩니다.

## EARS 패턴 표기

- **Ubiquitous**: 시스템은 항상 ~한다.
- **Event-driven**: ~할 때, 시스템은 ~한다.
- **State-driven**: ~인 동안, 시스템은 ~한다.
- **Unwanted**: 만약 ~하면, 시스템은 ~한다.

## user · 사용자

| AC | EARS | 검증 |
| --- | --- | --- |
| AC-U1 | 사용자 등록 요청이 올 때, 시스템은 ONLINE 상태의 사용자를 생성한다. | UserTest, E2E-1 |
| AC-U2 | 사용자 목록 조회 요청이 올 때, 시스템은 전체 사용자와 온라인 상태를 반환한다. | E2E-1 |
| AC-U3 | 동일 닉네임으로 재등록 요청이 올 때, 시스템은 기존 사용자를 반환한다. | UserTest.idempotentRegister, E2E-2 |

## conversation · 대화방

| AC | EARS | 검증 |
| --- | --- | --- |
| AC-V1 | 대화 시작 요청이 올 때, 시스템은 두 사용자 간 대화방을 생성한다. | ConversationTest, E2E-1 |
| AC-V2 | 이미 존재하는 두 사용자 간 대화 시작 요청이 올 때, 시스템은 기존 대화방을 반환한다. | ConversationTest.idempotentStart, E2E-3 |
| AC-V3 | 만약 존재하지 않는 사용자와 대화 시작을 요청하면, 시스템은 NOT_FOUND 로 거부한다. | E2E-5 |

## message · 메시지

| AC | EARS | 검증 |
| --- | --- | --- |
| AC-M1 | 메시지 전송 요청이 올 때, 시스템은 대화방에 메시지를 저장하고 타임스탬프를 부여한다. | MessageTest, E2E-1 |
| AC-M2 | 메시지 조회 요청이 올 때, 시스템은 전송 시각 오름차순으로 목록을 반환한다. | E2E-1 |
| AC-M3 | since 파라미터가 있을 때, 시스템은 해당 ID 이후의 메시지만 반환한다. | E2E-4 |
| AC-M4 | 만약 대화방에 속하지 않은 사용자가 메시지를 전송하려 하면, 시스템은 NOT_PARTICIPANT 로 거부한다. | MessageTest.rejectsNonParticipant, E2E-6 |
