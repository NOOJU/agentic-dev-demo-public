# 04_verify · 버디버디 메신저 검증 결과

> verify 단계는 "사람이 봤다"가 아니라 "코드가 통과시켰다"를 완료 기준으로 씁니다.
> 모든 AC 는 결정적 JUnit 테스트로 증명됩니다.

## 검증 방식

- 도메인 규칙은 애그리거트 단위 테스트로 빠르게 검증합니다 (Spring 컨텍스트 없음).
- 컨텍스트를 가로지르는 흐름은 @SpringBootTest + MockMvc 로 실제 HTTP 경계를 통과시켜 검증합니다.
- 각 E2E 테스트는 @DirtiesContext 로 격리되어 독립 실행됩니다.

## AC 커버리지

10개 AC 전부가 최소 하나의 테스트로 매핑됩니다. 상세 매핑은
`01_planning/01_feature/buddybuddy_feature_spec.md` 의 검증 열에 있습니다.

## 결과

`10_test/proof_evidence.md` 참조. 12/12 PASS, exit 0.

## 게이트 통과 기준

- 컴파일 성공: `./gradlew build` 가 BUILD SUCCESSFUL.
- 테스트 전부 green: failures·errors 가 0.
- E2E 6개가 모두 PASS: 요구사항 원문의 모든 비즈니스 룰이 API 경계에서 동작함을 의미합니다.

## 잔류 리스크

- UI 폴링 자동화 스위트 미구성. 브라우저 수동 스모크로 대체 (창 두 개 실제 동작 확인 권장).
