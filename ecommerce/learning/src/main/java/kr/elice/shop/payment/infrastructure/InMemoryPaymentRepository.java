package kr.elice.shop.payment.infrastructure;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import kr.elice.shop.payment.domain.Payment;
import kr.elice.shop.payment.domain.PaymentRepository;
import org.springframework.stereotype.Repository;

/** 결제 저장소의 인메모리 어댑터입니다. */
@Repository
public class InMemoryPaymentRepository implements PaymentRepository {

    private final Map<String, Payment> store = new ConcurrentHashMap<>();

    @Override
    public Payment save(Payment payment) {
        store.put(payment.id(), payment);
        return payment;
    }

    @Override
    public Optional<Payment> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Payment> findByOrderId(String orderId) {
        return store.values().stream()
                .filter(p -> p.orderId().equals(orderId))
                .findFirst();
    }
}
