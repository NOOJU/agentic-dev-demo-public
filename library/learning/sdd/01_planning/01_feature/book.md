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
