package kr.elice.shop.payment.application;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import kr.elice.shop.inventory.application.InventoryService;
import kr.elice.shop.ordering.application.OrderService;
import kr.elice.shop.ordering.domain.Order;
import kr.elice.shop.ordering.domain.OrderStatus;
import kr.elice.shop.payment.domain.Payment;
import kr.elice.shop.payment.domain.PaymentGateway;
import kr.elice.shop.payment.domain.PaymentRepository;
import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;
import kr.elice.shop.shared.Money;
import org.springframework.stereotype.Service;

/**
 * 결제 응용 서비스입니다. 결제 승인 시 예약을 확정하고 주문을 PAID 로 전환합니다.
 * 거절되면 주문을 CREATED 로 남기고, 동일 멱등 키 재요청은 기존 결제를 반환합니다.
 * 환불은 캡처된 결제에 한해 허용됩니다.
 */
@Service
public class PaymentService {

    private final OrderService orders;
    private final InventoryService inventory;
    private final PaymentGateway gateway;
    private final PaymentRepository payments;
    private final AtomicLong sequence = new AtomicLong();
    private final Map<String, String> idempotencyKeys = new ConcurrentHashMap<>();

    public PaymentService(
            OrderService orders,
            InventoryService inventory,
            PaymentGateway gateway,
            PaymentRepository payments) {
        this.orders = orders;
        this.inventory = inventory;
        this.gateway = gateway;
        this.payments = payments;
    }

    /** 주문을 결제합니다. 승인 시 예약 확정 + 주문 PAID, 거절 시 PAYMENT_DECLINED. */
    public Payment pay(String orderId, String method, String idempotencyKey) {
        if (idempotencyKey != null) {
            String existingId = idempotencyKeys.get(idempotencyKey);
            if (existingId != null) {
                return get(existingId);
            }
        }
        Order order = orders.get(orderId);
        if (order.status() != OrderStatus.CREATED) {
            throw new DomainException(ErrorCode.ALREADY_PAID, "결제할 수 있는 주문 상태가 아닙니다");
        }

        Money amount = order.totalAmount();
        PaymentGateway.GatewayResult result = gateway.charge(orderId, method, amount);
        if (!result.approved()) {
            throw new DomainException(ErrorCode.PAYMENT_DECLINED, "결제가 거절되었습니다");
        }

        Payment payment =
                Payment.capture("pay_" + sequence.incrementAndGet(), orderId, amount, result.transactionId());
        payments.save(payment);

        for (String reservationId : order.reservationIds()) {
            inventory.confirm(reservationId);
        }
        orders.markPaid(orderId, payment.id());

        if (idempotencyKey != null) {
            idempotencyKeys.put(idempotencyKey, payment.id());
        }
        return payment;
    }

    public Payment get(String id) {
        return payments.findById(id)
                .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "결제를 찾을 수 없습니다: " + id));
    }

    /** 결제 식별자로 환불합니다. */
    public Payment refund(String paymentId) {
        Payment payment = get(paymentId);
        payment.refund();
        return payments.save(payment);
    }

    /** 주문 식별자로 환불합니다. 취소 보상 흐름에서 사용합니다. */
    public Payment refundByOrder(String orderId) {
        Payment payment = payments.findByOrderId(orderId)
                .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "주문의 결제를 찾을 수 없습니다: " + orderId));
        payment.refund();
        return payments.save(payment);
    }
}
