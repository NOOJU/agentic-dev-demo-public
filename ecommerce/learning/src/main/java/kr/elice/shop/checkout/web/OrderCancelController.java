package kr.elice.shop.checkout.web;

import kr.elice.shop.checkout.application.CheckoutService;
import kr.elice.shop.ordering.web.OrderResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 주문 취소 REST 표면입니다. URL 은 {@code /api/orders/{id}/cancel} 이지만,
 * 취소는 예약 해제 + 결제 환불 보상을 묶는 오케스트레이션이므로 checkout 컨텍스트가
 * 소유합니다. 이렇게 두어 ordering → checkout 역참조(컨텍스트 순환)를 피합니다.
 */
@RestController
public class OrderCancelController {

    private final CheckoutService checkout;

    public OrderCancelController(CheckoutService checkout) {
        this.checkout = checkout;
    }

    @PostMapping("/api/orders/{id}/cancel")
    public OrderResponse cancel(@PathVariable String id) {
        return OrderResponse.from(checkout.cancel(id));
    }
}
