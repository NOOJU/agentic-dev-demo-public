# 04_verify · 테스트 증거

## 실행 명령

```bash
export JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10
./gradlew test --console=plain
```

## 결과 요약

```
BUILD SUCCESSFUL
> Task :test

3/3 PASS  failures=0  errors=0  skipped=0
```

## Python 게이트 결과

```
[strangler] 전환 3/3 · 전환 완료
RESULT: strangler PASS

RESULT: 전환 완료 증거 PASS — 모든 항목 확인됨
```

## JUnit 테스트 목록

| 클래스 | 테스트 | 결과 |
| --- | --- | --- |
| LibraryAcceptanceTest | 정상 흐름: 회원·도서를 만들고 대출·반납이 동작한다 | PASS |
| LibraryAcceptanceTest | AC-1: 대출 한도 5권을 넘기면 여섯 번째 대출이 거부된다 | PASS |
| LibraryAcceptanceTest | AC-2: 연체 중인 회원은 새 대출이 거부된다 | PASS |

## AC 매핑 확인

| AC | 테스트 | 결과 |
| --- | --- | --- |
| S-BOOK-01~03 | healthyFlow | PASS |
| S-MEM-01~02 | healthyFlow | PASS |
| AC-1 (대출 한도) | ac1_loanLimit | PASS |
| AC-2 (연체 거부) | ac2_overdueBlocks | PASS |
| AC-3 (반납) | healthyFlow | PASS |
