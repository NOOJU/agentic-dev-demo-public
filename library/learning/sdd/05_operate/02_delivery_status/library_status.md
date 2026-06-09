# 05_operate · 배포 상태

## 현재 상태

| 항목 | 값 |
| --- | --- |
| 전환 게이트 | 3/3 PASS |
| 증거 검증 | PASS (CatalogRouter·AC-1·AC-2 확인) |
| JUnit 테스트 | 미실행 (Java 환경 설치 필요) |
| 라우팅 상태 | books·members·loans 모두 `new` |
| 배포 환경 | DEV (localhost:8080) |
| 저장소 | 인메모리 (재기동 시 초기화) |

## 모듈별 전환 현황

| 모듈 | 레거시 | 신규 | 상태 |
| --- | --- | --- | --- |
| books | LegacyBookService | NewBookService | 전환 완료 |
| members | LegacyMemberService | NewMemberService | 전환 완료 |
| loans | LegacyLoanService | NewLoanService | 전환 완료 |

## 다음 단계

- Java 설치 후 `./gradlew test` 실행 → `proof_evidence.md` 업데이트
- PROD 배포 시: 인메모리 저장소 → JPA 어댑터 교체
