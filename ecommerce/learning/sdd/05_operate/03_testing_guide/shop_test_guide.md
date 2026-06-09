# 구현 검증 테스트 가이드

## 1. 자동화 테스트 (가장 빠름)

```bash
# 23개 테스트 한 번에 실행 (약 30초)
cd /home/devadmin/workspace/sandbox/260609-claude-code-handson/agentic-dev-demo/ecommerce/learning
./gradlew test

# 결과 확인
./gradlew test --info 2>&1 | grep -E "(PASS|FAIL|tests)"
```

---

## 2. DDD 아키텍처 게이트

```bash
# 컨텍스트 순환 없음 + 도메인 계층 순수성 검증
python3 sdd/04_verify/run_arch_check.py src/main/java
```

---

## 3. 직접 curl로 시나리오 테스트

앱을 먼저 띄웁니다:

```bash
./gradlew bootRun --args='--server.port=18080' &
# 또는 8080이 비어있으면
./gradlew bootRun &
```

기동 확인:

```bash
curl -s localhost:18080/api/products | python3 -m json.tool
# 기대: {"items":[],"total":0,...}
```

---

### 시나리오 A — 정상 주문 플로우

```bash
P=18080   # 앱 포트

# 1. 상품 생성
curl -s -X POST localhost:$P/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"티셔츠","price":29000,"initialStock":10}' | python3 -m json.tool

# 2. 장바구니 생성 + 상품 담기 (PROD에 위 응답의 id 입력)
CART=$(curl -s -X POST localhost:$P/api/carts \
  -H 'Content-Type: application/json' \
  -d '{}' | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

PROD=<위에서 받은 product id>

curl -s -X POST localhost:$P/api/carts/$CART/items \
  -H 'Content-Type: application/json' \
  -d "{\"productId\":\"$PROD\",\"quantity\":2}" | python3 -m json.tool

# 3. 체크아웃 → status: CREATED
ORDER=$(curl -s -X POST localhost:$P/api/checkout \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: test-1' \
  -d "{\"cartId\":\"$CART\"}" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

# 4. 결제 → status: PAID
curl -s -X POST localhost:$P/api/payments \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: pay-1' \
  -d "{\"orderId\":\"$ORDER\",\"method\":\"card\"}" | python3 -m json.tool

# 5. 이행 → status: FULFILLED
curl -s -X POST localhost:$P/api/orders/$ORDER/fulfill | python3 -m json.tool
```

---

### 시나리오 B — 엣지케이스 검증

#### B-1. 결제 거절

```bash
# method="declined" 이면 DemoPaymentGateway 가 승인을 거부합니다
curl -s -X POST localhost:$P/api/payments \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: pay-declined' \
  -d "{\"orderId\":\"<CREATED 상태 orderId>\",\"method\":\"declined\"}" | python3 -m json.tool
# 기대: HTTP 402 · {"code":"PAYMENT_DECLINED","message":"..."}
```

#### B-2. 재고 초과 주문

```bash
# stock=10 인 상품을 quantity=20 으로 담고 checkout 시도
curl -s -X POST localhost:$P/api/carts/$CART/items \
  -H 'Content-Type: application/json' \
  -d "{\"productId\":\"$PROD\",\"quantity\":20}" | python3 -m json.tool

curl -s -X POST localhost:$P/api/checkout \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: test-oversell' \
  -d "{\"cartId\":\"$CART\"}" | python3 -m json.tool
# 기대: HTTP 409 · {"code":"INSUFFICIENT_STOCK","message":"..."}
```

#### B-3. 멱등성 확인

```bash
# 같은 Idempotency-Key 로 checkout 을 두 번 호출
curl -s -X POST localhost:$P/api/checkout \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: test-1' \
  -d "{\"cartId\":\"$CART\"}" | python3 -m json.tool
# 기대: 첫 번째 응답과 동일한 id(orderId) 반환 — 주문이 중복 생성되지 않음
```

#### B-4. 주문 취소 + 재고 복원

```bash
# CREATED 또는 PAID 상태 주문 취소
curl -s -X POST localhost:$P/api/orders/$ORDER/cancel | python3 -m json.tool
# 기대: status=CANCELLED

# 취소 후 재고가 원복됐는지 확인
curl -s localhost:$P/api/inventory/$PROD | python3 -m json.tool
# 기대: available 이 취소 전 수량으로 복원
```

#### B-5. 아카이브된 상품 담기 방지

```bash
# 상품 아카이브
curl -s -X POST localhost:$P/api/products/$PROD/archive | python3 -m json.tool

# 아카이브된 상품을 장바구니에 담으려 하면
curl -s -X POST localhost:$P/api/carts/$CART/items \
  -H 'Content-Type: application/json' \
  -d "{\"productId\":\"$PROD\",\"quantity\":1}" | python3 -m json.tool
# 기대: HTTP 409 · {"code":"PRODUCT_ARCHIVED","message":"..."}
```

---

## 검증 체크리스트

| 항목 | 명령 | 기대 결과 |
|------|------|-----------|
| 컴파일 + 전체 테스트 | `./gradlew test` | `23 tests completed, 0 failed` |
| DDD 경계 게이트 | `python3 run_arch_check.py src/main/java` | `PASS` |
| 정상 플로우 | 시나리오 A | `CREATED → PAID → FULFILLED` |
| 결제 거절 | 시나리오 B-1 | `HTTP 402 PAYMENT_DECLINED` |
| 재고 초과 | 시나리오 B-2 | `HTTP 409 INSUFFICIENT_STOCK` |
| 멱등성 | 시나리오 B-3 | 동일 orderId 반환 |
| 취소·재고 복원 | 시나리오 B-4 | `CANCELLED` + available 복원 |
| 아카이브 상품 차단 | 시나리오 B-5 | `HTTP 409 PRODUCT_ARCHIVED` |

> `jq`가 설치돼 있으면 `| python3 -m json.tool` 대신 `| jq .`를 써도 됩니다.
