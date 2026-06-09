package kr.elice.shop.shared;

import java.util.Objects;

/**
 * 금액 값 객체입니다. 원 단위 정수로 보관하며 음수를 허용하지 않습니다.
 * 불변(immutable)이며 plus·times 연산은 항상 새 인스턴스를 돌려줍니다.
 */
public final class Money {

    public static final Money ZERO = new Money(0);

    private final long amount;

    private Money(long amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("금액은 음수일 수 없습니다: " + amount);
        }
        this.amount = amount;
    }

    public static Money won(long amount) {
        return new Money(amount);
    }

    public long amount() {
        return amount;
    }

    public Money plus(Money other) {
        return new Money(this.amount + other.amount);
    }

    public Money times(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("수량은 음수일 수 없습니다: " + quantity);
        }
        return new Money(this.amount * quantity);
    }

    public boolean isPositive() {
        return amount > 0;
    }

    public boolean isNotPositive() {
        return amount <= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Money money)) {
            return false;
        }
        return amount == money.amount;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount);
    }

    @Override
    public String toString() {
        return amount + "원";
    }
}
