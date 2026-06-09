# 대출 모듈 스펙 (AC 수용기준)

> 레거시 `LegacyLoanService` 와 `legacy-library.md` 에서 추출한 수용기준입니다.
> 신규 구현(`NewLoanService`)은 AC-1·AC-2 를 반드시 지켜야 합니다.

## 인터페이스 계약

```
LoanService (kr.elice.library.api)
  Loan borrow(String memberId, String bookId, int daysUntilDue)
  void giveBack(String loanId)
  int  activeCount(String memberId)
  boolean hasOverdue(String memberId)
```

## 수용기준 (Acceptance Criteria)

### AC-0 정상 대출
GIVEN 회원과 도서가 모두 존재하고 한도·연체 조건에 해당하지 않을 때
WHEN  클라이언트가 대출을 요청하면
THEN  새 대출이 생성되어 반환된다.

### AC-1 대출 한도 (LOAN_LIMIT_EXCEEDED)
GIVEN 한 회원의 활성 대출 수가 이미 5건일 때
WHEN  해당 회원이 새로 대출을 요청하면
THEN  LibraryException(LOAN_LIMIT_EXCEEDED) 이 발생하고 대출이 생성되지 않는다.
NOTE  활성 대출 = 반납되지 않은 대출. 한도 상수 = 5.

### AC-2 연체 거부 (OVERDUE_EXISTS)
GIVEN 한 회원이 기한이 지난(연체) 활성 대출을 하나 이상 보유 중일 때
WHEN  해당 회원이 새로 대출을 요청하면
THEN  LibraryException(OVERDUE_EXISTS) 이 발생하고 대출이 생성되지 않는다.
NOTE  daysUntilDue < 0 이면 연체 상태. Loan.isOverdue() 로 판정.

### AC-3 반납
WHEN  클라이언트가 대출 식별자로 반납을 요청하면
THEN  해당 대출이 비활성(반납 완료) 상태가 된다.
IF 해당 식별자의 대출이 없으면 LibraryException(NOT_FOUND).

## 구현 규약

- 클래스명: `NewLoanService` (패키지: `kr.elice.library.springboot`)
- 인터페이스: `kr.elice.library.api.LoanService` 구현
- **도서·회원 조회는 반드시 `platform.CatalogRouter` 경유** (직접 참조 금지)
- 저장소: 공유 `LoanStore` 주입
- 빈 이름: `newLoanService` (라우터가 자동 선택)
- AC-1, AC-2 검사 순서: AC-1 먼저, AC-2 나중 (레거시와 동일)
