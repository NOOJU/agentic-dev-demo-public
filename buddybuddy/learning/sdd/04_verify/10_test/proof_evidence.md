# 04_verify · 테스트 증거

## 실행 명령

```bash
JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10 ./gradlew clean test --console=plain
```

## 결과 요약

```
BUILD SUCCESSFUL
> Task :test

12/12 PASS  failures=0  errors=0  skipped=0
```

## 테스트 목록

| 클래스 | 테스트 | 결과 |
| --- | --- | --- |
| UserTest | newUserIsOnline | PASS |
| UserTest | twoUsersHaveDifferentIds | PASS |
| ConversationTest | participantsAreRecognized | PASS |
| ConversationTest | idIsAssigned | PASS |
| MessageTest | messageHasTimestamp | PASS |
| MessageTest | messagesHaveUniqueIds | PASS |
| BuddyBuddyE2ETest | e2e1_fullFlow | PASS |
| BuddyBuddyE2ETest | e2e2_userIdempotent | PASS |
| BuddyBuddyE2ETest | e2e3_conversationIdempotent | PASS |
| BuddyBuddyE2ETest | e2e4_pollingSince | PASS |
| BuddyBuddyE2ETest | e2e5_unknownUserConversationRejected | PASS |
| BuddyBuddyE2ETest | e2e6_nonParticipantMessageRejected | PASS |

## AC 매핑 확인

| AC | 테스트 | 결과 |
| --- | --- | --- |
| AC-U1 | UserTest.newUserIsOnline, e2e1_fullFlow | PASS |
| AC-U2 | e2e1_fullFlow | PASS |
| AC-U3 | e2e2_userIdempotent | PASS |
| AC-V1 | ConversationTest.participantsAreRecognized, e2e1_fullFlow | PASS |
| AC-V2 | e2e3_conversationIdempotent | PASS |
| AC-V3 | e2e5_unknownUserConversationRejected | PASS |
| AC-M1 | MessageTest.messageHasTimestamp, e2e1_fullFlow | PASS |
| AC-M2 | e2e1_fullFlow | PASS |
| AC-M3 | e2e4_pollingSince | PASS |
| AC-M4 | e2e6_nonParticipantMessageRejected | PASS |
