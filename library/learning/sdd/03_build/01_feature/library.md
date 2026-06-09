# 03_build · 도서관 스트랭글러 전환 current-state

> build 단계가 끝난 현재 구현 상태를 기록합니다.
> 레거시와 신규 구현이 공유 저장소를 통해 공존하며, migration.properties 로 라우팅합니다.

## 패키지 구조

```
src/main/java/kr/elice/library
├── legacy/                          레거시 구현 (시작 코드 · 그대로 유지)
│   ├── LegacyBookService.java
│   ├── LegacyMemberService.java
│   └── LegacyLoanService.java
├── springboot/                      신규 구현 (스트랭글러 작업 공간)
│   ├── NewBookService.java           BookService 구현
│   ├── NewMemberService.java         MemberService 구현
│   └── NewLoanService.java           LoanService 구현 (CatalogRouter 경유)
├── platform/                        앞단 라우터
│   ├── CatalogRouter.java            도서·회원 활성 구현 선택
│   ├── LoanRouter.java               대출 활성 구현 선택
│   └── Routing.java                  공통 라우팅 헬퍼
├── api/                             DDD 경계 인터페이스
│   ├── BookService.java
│   ├── MemberService.java
│   └── LoanService.java
├── domain/                          도메인 모델
│   ├── Book.java
│   ├── Member.java
│   ├── Loan.java
│   └── LibraryException.java
└── store/                           공유 저장소 (레거시·신규 공용)
    ├── BookStore.java
    ├── MemberStore.java
    └── LoanStore.java
```

## 라우팅 상태 (전환 완료)

```properties
module.books=new
module.members=new
module.loans=new
```

## API 표면

| 메서드 | 경로 | 설명 |
| --- | --- | --- |
| POST | /books | 도서 등록 |
| GET  | /books/{id} | 도서 단건 조회 |
| GET  | /books | 도서 목록 조회 |
| POST | /members | 회원 등록 |
| GET  | /members/{id} | 회원 단건 조회 |
| POST | /loans | 대출 (AC-1·AC-2 적용) |
| POST | /loans/{id}/return | 반납 |

## 설계 메모

- 레거시와 신규 구현이 `BookStore·MemberStore·LoanStore` 를 공유합니다.
  전환 중간 상태에서도 데이터 일관성이 유지됩니다.
- `NewLoanService` 는 도서·회원을 직접 참조하지 않고 `CatalogRouter` 를 경유합니다.
  이로써 도서=new, 회원=legacy 처럼 혼재 상태에서도 올바른 구현을 호출합니다.
- AC-1(한도 5권), AC-2(연체 거부) 검사 순서는 레거시와 동일하게 AC-1 → AC-2 순서입니다.
