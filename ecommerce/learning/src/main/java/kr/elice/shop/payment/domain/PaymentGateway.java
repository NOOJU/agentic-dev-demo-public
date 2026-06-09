package kr.elice.shop.payment.domain;

import kr.elice.shop.shared.Money;

/** 결제 게이트웨이 포트입니다. 외부 PG 연동을 추상화합니다. */
public interface PaymentGateway {

    GatewayResult charge(String orderId, String method, Money amount);

    /** 게이트웨이 승인 결과입니다. 승인 시 거래 식별자를 포함합니다. */
    record GatewayResult(boolean approved, String transactionId) {}
}
