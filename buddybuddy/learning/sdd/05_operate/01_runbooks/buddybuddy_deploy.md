# 05_operate · 배포·롤백 runbook

> 데모 기준 운영 절차입니다. 단일 모놀리식이므로 배포 단위가 하나입니다.

## 배포 (DEV)

```bash
export JAVA_HOME=/home/devadmin/.local/jdks/jdk-17.0.19+10

./gradlew clean build          # 컴파일 + 테스트 (12/12 green 확인)
./gradlew bootRun              # 8081 포트로 기동 (인메모리 저장소)
```

기동 후 헬스 확인:

```bash
curl -s localhost:8081/api/users   # 빈 목록 []
```

> 포트 점유 시: `--server.port` 를 넘깁니다.
> 예) `./gradlew bootRun --args='--server.port=18081'`

## 스모크 시나리오 (운영 점검)

브라우저 창 두 개로 `http://localhost:8081` 접속:

1. 왼쪽 창: 닉네임 **현주** 입력 → 접속
2. 오른쪽 창: 닉네임 **민수** 입력 → 접속
3. 왼쪽 창에서 버디 **민수** 선택 → 대화방 생성
4. 오른쪽 창에서 버디 **현주** 선택 → 같은 대화방 연결
5. 현주 → "오늘 저녁에 시간 돼?" 전송 → 민수 창에 1초 내 말풍선 도착 확인
6. 민수 → "응 좋아" 전송 → 현주 창에 1초 내 도착 확인

## 롤백

- 모놀리식 단일 아티팩트이므로 직전 빌드 jar 로 교체 후 재기동합니다.
- 인메모리 저장소는 재기동 시 초기화됩니다.

## 운영 전환 시 교체 지점

- `infrastructure/InMemory*Repository` → JPA 어댑터
- 멱등 저장(ConcurrentHashMap 기반) → 분산 멱등 저장소
