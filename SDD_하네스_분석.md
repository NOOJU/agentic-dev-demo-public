# 실습 프로젝트 종합 분석: `agentic-dev-demo`

> SDD 하네스를 중심으로 오늘 진행한 실습 교육 전체를 정리한 문서입니다.
> 6개 타깃 · SDD 스킬 · 게이트 자동화 · 검증 트레일을 실제 파일 기준으로 교차 검증했습니다.

---

## 1. 한눈에 보기 — 이게 무슨 프로젝트인가

[README.md](README.md)가 정의하듯, 이건 **"SDD × Claude Code" 강의의 클론-앤-런 데모 저장소**입니다. 핵심 장치는 `agentic-dev` 하네스 — 각 타깃에 설치된 `.claude/skills/sdd`(+ `.codex/skills/sdd`) 스킬과 `.agentic-dev/contract.json` 계약입니다. 클론하면 바로 `build → proof → verify`가 도는 게 설계 목표입니다.

오늘 다룬 건 난이도/시나리오가 다른 **6개 타깃**이고, 각각 강의 섹션(S03~S17)에 매핑됩니다.

| 타깃 | 시나리오 | 강의 | 기술 | 가르치는 것 |
| --- | --- | --- | --- | --- |
| `sdd-contrast/` | 회원가입 OTP (vibe vs SDD) | S03 | Python 표준 | **명세 유무가 결과를 가른다** (핵심 훅) |
| `auth/` | 회원가입 OTP 서비스 | S05·07·08·09·11·12·16 | Python | proof 게이트 10/10 + UI parity |
| `ecommerce/` | 이커머스 모놀리식 DDD | S10 | Spring Boot | DDD 경계·동시성·아키텍처 게이트 |
| `library/` | 레거시 도서관 strangler 전환 | S13 | Spring Boot | 점진적 레거시 마이그레이션 |
| `realestate/` | 부동산 실거래가 대규모 MSA | S17 | Spring Cloud | MSA·CQRS·사람의 아키텍처 판단 |
| `buddybuddy/` | 메신저 (user·conversation·message) | (신규/untracked) | Spring Boot | DDD + EARS 명세 직접 작성 |

> 모든 데이터는 강의용 가상입니다. realestate만 data.go.kr(국토교통부 실거래가) 실연계를 다루되, 학습 환경에선 stub으로 결정적 대체합니다.

---

## 2. 이 프로젝트의 단 하나의 메시지: **"돌아간다 ≠ 맞다"**

전체를 관통하는 사상은 [sdd-contrast/README.md](sdd-contrast/README.md)에 가장 순수하게 담겨 있습니다. 같은 'OTP 회원가입'을 Claude Code로 **두 번** 만듭니다.

- **라운드 1 (바이브)** — 명세 없이 "OTP 기능 만들어줘"만 던짐 → happy path만 돌아감 → **1/4**
- **라운드 2 (SDD)** — `spec.md`의 수용기준을 주고 구현 → 만료·잠금·멱등까지 충족 → **4/4**

채점 기준 4개는 [acceptance.py](sdd-contrast/acceptance.py)에 코드로 박혀 있습니다 ("이 파일이 3강 데모의 심장").

| 수용기준 | vibe | SDD |
| --- | --- | --- |
| AC-1 정상 발급·검증 | PASS | PASS |
| AC-2 만료 OTP 거부 (TTL 300초) | **FAIL** | PASS |
| AC-3 5회 오류 잠금 (무차별 대입 차단) | **FAIL** | PASS |
| AC-4 재요청 멱등 (계정 1건만) | **FAIL** | PASS |

> "happy path는 그냥 돌아간다. 그런데 만료·잠금·멱등은 **아무도 말하지 않아 그냥 빠졌다.** 게다가 검증 게이트가 없으면 이 빈틈이 그대로 배포된다."

설계가 영리한 두 지점:
1. **같은 채점기를 양쪽에 똑같이** 돌려 대조를 공정하게 만든다.
2. 시간을 실제 시계가 아니라 정수 `t(초)`로 주입해 sleep 없이 만료를 **결정적**으로 재현한다.

