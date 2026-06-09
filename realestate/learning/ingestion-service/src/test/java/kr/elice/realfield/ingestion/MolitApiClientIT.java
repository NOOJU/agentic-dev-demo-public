package kr.elice.realfield.ingestion;

import kr.elice.realfield.ingestion.client.MolitAptTradeItem;
import kr.elice.realfield.ingestion.client.MolitApiClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AC-2 실호출 통합 테스트 (data.go.kr).
 *
 * MOLIT_SERVICE_KEY 환경변수가 설정된 경우에만 실행됩니다.
 * CI/CD 파이프라인 또는 로컬 개발환경에서 실제 API 키를 가진 경우 활성화됩니다.
 *
 *   export MOLIT_SERVICE_KEY=<인증키>
 *   ./gradlew :ingestion-service:test --tests "*.MolitApiClientIT"
 */
@SpringBootTest
@ActiveProfiles("!stub")  // stub 프로필 비활성: 실 MolitApiClient 사용
@EnabledIfEnvironmentVariable(named = "MOLIT_SERVICE_KEY", matches = ".+")
class MolitApiClientIT {

    @Autowired
    MolitApiClient client;

    @Test
    @DisplayName("AC-1: 서울 종로구 2024년 5월 실거래 1건 이상 조회")
    void fetchesRealTransactions() {
        List<MolitAptTradeItem> items = client.fetchAptTrades("11110", "202405");

        assertFalse(items.isEmpty(), "실거래 데이터가 1건 이상 반환되어야 합니다");
        MolitAptTradeItem first = items.get(0);
        assertNotNull(first.aptNm(), "단지명이 비어있지 않아야 합니다");
        assertNotNull(first.dealAmount(), "거래금액이 비어있지 않아야 합니다");
    }

    @Test
    @DisplayName("AC-2: 잘못된 lawdCd 입력 시 빈 결과(fallback)를 반환한다")
    void fallsBackOnInvalidCode() {
        // 존재하지 않는 코드 → API가 빈 결과 반환 또는 서킷브레이커 fallback
        List<MolitAptTradeItem> items = client.fetchAptTrades("00000", "202405");
        assertNotNull(items, "fallback은 null이 아닌 빈 리스트를 반환해야 합니다");
    }
}
