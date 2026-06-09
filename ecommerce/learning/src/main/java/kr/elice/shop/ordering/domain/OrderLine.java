package kr.elice.shop.ordering.domain;

import kr.elice.shop.shared.Money;

/**
 * 주문 줄입니다. 주문 시점의 단가를 스냅샷으로 고정해, 이후 상품 가격이 바뀌어도
 * 주문 금액은 변하지 않습니다.
 */
public record OrderLine(String productId, String name, Money unitPrice, int quantity) {

    public Money subtotal() {
        return unitPrice.times(quantity);
    }
}
