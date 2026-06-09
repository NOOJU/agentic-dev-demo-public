# signup_otp 화면 검증

## UI Parity 결과

- 스냅샷: `sdd/04_verify/10_test/ui_parity/signup_otp.html`
- 렌더: `server/contexts/auth/screens.render("signup_otp")`
- 대조 결과: **일치**

## 화면 필수 요소

| 요소 | 확인 |
| --- | --- |
| `<h1>인증번호 입력</h1>` | PASS |
| `<input name="otp" inputmode="numeric" maxlength="6"/>` | PASS |
| `<button type="submit">확인</button>` | PASS |
| `<main class="signup">` wrapper | PASS |

## 검증 명령

```bash
.venv/bin/python3 sdd/99_toolchain/01_automation/run_ui_parity.py
# RESULT: ui_parity 1/1  ·  PASS
```
