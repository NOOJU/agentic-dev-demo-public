package kr.elice.shop.inventory.application;

import java.util.concurrent.atomic.AtomicLong;
import kr.elice.shop.catalog.application.CatalogService;
import kr.elice.shop.inventory.domain.Reservation;
import kr.elice.shop.inventory.domain.ReservationRepository;
import kr.elice.shop.inventory.domain.ReservationStatus;
import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;
import org.springframework.stereotype.Service;

/**
 * 재고 예약 서비스입니다. 가용 재고 = 물리 재고 − 점유 중(RESERVED) 예약 합계.
 *
 * <p>reserve·confirm·release·available 을 하나의 락으로 직렬화해, 동시 예약이
 * 몰려도 가용분을 초과 점유하지 않도록(oversell 방지) 보장합니다.</p>
 */
@Service
public class InventoryService {

    private final CatalogService catalog;
    private final ReservationRepository reservations;
    private final AtomicLong sequence = new AtomicLong();
    private final Object lock = new Object();

    public InventoryService(CatalogService catalog, ReservationRepository reservations) {
        this.catalog = catalog;
        this.reservations = reservations;
    }

    /** 가용분을 점유합니다. 가용 재고가 부족하면 거부합니다. */
    public Reservation reserve(String productId, int quantity) {
        if (quantity <= 0) {
            throw new DomainException(ErrorCode.INVALID_QUANTITY, "예약 수량은 1 이상이어야 합니다");
        }
        synchronized (lock) {
            if (available(productId) < quantity) {
                throw new DomainException(ErrorCode.INSUFFICIENT_STOCK, "가용 재고가 부족합니다");
            }
            Reservation reservation =
                    new Reservation("resv_" + sequence.incrementAndGet(), productId, quantity);
            return reservations.save(reservation);
        }
    }

    /** 예약을 확정해 물리 재고를 실제 차감합니다. */
    public Reservation confirm(String reservationId) {
        synchronized (lock) {
            Reservation reservation = get(reservationId);
            catalog.reduceStock(reservation.productId(), reservation.quantity());
            reservation.confirm();
            return reservations.save(reservation);
        }
    }

    /** 예약을 해제합니다. 이미 확정된 예약이면 물리 재고를 되돌립니다. */
    public Reservation release(String reservationId) {
        synchronized (lock) {
            Reservation reservation = get(reservationId);
            if (reservation.status() == ReservationStatus.CONFIRMED) {
                catalog.addStock(reservation.productId(), reservation.quantity());
            }
            reservation.release();
            return reservations.save(reservation);
        }
    }

    /** 가용 재고 = 물리 재고 − 점유 중 예약 합계. */
    public int available(String productId) {
        synchronized (lock) {
            int held = reservations.findByProductId(productId).stream()
                    .filter(Reservation::holdsAvailability)
                    .mapToInt(Reservation::quantity)
                    .sum();
            return catalog.get(productId).stockQuantity() - held;
        }
    }

    private Reservation get(String reservationId) {
        return reservations.findById(reservationId)
                .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "예약을 찾을 수 없습니다: " + reservationId));
    }
}
