package kr.elice.shop.cart.web;

import java.util.List;

/** 장바구니 조회 뷰입니다. 각 항목의 가격 스냅샷과 총액을 함께 제공합니다. */
public record CartView(String cartId, List<Item> items, long total) {

    public record Item(String productId, String name, long unitPrice, int qty, long subtotal) {}
}
