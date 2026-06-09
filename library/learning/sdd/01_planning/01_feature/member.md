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
