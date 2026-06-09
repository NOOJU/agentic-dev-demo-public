# Proof 실행 증거 (2026-06-09)

## 실행 명령

```bash
.venv/bin/python3 proof/run_proof.py
```

## 결과

```
[proof] PASS · 22/22 passed → tmp/proof-results.json
```

## 테스트 목록

| 테스트 | 종류 | 상태 |
| --- | --- | --- |
| test_e2e_full_signup_and_login | E2E | PASS |
| test_e2e_wrong_otp_blocks_signup | E2E | PASS |
| test_e2e_duplicate_signup_idempotent | E2E | PASS |
| test_email_otp_sent_on_issue | SMTP | PASS |
| test_email_not_sent_without_service | SMTP | PASS |
| test_email_multiple_recipients | SMTP | PASS |
| test_email_real_send_raises_without_transport | SMTP | PASS |
| test_otp_issue_and_verify | 단위 | PASS |
| test_otp_no_issue | 단위 | PASS |
| test_otp_wrong_then_lock | 단위 | PASS |
| test_otp_expiry | 단위 | PASS |
| test_regression_login_existing_account | 회귀 | PASS |
| test_signup_screen_parity | UI parity | PASS |
| test_signup_screen_essentials | UI parity | PASS |
| test_signup_after_otp | 단위 | PASS |
| test_signup_rejected_wrong_otp | 단위 | PASS |
| test_signup_idempotent | 단위 | PASS |
| test_smoke_all_modules_importable | Smoke | PASS |
| test_smoke_services_init | Smoke | PASS |
| test_smoke_health_endpoint | Smoke | PASS |
| test_smoke_otp_issue_endpoint | Smoke | PASS |
| test_smoke_signup_flow_via_handler | Smoke | PASS |

## UI Parity

```
화면: signup_otp
스냅샷: sdd/04_verify/10_test/ui_parity/signup_otp.html
UI parity (스냅샷 대조): 일치
RESULT: ui_parity 1/1  ·  PASS
```
