# 스트랭글러 전환 정책

> 이 문서는 레거시 → 신규 스프링부트 전환의 규약입니다.
> 모든 구현체와 라우터 설정은 이 정책을 따릅니다.

## 1. 패키지 규약

| 역할 | 패키지 |
|------|--------|
| 레거시 구현 | `kr.elice.library.legacy` |
| **신규 구현 (작업 공간)** | `kr.elice.library.springboot` |
| 인터페이스·경계 | `kr.elice.library.api` |
| 도메인 모델 | `kr.elice.library.domain` |
| 앞단 라우터 | `kr.elice.library.platform` |

## 2. 클래스 이름 규약

신규 구현은 반드시 아래 이름을 사용합니다.
스프링 빈 이름(`newBookService` …)이 이 이름에서 자동 파생되어 라우터가 선택합니다.

| 모듈 | 신규 클래스명 | 구현 인터페이스 |
|------|--------------|-----------------|
| 도서 | `NewBookService` | `BookService` |
| 회원 | `NewMemberService` | `MemberService` |
| 대출 | `NewLoanService` | `LoanService` |

## 3. 라우터 경유 원칙

- `NewLoanService` 는 도서·회원을 **직접 참조하지 않습니다**.
- 반드시 `platform.CatalogRouter.books()` / `CatalogRouter.members()` 로 활성 구현을 받아 호출합니다.
- 이유: 전환 중간 상태(도서=new, 회원=legacy 등 혼재)에서도 올바른 구현을 선택해야 하기 때문입니다.

## 4. 전환 스위치

`src/main/resources/migration.properties` 의 값으로 라우팅을 제어합니다.

```properties
module.books=legacy|new
module.members=legacy|new
module.loans=legacy|new
```

- `legacy` → 레거시 구현(`legacyBookService` …) 사용
- `new` → 신규 구현(`newBookService` …) 사용
- 신규로 설정했는데 구현 클래스가 없으면 라우터가 기동 시 오류를 냅니다.

## 5. 전환 순서

1. **도서(books)** — 독립 모듈, 먼저 전환
2. **회원(members)** — 독립 모듈, 도서 이후 전환
3. **대출(loans)** — 도서·회원 의존, 마지막 전환

## 6. 완료 조건

아래 두 조건을 모두 만족하면 전환 완료입니다.

1. `python3 sdd/99_toolchain/01_automation/run_strangler_check.py` → `전환 3/3 · PASS`
2. `./lab.sh verify` (LibraryAcceptanceTest) → `BUILD SUCCESS`

## 7. 공유 저장소 원칙

`BookStore`, `MemberStore`, `LoanStore` 는 레거시·신규 구현이 같은 인스턴스를 공유합니다.
전환 중간 상태에서도 데이터 일관성이 유지됩니다.
