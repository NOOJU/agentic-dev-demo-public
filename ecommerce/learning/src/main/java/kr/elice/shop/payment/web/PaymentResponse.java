package kr.elice.shop.payment.web;

import kr.elice.shop.payment.domain.Payment;

/** 결제 REST 응답 표현입니다. */
public record PaymentResponse(String id, String orderId, long amount, String status) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.id(), payment.orderId(), payment.amount().amount(), payment.status().name());
    }
}
