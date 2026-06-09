package kr.elice.shop.catalog.domain;

/** 상품 수명주기 상태입니다. ARCHIVED 가 되면 모든 재고 변경이 거부됩니다. */
public enum ProductStatus {
    ACTIVE,
    ARCHIVED
}
