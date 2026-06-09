# 05_operate · 테스트 가이드

## 자동화 테스트 실행

```bash
export JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10
./gradlew clean test --console=plain
```

- 단위 테스트: UserTest (2), ConversationTest (2), MessageTest (2)
- E2E 테스트: BuddyBuddyE2ETest (6)
- 합계: 12/12

## 수동 UI 스모크 테스트

1. `./gradlew bootRun` 으로 서버 기동 (8081)
2. 브라우저 창 두 개 열기 → `http://localhost:8081`
3. 각각 현주·민수 로 접속
4. 버디 선택 후 메시지 전송·수신 동작 확인 (1초 폴링)
5. 버디를 바꾸면 대화방도 분리되는지 확인

## 주요 검증 포인트

| 포인트 | 확인 방법 |
| --- | --- |
| 닉네임 멱등 | 같은 닉네임 두 번 등록 시 동일 id 반환 |
| 대화방 멱등 | 같은 두 사용자 재대화 시 동일 대화방 |
| 폴링 | since 파라미터로 새 메시지만 수신 |
| 비참여자 차단 | 403 FORBIDDEN 응답 확인 |
| 미존재 사용자 차단 | 404 NOT_FOUND 응답 확인 |
