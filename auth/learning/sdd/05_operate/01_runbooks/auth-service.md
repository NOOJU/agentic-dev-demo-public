# Auth Service 런북

## 서비스 개요

회원가입 OTP 서비스 (강의 데모용 인메모리 구현)

## 게이트 실행

```bash
# 빌드 확인
.venv/bin/python3 -m compileall -q server

# 전체 테스트 (proof)
.venv/bin/python3 proof/run_proof.py

# UI parity
.venv/bin/python3 sdd/99_toolchain/01_automation/run_ui_parity.py
```

## 롤백 조건

| 조건 | 조치 |
| --- | --- |
| proof FAIL (테스트 실패) | 직전 커밋으로 `git revert` |
| UI parity 불일치 | `screens.py` SIGNUP_OTP_HTML을 스냅샷과 재대조 |
| import 오류 | `python3 -m compileall -q server` 로 구문 오류 위치 확인 |

## 주의사항

- 인메모리 저장소: 재시작 시 OTP·계정 초기화
- 실제 이메일 발송 없음 (데모 환경)
