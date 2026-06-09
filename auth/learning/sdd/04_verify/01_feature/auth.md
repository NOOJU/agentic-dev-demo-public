# 회원가입 OTP · 기능 검증 요약

## 검증 결과 (2026-06-09)

| AC | 테스트 | 결과 |
| --- | --- | --- |
| AC-1 (OTP 발급) | `test_otp_issue_and_verify` | PASS |
| AC-2 (계정 생성) | `test_signup_after_otp` | PASS |
| AC-3 (5회 잠금) | `test_otp_wrong_then_lock` | PASS |
| AC-4 (TTL 만료) | `test_otp_expiry` | PASS |
| AC-5 (멱등) | `test_signup_idempotent` | PASS |
| AC-6 (UI parity) | `test_signup_screen_parity`, `test_signup_screen_essentials` | PASS |
| AC-R (로그인 회귀) | `test_regression_login_existing_account` | PASS |

## 추가 검증 (E2E·Smoke·SMTP)

| 종류 | 케이스 | 결과 |
| --- | --- | --- |
| E2E | 전체 가입→로그인 흐름, 오답 차단, 멱등 | PASS (3/3) |
| Smoke | 모듈 임포트, 서비스 초기화, /health, /otp/issue, 핸들러 체인 | PASS (5/5) |
| SMTP | transport 주입 발송, 미주입 silent, 복수 수신자, 미설정 예외 | PASS (4/4) |

## 게이트 증거

```
proof: PASS · 22/22 passed
ui_parity: 1/1 PASS
```

## 잔존 위험

- 실제 SMTP 발송 없음 (transport 주입 패턴으로 검증 — 운영계 연동 별도 필요)
- 영속성 없음 (재시작 시 계정/OTP 초기화)
- 동시성 경쟁 조건 미검증 (단일 스레드 데모)
- HTTP 서버 실제 소켓 바인딩 미검증 (dict 핸들러 수준)