나머지 5개 타깃은 이 작은 교훈을 **실제 프로젝트 규모의 게이트**로 확장한 것입니다.

---

## 3. SDD 하네스 심층 분석 (핵심)

하네스의 실체는 [SKILL.md](realestate/learning/.claude/skills/sdd/SKILL.md) — Claude Code의 **스킬(skill)** 입니다. `sdd/`를 "표준 전달 기록(canonical delivery record)"으로 취급하는 저장소에서 모든 개발 요청에 자동 발동되도록 description에 트리거가 깔려 있습니다(`개발해`, `구현해`, `수정해`, `테스트해`, `배포해`, `화면명세서`, `UI` 등).

### 3-1. 강제하는 단 하나의 워크플로 — 5단계 파이프라인

스킬은 "하나의 워크플로를 강제(enforces one workflow)"합니다. 디렉터리 구조 자체가 SDLC 단계입니다.

```
00_sources    요구사항 원문 (raw)
   ↓
01_planning   기능·아키텍처·데이터·API·연계·비기능·보안·테스트 명세  ← 코딩 전 먼저 본다
   ↓
02_plan       실행 가능한 플랜 (scope·가정·수용기준·체크리스트·검증)
   ↓
03_build      구현 요약 (현재 상태만, factual)
   ↓
04_verify     보유 검증 — 명령 수준 증거 + 회귀 범위 + 잔류 위험
   ↓
05_operate    배포·운영 (runbook + delivery_status)  ← rollout이 있을 때만
─────────────
99_toolchain  게이트·생성기·매니페스트 (run_arch_check.py 등)
```

정확한 목적지는 [section-map.md](realestate/learning/.claude/skills/sdd/references/section-map.md)에 번호로 표준화돼 있습니다(`01_feature`, `03_architecture`, `04_data`, `05_api`, `06_iac`, `07_integration`, `08_nonfunctional`, `09_security`, `10_test`). 즉 **"어디에 무엇을 남길지"가 토론거리가 아니라 규약**입니다.

### 3-2. 하네스가 강제하는 규율 (가드레일)

SKILL.md의 핵심은 "문서 폴더 구조"가 아니라 **완료 기준을 끌어올리는 규율**입니다.

1. **계획 우선 (Planning-first)** — "코드 변경이 작아 보인다고 계획 검토를 건너뛰지 마라." 구현이 계획에서 드리프트했으면 **계획 먼저** 고치거나 최소한 드리프트를 기록.
2. **회귀 범위는 필수 산출물** — 직접 대상뿐 아니라 upstream·downstream·shared 표면까지. 공유 라우팅/인증/공통 컴포넌트/계약을 건드리면 범위를 **넓혀야** 함. `02_plan → 03_build → 04_verify`로 끝까지 운반.
3. **단계형 릴리스 게이트** — DEV/PROD가 분리된 repo면: DEV 먼저 배포 → 동일한 full-layer 검증 통과(하드 게이트) → PROD 승격 → PROD에서 **같은** 검증 재실행 → 실패 시 롤백 강제.
4. **스키마 패리티 검증** — 영속성 변경 시 "코드 = 배포된 현실"을 **가정하지 말고** 실제 DEV/PROD 스키마(테이블·컬럼·인덱스·제약·트리거)를 직접 대조.
5. **완료 기준 = 커밋·푸시** — "로컬 편집 상태는 완료가 아니다." 코히어런트 커밋 + 원격 푸시 + (배포가 `main` 기준이면) `origin/main`에 최종 변경 안착까지가 기본 완료선.
6. **증거 없는 완료 금지** — "명령 수준 검증 증거 없이 완료를 주장하지 마라." 채팅 텍스트가 아니라 `sdd/`에 남길 것.

이게 LLM 에이전트의 전형적 실패(그럴듯하게 "다 됐습니다" 선언, happy path만 확인, 회귀 무시)를 **구조로** 막는 장치입니다.

### 3-3. 계약(contract.json) — 결정적 게이트의 진입점

각 타깃의 `.agentic-dev/contract.json`이 "이 repo에서 build/proof/verify가 무엇인가"를 기계가 읽을 형태로 고정합니다. **타깃 성격에 따라 명령이 다르다**는 점이 포인트입니다.

