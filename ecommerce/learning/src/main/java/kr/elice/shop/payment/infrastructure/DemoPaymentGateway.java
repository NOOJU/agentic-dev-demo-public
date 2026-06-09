package kr.elice.shop.payment.infrastructure;

import java.util.concurrent.atomic.AtomicLong;
import kr.elice.shop.payment.domain.PaymentGateway;
import kr.elice.shop.shared.Money;
import org.springframework.stereotype.Component;

/**
 * 데모 결제 게이트웨이입니다. 외부 PG 없이 결정적으로 동작합니다.
 * 결제 수단이 "declined" 이면 거절하고, 그 외에는 승인합니다.
 */
@Component
public class DemoPaymentGateway implements PaymentGateway {

    private final AtomicLong sequence = new AtomicLong();

    @Override
    public GatewayResult charge(String orderId, String method, Money amount) {
        boolean approved = !"declined".equalsIgnoreCase(method);
        String transactionId = approved ? "txn_" + sequence.incrementAndGet() : null;
        return new GatewayResult(approved, transactionId);
    }
}
