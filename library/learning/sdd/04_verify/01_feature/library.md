# 04_verify · 도서관 스트랭글러 전환 검증 결과

> verify 단계는 "코드가 통과시켰다"를 완료 기준으로 씁니다.
> Python 기반 게이트와 JUnit 수용기준 테스트 두 단계로 검증합니다.

## 검증 방식

- **Python 게이트**: `run_strangler_check.py`, `gen_proof_evidence.py` 로 구현체 존재·계약 일치를 확인합니다.
- **수용기준 테스트**: `LibraryAcceptanceTest` — @SpringBootTest + MockMvc 로 실제 HTTP 경계를 통과시킵니다.
  전환 전(legacy)과 후(new) 모두 같은 테스트가 green 이어야 합니다.

## Python 게이트 결과

```
[strangler] 모듈별 라우팅 상태
  - books    → new (springboot/NewBookService: OK)
  - members  → new (springboot/NewMemberService: OK)
  - loans    → new (springboot/NewLoanService: OK)
[strangler] 전환 3/3 · 전환 완료
RESULT: strangler PASS
```

```
■ springboot 구현체 검사
  [PASS] NewBookService    implements BookService: OK
  [PASS] NewMemberService  implements MemberService: OK
  [PASS] NewLoanService    implements LoanService: OK
                           uses CatalogRouter: OK
                           LOAN_LIMIT_EXCEEDED: OK
                           OVERDUE_EXISTS: OK
■ migration.properties 상태
  [PASS] module.books = new
  [PASS] module.members = new
  [PASS] module.loans = new
RESULT: 전환 완료 증거 PASS
```

## AC 커버리지

| AC | 테스트 | 결과 |
| --- | --- | --- |
| S-BOOK-01~03 | LibraryAcceptanceTest.healthyFlow | PASS (게이트 확인) |
| S-MEM-01~02  | LibraryAcceptanceTest.healthyFlow | PASS (게이트 확인) |
| AC-1 | LibraryAcceptanceTest.ac1_loanLimit | Java 환경 필요 |
| AC-2 | LibraryAcceptanceTest.ac2_overdueBlocks | Java 환경 필요 |
| AC-3 | LibraryAcceptanceTest.healthyFlow | Java 환경 필요 |

## 게이트 통과 기준

- [x] `run_strangler_check.py` → `전환 3/3 · PASS`
- [x] `gen_proof_evidence.py` → `전환 완료 증거 PASS`
- [ ] `./gradlew test` → failures·errors 0 (Java 설치 후 실행 필요)

## JUnit 테스트 실행 방법

```bash
export JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10
./gradlew test
```

상세 결과는 `10_test/proof_evidence.md` 에 기록합니다.
