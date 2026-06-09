package kr.elice.shop.ordering.web;

import java.util.List;
import kr.elice.shop.ordering.domain.Order;

/** 주문 REST 응답 표현입니다. */
public record OrderResponse(String id, String status, long totalAmount, List<Line> lines) {

    public record Line(String productId, String name, long unitPrice, int qty) {}

    public static OrderResponse from(Order order) {
        List<Line> lines = order.lines().stream()
                .map(l -> new Line(l.productId(), l.name(), l.unitPrice().amount(), l.quantity()))
                .toList();
        return new OrderResponse(order.id(), order.status().name(), order.totalAmount().amount(), lines);
    }
}
