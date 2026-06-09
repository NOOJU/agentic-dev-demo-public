package kr.elice.shop.payment.domain;

import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;
import kr.elice.shop.shared.Money;

/**
 * 결제 애그리거트입니다. 게이트웨이 승인으로 CAPTURED 상태로 생성되며,
 * 캡처된 결제에 한해 환불(REFUNDED)할 수 있습니다.
 */
public class Payment {

    private final String id;
    private final String orderId;
    private final Money amount;
    private final String transactionId;
    private PaymentStatus status;

    private Payment(String id, String orderId, Money amount, String transactionId) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.transactionId = transactionId;
        this.status = PaymentStatus.CAPTURED;
    }

    public static Payment capture(String id, String orderId, Money amount, String transactionId) {
        return new Payment(id, orderId, amount, transactionId);
    }

    public void refund() {
        if (status != PaymentStatus.CAPTURED) {
            throw new DomainException(ErrorCode.REFUND_NOT_ALLOWED, "캡처된 결제만 환불할 수 있습니다");
        }
        this.status = PaymentStatus.REFUNDED;
    }

    public String id() {
        return id;
    }

    public String orderId() {
        return orderId;
    }

    public Money amount() {
        return amount;
    }

    public String transactionId() {
        return transactionId;
    }

    public PaymentStatus status() {
        return status;
    }
}
