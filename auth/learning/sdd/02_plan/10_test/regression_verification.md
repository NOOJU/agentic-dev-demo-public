# 회귀 검증 계획

## 직접 표면

- `server/contexts/auth/otp.py` — OTP 발급·검증·만료·잠금
- `server/contexts/auth/signup.py` — 회원가입 플로우
- `server/contexts/auth/screens.py` — signup_otp 화면 렌더
- `server/shared/idem.py` — 멱등 처리

## 공유/상위 표면 (회귀 범위)

- `server/contexts/auth/login.py` — 기존 로그인 흐름 (회원가입 추가로 깨지면 안 됨)

## 선택된 회귀 슬라이스

| 슬라이스 | 테스트 | 정당화 |
| --- | --- | --- |
| 로그인 흐름 | `test_regression.py::test_regression_login_existing_account` | 로그인은 signup과 accounts를 공유 — 회원가입이 계정 구조를 변경하면 깨질 수 있음 |
| UI 화면 렌더 | `test_screen_parity.py` | screens 모듈은 독립적이나 import 경로 변경 시 회귀 가능 |

## 제외 사항

- 외부 이메일 발송: 데모 환경에서 실제 SMTP 없음 (in-memory only)
- DB 스키마: 인메모리 dict 사용, 마이그레이션 없음
