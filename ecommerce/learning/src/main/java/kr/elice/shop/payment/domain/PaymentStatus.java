package kr.elice.shop.payment.domain;

/** 결제 상태입니다. 승인되면 CAPTURED, 환불되면 REFUNDED 입니다. */
public enum PaymentStatus {
    CAPTURED,
    REFUNDED
}
