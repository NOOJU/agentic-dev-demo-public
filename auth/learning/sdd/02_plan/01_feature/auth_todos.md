# 회원가입 OTP · todos + 실행 계획

- Owner: auth-team · Status: done
- canonical: sdd/01_planning/01_feature/auth_feature_spec.md

---

## Scope

이메일 OTP 회원가입 기능 (발급·검증·만료·잠금·멱등·화면 parity)

---

## Acceptance Criteria

| Code  | 조건 (EARS) | 테스트 |
| ----- | ----------- | ------ |
| AC-1  | 회원가입 요청 시 (email, purpose) 묶인 6자리 OTP 발급 + TTL 300초 설정 | `test_otp.py` |
| AC-2  | 유효한 OTP 입력 시 계정 생성 완료 | `test_signup.py` |
| AC-3  | 5회 연속 오답 시 해당 OTP 잠금 | `test_otp.py::test_otp_wrong_then_lock` |
| AC-4  | TTL(300초) 경과 시 만료로 거부 | `test_otp.py::test_otp_expiry` |
| AC-5  | 동일 사용자 재가입 요청 시 멱등성 보장 — 계정 중복 생성 없음 | `test_signup.py::test_signup_idempotent` |
| AC-6  | signup_otp 화면이 승인된 디자인 스냅샷과 일치 | `test_screen_parity.py` |
| AC-R  | 기존 로그인 흐름 회귀 없음 | `test_regression.py` |

---

## Execution Checklist

### 1. OTP 발급/검증 (`server/contexts/auth/otp.py`)
- [x] `OTPService.issue(email, purpose)` — 6자리 OTP 생성, TTL=300초
- [x] `OTPService.verify(email, code, purpose)` — 코드 일치 확인
- [x] 실패 카운터 +1, 5회 도달 시 locked 전환
- [x] TTL 초과 시 expired 반환
- [x] clock/otp_gen 주입으로 결정적 테스트 지원

### 2. 회원가입 플로우 (`server/contexts/auth/signup.py`)
- [x] `SignupService.signup(email, code)` — OTP 검증 후 계정 생성
- [x] 멱등성: IdempotencyStore로 중복 가입 차단

### 3. 멱등 처리 (`server/shared/idem.py`)
- [x] `idempotency_key(payload)` — SHA-256 해시 키 생성
- [x] `IdempotencyStore.issue_once(key, fn)` — 중복 실행 차단

### 4. 화면 렌더 (`server/contexts/auth/screens.py`)
- [x] `render("signup_otp")` — 스냅샷과 일치하는 HTML 반환

### 5. 로그인 회귀 (`server/contexts/auth/login.py`)
- [x] `LoginService.login(email)` — 기존 계정 인증

### 6. 테스트 (`tests/`)
- [x] `test_otp.py` — 발급·검증·만료·잠금
- [x] `test_signup.py` — 정상 가입·멱등
- [x] `test_screen_parity.py` — UI parity
- [x] `test_regression.py` — 로그인 회귀

### 7. DEV 게이트
- [x] proof (pytest) — 전체 green
- [x] UI parity — 1/1 PASS

---

## Latest Verification

- proof: PASS (전체 테스트 green)
- ui_parity: 1/1 PASS