- [realestate](realestate/learning/.agentic-dev/contract.json): `build=./gradlew clean build`, `proof=./lab.sh verify`, `deploy_dev=docker compose up`, `verify_dev=./lab.sh e2e`
- [auth](auth/learning/.agentic-dev/contract.json): `build=python3 -m compileall`, `proof=python3 proof/run_proof.py`, `verify_dev=run_ui_parity.py`

즉 하네스는 언어·스택에 독립적이고, 계약이 그 차이를 흡수합니다.

### 3-4. "사람의 판단"을 박제하는 곳 — 하네스의 철학적 핵심

[realfield_architecture.md](realestate/learning/sdd/01_planning/03_architecture/realfield_architecture.md)가 이 하네스의 진짜 의도를 드러냅니다.

> "이 문서의 결정은 **Claude가 자동으로 뱉은 것이 아니라, 서비스 특성을 보고 사람이 판단해 확정한 것**입니다."

문서는 CQRS 분리, 수집 서비스 격리, 정합 규칙 위치, 동기 vs 이벤트 — 4개의 트레이드오프를 **"결정 / 근거 / 기각한 대안 / 사람의 몫"** 형식으로 박제합니다. SDD 하네스의 분업 사상이 여기 있습니다.

> **경계·트레이드오프 판단은 사람이 발화로 정하고(`01_planning`에 근거와 함께 박제), 그 결과가 지켜야 할 구조 규칙은 게이트가 기계로 강제한다(`99_toolchain`).**

---

## 4. 게이트 자동화 — "사람이 봤다"가 아니라 "게이트가 통과시켰다"

각 타깃은 `99_toolchain`에 **결정적·오프라인 게이트**를 두고, 검증 완료 기준을 그것으로 정의합니다. 2장의 `grade.py`를 프로젝트 규모로 키운 것입니다.

### realestate — 아키텍처 게이트 7/7
[run_arch_check.py](realestate/learning/sdd/99_toolchain/01_automation/run_arch_check.py)가 판정하는 규칙:
- 필수 7개 모듈 존재
- common이 도메인에 역의존하지 않음
- 도메인 3개가 common 계약에 의존
- 게이트웨이 3라우트 노출
- analytics가 transaction을 조회하는 **CQRS 분리**

[검증 트레일](realestate/learning/sdd/04_verify/01_feature/realprice_verify.md)에 단위 8/8, 아키 7/7, Docker E2E(`tradeCount=4·중위 850,000,000원`), data.go.kr 조건부 통합 테스트, 회귀 범위, 잔류 위험까지 명령 증거로 기록.

### ecommerce — DDD 경계 게이트
[README](ecommerce/learning/sdd/99_toolchain/01_automation/README.md)가 판정하는 규칙:
- domain이 application·infrastructure·web을 import하지 않음(도메인 순수성)
- 컨텍스트 의존 그래프 무순환

실제로 **"이 데모를 만드는 과정에서 게이트가 순환을 한 번 잡아냈고, 취소 엔드포인트를 checkout으로 옮겨 바로잡았다"** — 게이트가 살아있다는 증거. [proof_evidence](ecommerce/learning/sdd/04_verify/10_test/proof_evidence.md): 단위 14 + E2E 9 = **23/23**, 동시성 증빙(재고 50에 100스레드 → 정확히 50건만 성공).

### library — 스트랭글러 게이트 3/3
[전환 정책](library/learning/sdd/99_toolchain/02_policies/strangler-migration-policy.md) 기준으로 `run_strangler_check.py` + `gen_proof_evidence.py`가 전환율과 계약 일치를 판정.

---

## 5. 타깃별 핵심 학습 포인트

- **auth (Python)** — proof=pytest 게이트 **10/10**, 배포 비가용 환경을 위한 **UI parity**(Playwright exactness의 결정적 대체)와 HTML 스냅샷 검증. 최근 커밋 "SDD 하네스 기반 회원가입 OTP 전체 구현"이 이 트레일을 완성.

