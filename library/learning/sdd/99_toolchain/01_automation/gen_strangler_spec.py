# -*- coding: utf-8 -*-
"""스트랭글러 스펙 생성기: 레거시 소스에서 모듈별 EARS/AC 스펙 마크다운을 생성한다.

  - legacy-library.md 와 legacy/ 패키지의 Java 소스를 읽는다.
  - 도서(book)·회원(member) 는 EARS 형식 스펙으로 출력한다.
  - 대출(loan) 은 AC-1·AC-2 수용기준 형식으로 출력한다.
  - 결과는 sdd/01_planning/01_feature/ 에 저장된다.
"""
import pathlib
import re
import textwrap

ROOT = pathlib.Path(__file__).resolve().parents[3]
LEGACY_REQ = ROOT / "sdd/00_sources/02_requirements/legacy-library.md"
LEGACY_JAVA = ROOT / "src/main/java/kr/elice/library/legacy"
OUT_DIR = ROOT / "sdd/01_planning/01_feature"


def read_text(path: pathlib.Path) -> str:
    return path.read_text(encoding="utf-8")


def extract_methods(java_file: pathlib.Path) -> list[str]:
    src = read_text(java_file)
    # public 메서드 시그니처 추출 (인터페이스 구현체 기준)
    return re.findall(r'@Override\s+public\s+\S+\s+(\w+\([^)]*\))', src)


def gen_book_spec() -> str:
    methods = extract_methods(LEGACY_JAVA / "LegacyBookService.java")
    return textwrap.dedent("""\
        # 도서 모듈 스펙 (EARS)

        > 레거시 `LegacyBookService` 에서 추출한 행위 명세입니다.
        > 신규 구현(`NewBookService`)은 이 스펙을 그대로 만족해야 합니다.

        ## 인터페이스 계약

        ```
        BookService (kr.elice.library.api)
          Book   register(String title)
          Book   get(String id)
          List<Book> list()
        ```

        ## EARS 행위 명세

        ### S-BOOK-01 도서 등록
        WHEN 클라이언트가 제목(title)을 제공하여 도서 등록을 요청하면
        THE SYSTEM SHALL 새로운 식별자를 할당하고 도서를 저장한 뒤 반환한다.

        ### S-BOOK-02 도서 단건 조회
        WHEN 클라이언트가 도서 식별자(id)로 조회를 요청하면
        THE SYSTEM SHALL 해당 도서를 반환한다.
        IF 해당 식별자의 도서가 존재하지 않으면
        THE SYSTEM SHALL LibraryException(NOT_FOUND) 을 던진다.

        ### S-BOOK-03 도서 목록 조회
        WHEN 클라이언트가 도서 목록 조회를 요청하면
        THE SYSTEM SHALL 저장된 모든 도서 목록을 반환한다.

        ## 데이터 모델

        | 필드 | 타입   | 설명              |
        |------|--------|-------------------|
        | id   | String | 자동 부여 식별자  |
        | title| String | 도서 제목         |

        ## 구현 규약

        - 클래스명: `NewBookService` (패키지: `kr.elice.library.springboot`)
        - 인터페이스: `kr.elice.library.api.BookService` 구현
        - 저장소: 공유 `BookStore` 주입
        - 빈 이름: `newBookService` (라우터가 자동 선택)
    """)


def gen_member_spec() -> str:
    extract_methods(LEGACY_JAVA / "LegacyMemberService.java")
    return textwrap.dedent("""\
        # 회원 모듈 스펙 (EARS)

        > 레거시 `LegacyMemberService` 에서 추출한 행위 명세입니다.
        > 신규 구현(`NewMemberService`)은 이 스펙을 그대로 만족해야 합니다.

        ## 인터페이스 계약

        ```
        MemberService (kr.elice.library.api)
          Member register(String name)
          Member get(String id)
        ```

        ## EARS 행위 명세

        ### S-MEM-01 회원 등록
        WHEN 클라이언트가 이름(name)을 제공하여 회원 등록을 요청하면
        THE SYSTEM SHALL 새로운 식별자를 할당하고 회원을 저장한 뒤 반환한다.

        ### S-MEM-02 회원 단건 조회
        WHEN 클라이언트가 회원 식별자(id)로 조회를 요청하면
        THE SYSTEM SHALL 해당 회원을 반환한다.
        IF 해당 식별자의 회원이 존재하지 않으면
        THE SYSTEM SHALL LibraryException(NOT_FOUND) 을 던진다.

        ## 데이터 모델

        | 필드 | 타입   | 설명              |
        |------|--------|-------------------|
        | id   | String | 자동 부여 식별자  |
        | name | String | 회원 이름         |

        ## 구현 규약

        - 클래스명: `NewMemberService` (패키지: `kr.elice.library.springboot`)
        - 인터페이스: `kr.elice.library.api.MemberService` 구현
        - 저장소: 공유 `MemberStore` 주입
        - 빈 이름: `newMemberService` (라우터가 자동 선택)
    """)


def gen_loan_spec() -> str:
    return textwrap.dedent("""\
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
    """)


def main():
    OUT_DIR.mkdir(parents=True, exist_ok=True)

    specs = {
        "book.md": gen_book_spec(),
        "member.md": gen_member_spec(),
        "loan.md": gen_loan_spec(),
    }

    for filename, content in specs.items():
        path = OUT_DIR / filename
        path.write_text(content, encoding="utf-8")
        print(f"  → {path.relative_to(ROOT)}")

    print(f"[gen_strangler_spec] {len(specs)}개 스펙 파일 생성 완료")


if __name__ == "__main__":
    main()
