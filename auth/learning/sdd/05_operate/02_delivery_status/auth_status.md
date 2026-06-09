# Auth Service 배포 상태 (2026-06-09)

## 현재 상태

- 환경: DEV (로컬 인메모리 데모)
- 릴리스: 회원가입 OTP 초기 구현

## 라이브 기준

| 항목 | 상태 |
| --- | --- |
| proof (pytest 10/10) | PASS |
| UI parity (1/1) | PASS |
| 빌드 (`compileall`) | PASS |

## 모니터링

- 자동화 게이트: `proof/run_proof.py` + `run_ui_parity.py`
- 수동 확인: `tmp/proof-results.json`

## 잔존 위험

| 위험 | 수준 | 비고 |
| --- | --- | --- |
| 인메모리 저장소 | 낮음 | 데모 범위 내 허용 |
| SMTP 미연동 | 낮음 | 데모 범위 내 허용 |
| 동시성 미검증 | 낮음 | 단일 스레드 데모 |

## 롤아웃 이력

| 날짜 | 내용 | 결과 |
| --- | --- | --- |
| 2026-06-09 | 회원가입 OTP 초기 구현 (DEV) | proof 10/10 · ui_parity 1/1 |
