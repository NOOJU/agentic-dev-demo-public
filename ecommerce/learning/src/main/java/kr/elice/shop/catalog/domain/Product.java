package kr.elice.shop.catalog.domain;

import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;
import kr.elice.shop.shared.Money;

/**
 * 상품 애그리거트입니다. 가격·재고·상태에 대한 모든 불변식을 이 안에 모읍니다.
 * 가격은 0원보다 커야 하고, 재고 차감은 보유분을 넘을 수 없으며,
 * ARCHIVED 상태에서는 어떤 재고 변경도 허용하지 않습니다.
 */
public class Product {

    private final String id;
    private final String name;
    private final Money price;
    private int stockQuantity;
    private ProductStatus status;

    private Product(String id, String name, Money price, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.status = ProductStatus.ACTIVE;
    }

    /** 상품을 ACTIVE 로 생성합니다. 가격이 0원 이하이면 즉시 거부합니다. */
    public static Product create(String id, String name, Money price, int initialStock) {
        if (price == null || price.isNotPositive()) {
            throw new DomainException(ErrorCode.INVALID_PRICE, "가격은 0원보다 커야 합니다");
        }
        if (initialStock < 0) {
            throw new DomainException(ErrorCode.INVALID_QUANTITY, "초기 재고는 음수일 수 없습니다");
        }
        return new Product(id, name, price, initialStock);
    }

    public void addStock(int quantity) {
        ensureActive();
        if (quantity < 0) {
            throw new DomainException(ErrorCode.INVALID_QUANTITY, "추가 수량은 음수일 수 없습니다");
        }
        this.stockQuantity += quantity;
    }

    public void reduceStock(int quantity) {
        ensureActive();
        if (quantity < 0) {
            throw new DomainException(ErrorCode.INVALID_QUANTITY, "차감 수량은 음수일 수 없습니다");
        }
        if (quantity > stockQuantity) {
            throw new DomainException(ErrorCode.INSUFFICIENT_STOCK, "보유 재고를 초과해 차감할 수 없습니다");
        }
        this.stockQuantity -= quantity;
    }

    public void archive() {
        this.status = ProductStatus.ARCHIVED;
    }

    private void ensureActive() {
        if (status == ProductStatus.ARCHIVED) {
            throw new DomainException(ErrorCode.PRODUCT_ARCHIVED, "아카이브된 상품은 재고를 변경할 수 없습니다");
        }
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Money price() {
        return price;
    }

    public int stockQuantity() {
        return stockQuantity;
    }

    public ProductStatus status() {
        return status;
    }
}
