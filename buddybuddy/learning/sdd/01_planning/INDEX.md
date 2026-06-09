# 01_planning · 색인

버디버디 1:1 채팅 서비스의 계획 산출물 색인입니다.

| 문서 | 내용 |
| --- | --- |
| `01_feature/buddybuddy_feature_spec.md` | 세 bounded context 의 EARS 명세와 AC 매핑 |

## AC 요약

- user 3개 (AC-U1~U3): 등록·목록·멱등
- conversation 3개 (AC-V1~V3): 대화방생성·멱등·미존재사용자거부
- message 4개 (AC-M1~M4): 전송·조회·폴링·비참여자거부

총 10개 AC 가 JUnit 단위 3 + E2E 6 테스트로 검증됩니다.
