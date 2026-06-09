# 05_operate · 배포·롤백 runbook

> 스트랭글러 전환 완료 후 운영 절차입니다.
> 세 모듈 모두 `new` 상태이므로 신규 구현만 동작합니다.

## 테스트 실행

```bash
export JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10

cd library/learning
./gradlew clean test --console=plain    # LibraryAcceptanceTest 3개 green 확인
```

## 서버 기동 (DEV)

```bash
export JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10

./gradlew bootRun
```

기동 후 헬스 확인:

```bash
curl -s -X POST localhost:8080/books \
  -H 'Content-Type: application/json' \
  -d '{"title":"클린 아키텍처"}'
# → {"id":"...","title":"클린 아키텍처"}
```

## 스모크 시나리오

```bash
# 1. 회원 등록
MEMBER=$(curl -s -X POST localhost:8080/members \
  -H 'Content-Type: application/json' \
  -d '{"name":"김회원"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

# 2. 도서 등록
BOOK=$(curl -s -X POST localhost:8080/books \
  -H 'Content-Type: application/json' \
  -d '{"title":"클린 코드"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

# 3. 대출
LOAN=$(curl -s -X POST localhost:8080/loans \
  -H 'Content-Type: application/json' \
  -d "{\"memberId\":\"$MEMBER\",\"bookId\":\"$BOOK\"}" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

# 4. 반납
curl -s -X POST localhost:8080/loans/$LOAN/return
```

## 전환 상태 확인

```bash
python3 sdd/99_toolchain/01_automation/run_strangler_check.py
# → 전환 3/3 · 전환 완료 · PASS
```

## 롤백 (모듈 단위 가능)

`migration.properties` 에서 해당 모듈을 `legacy` 로 되돌립니다.

```properties
module.books=legacy    # 도서만 레거시로 롤백
module.members=new
module.loans=new
```

재기동 없이 즉시 적용됩니다 (Spring @Value 리프레시 불필요 — 기동 시 읽음).

> 완전 초기화: `./lab.sh reset` 으로 springboot/ 비우고 전부 legacy 로 되돌립니다.
