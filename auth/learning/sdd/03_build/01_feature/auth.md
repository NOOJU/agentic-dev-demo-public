# 회원가입 OTP · 빌드 요약

## 구현 범위

| 모듈 | 경로 | 역할 |
| --- | --- | --- |
| OTPService | `server/contexts/auth/otp.py` | OTP 발급·검증·만료(TTL 300s)·잠금(5회) |
| SignupService | `server/contexts/auth/signup.py` | OTP 통과 후 계정 생성, 멱등 보장 |
| IdempotencyStore | `server/shared/idem.py` | SHA-256 키 기반 중복 실행 차단 |
| screens | `server/contexts/auth/screens.py` | signup_otp HTML 렌더 (UI parity 대상) |
| LoginService | `server/contexts/auth/login.py` | 기존 로그인 흐름 (회귀 보호 대상) |

## 모듈

| 모듈 | 경로 | 역할 |
| --- | --- | --- |
| OTPService | `server/contexts/auth/otp.py` | OTP 발급·검증·만료·잠금 (email_service 옵션 추가) |
| SignupService | `server/contexts/auth/signup.py` | OTP 통과 후 계정 생성, 멱등 보장 |
| EmailService | `server/contexts/auth/email.py` | transport 주입 SMTP 알림 |
| app.handle | `server/app.py` | 최소 HTTP dict 핸들러 (smoke 대상) |

## 테스트

| 파일 | 케이스 수 | 종류 | 커버 AC |
| --- | --- | --- | --- |
| `tests/test_otp.py` | 4 | 단위 | AC-1, AC-3, AC-4 |
| `tests/test_signup.py` | 3 | 단위 | AC-1, AC-2, AC-5 |
| `tests/test_screen_parity.py` | 2 | 단위 | AC-6 |
| `tests/test_regression.py` | 1 | 회귀 | AC-R |
| `tests/test_e2e.py` | 3 | E2E | 전체 흐름 |
| `tests/test_smoke.py` | 5 | Smoke | 모듈·서비스·핸들러 |
| `tests/test_email.py` | 4 | SMTP | 발송 검증 |

## 결정적 테스트 설계

- `OTPService(clock=lambda: clock["t"], otp_gen=lambda: "123456")` — 시계·OTP 주입
- `conftest.py` `otp` / `signup` 픽스처로 모든 테스트가 실시간·난수 비의존

## 현재 사용자 가시 동작

- 이메일+purpose 쌍으로 OTP 발급
- 올바른 OTP 입력 시 계정 생성 (중복 없음)
- 5회 오답 시 잠금, 300초 경과 시 만료
- signup_otp 화면: `<main class="signup">` 구조 (스냅샷 일치)
