# 03_build · 구현 요약 (realprice_ingest)

> 현재 상태 기록입니다. 구현된 범위·모듈·계약만 서술합니다.

## 구현 범위

AC-1~AC-5, AC-R 전체 구현 완료.

## 생성된 파일

### common (공유 계약)
| 파일 | 역할 |
| --- | --- |
| `AptTransaction.java` | 표준 거래 DTO (record). naturalKey()·pricePerSquareMeter() 포함 |
| `DealAmountParser.java` | 만원 콤마 문자열 → 원 단위 long 변환 (AC-3 핵심 정합) |

### ingestion-service
| 파일 | 역할 |
| --- | --- |
| `client/AptTradeSource.java` | 원천 추상화 인터페이스 (프로필 교체 지점) |
| `client/MolitAptTradeItem.java` | data.go.kr XML item raw DTO |
| `client/MolitResponse.java` | data.go.kr 응답 봉투 파서 |
| `client/MolitApiClient.java` | 실호출 클라이언트 (@Retry·@CircuitBreaker, AC-2) |
| `client/StubAptTradeSource.java` | 오프라인 stub (profile=stub, 결정적 5건) |
| `domain/AptTransactionNormalizer.java` | raw→표준 변환 (AC-1·AC-3) |
| `service/IngestionService.java` | 수집 오케스트레이션 → transaction-service 적재 |
| `web/IngestionController.java` | POST /api/v1/ingest/apt-trade |
| `IngestionApplication.java` | @LoadBalanced WebClient.Builder 빈 등록 |

### transaction-service
| 파일 | 역할 |
| --- | --- |
| `port/AptTradeStore.java` | 저장 포트 (헥사고날) |
| `adapter/AptTradeEntity.java` | JPA 엔티티 (natural_key 유니크 제약, AC-4) |
| `adapter/AptTradeRepository.java` | Spring Data JPA 리포지토리 |
| `adapter/JpaAptTradeStore.java` | 포트 JPA 어댑터 |
| `service/TransactionCommandService.java` | 멱등 upsertAll (AC-4) |
| `web/TransactionController.java` | POST /bulk, GET /api/v1/transactions |
| `TransactionApplication.java` | 부트 진입점 |

### analytics-service
| 파일 | 역할 |
| --- | --- |
| `domain/MarketStat.java` | read model DTO (record) |
| `domain/MarketStatCalculator.java` | 해제 제외·중위 집계 (AC-3·AC-5) |
| `service/MarketStatService.java` | transaction-service 조회 → 집계 |
| `web/AnalyticsController.java` | GET /api/v1/market-stats |
| `AnalyticsApplication.java` | @LoadBalanced WebClient.Builder 빈 등록 |

## 런타임 흐름 (구현 반영)

```
POST /api/v1/ingest/apt-trade?lawdCd=11110&dealYmd=202405
  → api-gateway → IngestionController
      → AptTradeSource.fetchAptTrades   (stub 또는 MolitApiClient)
      → AptTransactionNormalizer.normalize  (AC-1, AC-3)
      → POST lb://transaction-service /api/v1/transactions/bulk  (AC-4 멱등)

GET /api/v1/market-stats?sggCd=11110&dealYear=2024&dealMonth=5
  → api-gateway → AnalyticsController
      → GET lb://transaction-service /api/v1/transactions
      → MarketStatCalculator.calculate  (AC-3 해제 제외, AC-5 중위)
```

## 아키텍처 계약 준수 확인

| 판단 | 구현 반영 |
| --- | --- |
| CQRS (판단1) | analytics ↔ transaction 분리, read model 별도 |
| 수집 격리 (판단2) | ingestion-service에만 Resilience4j 회복력 정책 |
| 정합 규칙 1곳 (판단3) | DealAmountParser는 common에만 존재 |
| 동기 HTTP (판단4) | WebClient lb:// 동기 block() 사용 |
