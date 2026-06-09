# 05_operate · 배포 상태

## 현재 상태

| 항목 | 값 |
| --- | --- |
| 빌드 | BUILD SUCCESSFUL |
| 테스트 | 12/12 PASS |
| 배포 환경 | DEV (localhost:8081) |
| 저장소 | 인메모리 (재기동 시 초기화) |
| PROD 배포 | 미진행 (데모 범위) |

## 모니터링

- 데모 수준이므로 별도 모니터링 인프라 없음.
- 기동 확인: `curl -s localhost:8081/api/users`
