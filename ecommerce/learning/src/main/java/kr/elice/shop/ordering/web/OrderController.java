package kr.elice.shop.ordering.web;

import kr.elice.shop.ordering.application.OrderService;
import kr.elice.shop.ordering.domain.OrderStatus;
import kr.elice.shop.shared.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 주문 REST 표면입니다. 목록·단건·이행을 노출합니다.
 *
 * <p>취소는 예약 해제·환불 보상을 동반하는 오케스트레이션이라 checkout 컨텍스트가
 * 소유합니다({@code kr.elice.shop.checkout.web.OrderCancelController}). 주문 컨트롤러가
 * checkout 을 역참조하면 컨텍스트 순환이 생기므로, 단방향 의존을 지키려 분리했습니다.</p>
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @GetMapping
    public Page<OrderResponse> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return orders.search(status, page, size).map(OrderResponse::from);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable String id) {
        return OrderResponse.from(orders.get(id));
    }

    @PostMapping("/{id}/fulfill")
    public OrderResponse fulfill(@PathVariable String id) {
        return OrderResponse.from(orders.fulfill(id));
    }
}
