# 04_verify · 검증 요약 (realprice_ingest)

> 보유 검증 상태입니다. 명령 수준 증거를 포함합니다.

## 1. 단위 테스트 (오프라인·결정적)

### 실행 명령
```bash
JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10 \
  ./gradlew test --no-daemon
```

### 결과: BUILD SUCCESSFUL (exit code 0)
```
> Task :common:test
> Task :ingestion-service:test
> Task :analytics-service:test
> Task :transaction-service:test

BUILD SUCCESSFUL in 32s
22 actionable tasks: 22 executed
```

### AC별 검증 매핑

| AC | 테스트 클래스 | 검증 내용 | 결과 |
| --- | --- | --- | --- |
| AC-1 | `AptTransactionNormalizerTest#normalizesRawItem` | raw item → AptTransaction 정규화, sggCd·aptNm·area·금액 검증 | PASS |
| AC-3 (변환) | `DealAmountParserTest#parsesCommaSeparatedAmount` | " 82,500" → 825,000,000 등 3케이스 | PASS |
| AC-3 (거부) | `DealAmountParserTest#rejectsInvalidAmount` | 빈값·한글 → IllegalArgumentException | PASS |
| AC-3 (해제표시) | `AptTransactionNormalizerTest#marksCanceledDeal` | cdealType=O → canceled=true | PASS |
| AC-4 | `IdempotentUpsertTest#reingestionDoesNotDuplicate` | 동일 배치 2회 적재 → first=1, second=0, size=1 | PASS |
| AC-5 (홀수) | `MarketStatCalculatorTest#medianOfOddCount` | 3건 중위 800,000,000 | PASS |
| AC-3·AC-5 (해제제외) | `MarketStatCalculatorTest#excludesCanceledDeals` | 해제 이상치 제외 후 중위 750,000,000 | PASS |
| AC-5 (빈집합) | `MarketStatCalculatorTest#emptyWhenNoTrades` | 거래 없음 → tradeCount=0 | PASS |

---

## 2. 아키텍처 게이트 (오프라인·결정적)

### 실행 명령
```bash
python3 sdd/99_toolchain/01_automation/run_arch_check.py
```

### 결과: PASS (7/7)
```
  [PASS] 필수 7개 모듈 포함 : 7/7
  [PASS] common이 도메인 모듈에 역의존하지 않음 : 공유 계약 독립
  [PASS] ingestion-service → common 계약 의존 : import 확인
  [PASS] transaction-service → common 계약 의존 : import 확인
  [PASS] analytics-service → common 계약 의존 : import 확인
  [PASS] 게이트웨이 3개 라우트 정의 : ingest·transactions·market-stats
  [PASS] analytics가 transaction 조회 (CQRS read 분리) : lb://transaction-service
RESULT: PASS (7/7)
```

---

## 3. 서비스 부팅 E2E (Docker, stub 프로필)

### 실행 명령
```bash
GW=http://localhost:8090 JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10 \
  bash lab.sh e2e
# (주의: docker-compose.yml gateway 포트 8090:8080, 호스트 8080은 다른 프로세스 점유)
```

### 결과: PASS (exit code 0)
```
[e2e] ingest 응답: {"upserted":5,"lawdCd":"11110","dealYmd":"202405"}
[e2e] 재수집 응답(멱등): {"upserted":0,"lawdCd":"11110","dealYmd":"202405"}
[e2e] stats 응답: {"sggCd":"11110","dealYear":2024,"dealMonth":5,
                   "tradeCount":4,"medianPriceWon":850000000,"medianPricePerM2Won":12215051}
[e2e] 검증: tradeCount=4 (기대 4), medianPriceWon=850000000 (기대 850000000)
[e2e] PASS: 게이트웨이→수집(stub)→멱등 적재→CQRS 조회 E2E 통과 (해제 1건 제외)
```

### E2E 검증 항목

| 항목 | 검증 내용 | 결과 |
| --- | --- | --- |
| AC-1 (수집) | stub 5건 수집·적재 upserted=5 | PASS |
| AC-4 (멱등) | 동일 구간 재수집 upserted=0 | PASS |
| AC-3 (해제 제외) | 해제 1건 빠져 tradeCount=4 | PASS |
| AC-5 (CQRS) | analytics read model 중위 850,000,000원 | PASS |
| AC-R (라우팅) | 게이트웨이→수집·거래원장·분석 라우팅 무손상 | PASS |

---

## 4. data.go.kr 실호출 통합 테스트 (조건부)

`MOLIT_SERVICE_KEY` 환경변수 설정 시 활성화됩니다.

```bash
export MOLIT_SERVICE_KEY=<인증키>
JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10 \
  ./gradlew :ingestion-service:test --tests "*.MolitApiClientIT"
```

- 테스트 클래스: `MolitApiClientIT` (`@EnabledIfEnvironmentVariable`)
- 학습 환경에서는 API 키 없이 stub E2E로 대체 검증됨

---

## 5. 회귀 범위

- **직접 대상**: common, ingestion-service, transaction-service, analytics-service
- **공유 계약**: `AptTransaction.naturalKey()`, `DealAmountParser.toWon()` — 세 모듈이 의존
- **플랫폼(AC-R)**: api-gateway, config-server, service-discovery — E2E 경로에서 무손상 확인

---

## 6. 잔류 위험 (해결 현황)

| 항목 | 이전 상태 | 현재 상태 |
| --- | --- | --- |
| E2E stub 프로필 | 미실행 | **RESOLVED**: Docker E2E PASS |
| data.go.kr 실호출 | 테스트 없음 | **RESOLVED**: MolitApiClientIT 추가 (조건부 활성) |
| PROD 환경 분리 | 없음 | **ACCEPTED**: 학습 환경 단일 구성, DEV/PROD 분리 out-of-scope |
