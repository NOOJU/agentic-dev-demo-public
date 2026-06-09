# 02_plan · 도서관 스트랭글러 전환 todos

> 레거시 `legacy/` 패키지 → 신규 `springboot/` 패키지로 모듈별 단계 전환합니다.
> 각 모듈은 독립 작업 단위이며, 도서·회원은 병렬 전환 가능합니다.

## Acceptance Criteria 체크리스트

| AC | 설명 | 테스트 |
| --- | --- | --- |
| S-BOOK-01 | 도서 등록 → id·title 생성 | LibraryAcceptanceTest.healthyFlow |
| S-BOOK-02 | 도서 단건 조회, 없으면 NOT_FOUND | LibraryAcceptanceTest.healthyFlow |
| S-BOOK-03 | 도서 목록 조회 | LibraryAcceptanceTest.healthyFlow |
| S-MEM-01 | 회원 등록 → id·name 생성 | LibraryAcceptanceTest.healthyFlow |
| S-MEM-02 | 회원 단건 조회, 없으면 NOT_FOUND | LibraryAcceptanceTest.healthyFlow |
| AC-1 | 활성 대출 5권 초과 시 거부 (LOAN_LIMIT_EXCEEDED) | LibraryAcceptanceTest.ac1_loanLimit |
| AC-2 | 연체 중인 회원 신규 대출 거부 (OVERDUE_EXISTS) | LibraryAcceptanceTest.ac2_overdueBlocks |
| AC-3 | 반납 시 대출 비활성화 | LibraryAcceptanceTest.healthyFlow |

## Execution Checklist

### 1. 툴체인 구성
- [x] `sdd/99_toolchain/01_automation/gen_strangler_spec.py` — 레거시에서 EARS/AC 스펙 자동 생성
- [x] `sdd/99_toolchain/01_automation/gen_proof_evidence.py` — 전환 완료 증거 검증기
- [x] `sdd/99_toolchain/02_policies/strangler-migration-policy.md` — 전환 규약 문서

### 2. 스펙 생성 (gen_strangler_spec.py 실행)
- [x] `sdd/01_planning/01_feature/book.md` — EARS 형식 도서 스펙
- [x] `sdd/01_planning/01_feature/member.md` — EARS 형식 회원 스펙
- [x] `sdd/01_planning/01_feature/loan.md` — AC-1·AC-2 포함 대출 스펙

### 3. 신규 구현 (springboot 패키지 · 병렬)
- [x] `NewBookService` — BookService 구현, BookStore 주입
- [x] `NewMemberService` — MemberService 구현, MemberStore 주입
- [x] `NewLoanService` — LoanService 구현, **CatalogRouter 경유**, AC-1·AC-2 적용

### 4. 전환 스위치
- [x] `migration.properties` — books·members·loans 모두 `new` 로 변경

### 5. 검증
- [x] `run_strangler_check.py` — 전환 3/3 PASS 확인
- [x] `gen_proof_evidence.py` — 전환 완료 증거 PASS 확인
- [x] `./gradlew test` — LibraryAcceptanceTest 3/3 PASS (BUILD SUCCESSFUL)