- **ecommerce (S10)** — DDD 모놀리식. 상품·재고·장바구니·주문·결제·체크아웃을 bounded context로 나누되 **한 프로세스 안에서** 경계 붕괴를 게이트로 방어. oversell 방지·멱등·환불 같은 상태 전이를 9개 E2E로 고정.

- **library (S13)** — **스트랭글러 패턴**. 레거시를 한 번에 갈아엎지 않고 `legacy|new` 스위치([migration.properties](library/learning/src/main/resources/migration.properties))로 모듈별 점진 전환. [NewBookService](library/learning/src/main/java/kr/elice/library/springboot/NewBookService.java) 같은 `New*` 구현이 같은 인터페이스를 만족하고, `NewLoanService`는 도서·회원을 **직접 참조 금지**, 반드시 `CatalogRouter` 경유 — 혼재 상태(도서=new·회원=legacy)에서도 정합 유지. 전환 순서도 의존성대로(도서→회원→대출).

- **realestate (S17)** — 가장 큰 타깃. Spring Cloud MSA(Eureka·Config·Gateway + ingestion·transaction·analytics + common), CQRS, 회복력(재시도·서킷), 외부 API 실연계를 stub으로 결정적 대체. **사람의 아키텍처 판단**을 명시적으로 가르치는 유일한 타깃.

- **buddybuddy (신규)** — 메신저. [feature_spec](buddybuddy/learning/sdd/01_planning/01_feature/buddybuddy_feature_spec.md)이 **EARS 패턴**(Ubiquitous/Event-driven/State-driven/Unwanted)으로 AC를 쓰고 **AC ↔ 테스트 1:1 매핑**을 강제하는 모범 사례. 아직 git에 untracked(작업 중 결과물).

---

## 6. 반복되는 실습 장치 (메타 학습)

- **init / learning / complete 3분할** — `realestate/init`은 도메인 코드 **3개**(빈 스텁), `learning`과 `complete`는 **26개**. 즉 **init = 시작 스텁, learning = 학생 작업 공간, complete = 참고 정답**.

- **lab.sh — 멱등 실습 하네스** ([realestate/learning/lab.sh](realestate/learning/lab.sh)): `reset`(도메인 구현만 비우고 스펙·테스트·게이트는 보존) → 발화로 구현 or `solve`(정답 스냅샷 복원) → `verify`(아키 7 + 단위 8) → `e2e`(docker 6서비스 부팅). **"reset→구현→verify를 몇 번 반복해도 같은 결과로 수렴"** — 난수·실시간·네트워크 비의존이라 결정적. 강의 라이브가 막혔을 때의 `solve` 폴백까지 설계.

- **EARS 명세 + AC↔테스트 1:1** — 모든 타깃이 요구사항을 EARS로 검증 가능한 AC로 옮기고, 각 AC를 테스트 한 케이스에 묶습니다.

---

## 7. 그래서 무엇을 배울 수 있었나

1. **명세가 품질을 만든다** — "돌아간다(vibe)"와 "맞다(spec)"는 다르다. 빠진 요구사항은 조용히 배포된다. (S03이 1/4 vs 4/4로 체화)
2. **SDD 하네스 = 에이전틱 개발의 안전벨트** — 5단계 폴더가 LLM에게 "계획→구현→검증→운영"을 강제하고, 가드레일이 "다 됐어요" 환각·회귀 누락·미검증 배포를 구조로 차단한다.
3. **사람과 AI의 분업** — 경계·트레이드오프 **판단은 사람**(01_planning에 근거째 박제), 구조 규칙 **집행은 게이트**(99_toolchain). AI에게 아키텍처를 위임하지 않는다.
4. **결정적 게이트가 진짜 완료 기준** — 사람 눈이 아니라 `grade.py`/`run_arch_check.py`/pytest/JUnit의 exit 0이 완료를 정의. 시간·난수·네트워크를 주입·stub으로 제거해 **재현 가능**하게.
5. **시나리오별 설계 패턴** — DDD 경계(ecommerce), 스트랭글러 전환(library), MSA·CQRS(realestate)를 각각 게이트로 강제하며 익힌다.
