package winylka.catalog.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import winylka.catalog.infra.ProductRepository;
import winylka.catalog.infra.StockReservationRepository;
import winylka.catalog.model.Product;
import winylka.catalog.model.StockReservation;
import winylka.catalog.model.StockReservationStatus;

import java.time.Instant;
import java.time.Duration;
import java.util.*;

@Service
public class StockReservationService {

    private final ProductRepository productRepository;
    private final StockReservationRepository reservationRepository;

    public StockReservationService(ProductRepository productRepository, StockReservationRepository reservationRepository) {
        this.productRepository = productRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public String reserve(Map<Integer, Integer> requestedAmounts) {
        if (requestedAmounts == null || requestedAmounts.isEmpty()) {
            throw new IllegalArgumentException("Reservation is empty");
        }

        String reservationKey = UUID.randomUUID().toString();

        Instant now = Instant.now();
        Instant expiresAt = now.plus(Duration.ofMinutes(15));

        for (Map.Entry<Integer, Integer> entry : new TreeMap<>(requestedAmounts).entrySet()) {

            int productId = entry.getKey();
            int quantity = entry.getValue();

            if (quantity <= 0) {
                throw new IllegalArgumentException(
                        "Invalid amount for productId=" + productId
                );
            }

            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Unknown productId=" + productId
                    ));

            int available = product.getAvailableQuantity();

            if (available < quantity) {
                throw new IllegalArgumentException(
                        "Only " + available
                                + " copies of \"" + product.getArtist()
                                + " — " + product.getName()
                                + "\" are available"
                );
            }

            product.setReservedQuantity(product.getReservedQuantity() + quantity);

            StockReservation reservation = new StockReservation();

            reservation.setReservationKey(reservationKey);
            reservation.setProduct(product);
            reservation.setQuantity(quantity);
            reservation.setStatus(StockReservationStatus.RESERVED);
            reservation.setCreatedAt(now);
            reservation.setExpiresAt(expiresAt);

            reservationRepository.save(reservation);
        }

        return reservationKey;
    }

    @Transactional
    public void confirm(String reservationKey, long orderId) {
        List<StockReservation> reservations =
                reservationRepository.findAllByKeyForUpdate(reservationKey);

        if (reservations.isEmpty()) {
            throw new IllegalArgumentException("Reservation not found");
        }

        Instant now = Instant.now();

        for (StockReservation reservation : reservations) {
            if (reservation.getStatus() == StockReservationStatus.CONFIRMED
                    && Long.valueOf(orderId).equals(reservation.getOrderId())) {
                continue;
            }

            if (reservation.getStatus() != StockReservationStatus.RESERVED) {
                throw new IllegalStateException("Reservation is not active");
            }

            if (!reservation.getExpiresAt().isAfter(now)) {
                throw new IllegalStateException("Reservation has expired");
            }

            Product product = productRepository
                    .findByIdForUpdate(reservation.getProduct().getId())
                    .orElseThrow();

            int quantity = reservation.getQuantity();
            if (product.getReservedQuantity() < quantity || product.getStockQuantity() < quantity) {
                throw new IllegalStateException("Invalid stock balance");
            }

            product.setStockQuantity(product.getStockQuantity() - quantity);
            product.setReservedQuantity(product.getReservedQuantity() - quantity);

            reservation.setOrderId(orderId);
            reservation.setStatus(StockReservationStatus.CONFIRMED);
            reservation.setCompletedAt(now);
        }
    }

    @Transactional
    public void expire(String reservationKey) {
        List<StockReservation> reservations = reservationRepository.findAllByKeyForUpdate(reservationKey);
        Instant now = Instant.now();
        for (StockReservation reservation : reservations) {

            if (reservation.getStatus() != StockReservationStatus.RESERVED) {
                continue;
            }

            if (reservation.getExpiresAt().isAfter(now)) {
                continue;
            }

            Product product = productRepository
                    .findByIdForUpdate(reservation.getProduct().getId())
                    .orElseThrow();

            int quantity = reservation.getQuantity();
            if (product.getReservedQuantity() < quantity) {
                throw new IllegalStateException("Invalid reserved balance");
            }

            product.setReservedQuantity(product.getReservedQuantity() - quantity);
            reservation.setStatus(StockReservationStatus.EXPIRED);
            reservation.setCompletedAt(now);
        }
    }

    @Transactional
    public void cancel(String reservationKey) {
        List<StockReservation> reservations = reservationRepository.findAllByKeyForUpdate(reservationKey);
        if (reservations.isEmpty()) {
            throw new IllegalArgumentException("Reservation not found");
        }

        Instant now = Instant.now();
        for (StockReservation reservation : reservations) {
            if (reservation.getStatus() == StockReservationStatus.CANCELLED) {
                continue;
            }

            if (reservation.getStatus() != StockReservationStatus.RESERVED) {
                throw new IllegalStateException("Reservation is not active");
            }

            Product product = productRepository
                    .findByIdForUpdate(reservation.getProduct().getId())
                    .orElseThrow();

            int quantity = reservation.getQuantity();

            if (product.getReservedQuantity() < quantity) {
                throw new IllegalStateException("Invalid reserved balance");
            }

            product.setReservedQuantity(
                    product.getReservedQuantity() - quantity
            );

            reservation.setStatus(StockReservationStatus.CANCELLED);
            reservation.setCompletedAt(now);
        }
    }

    @Transactional(readOnly = true)
    public ReservationState getState(String reservationKey) {

        List<StockReservation> reservations =
                reservationRepository.findAllByReservationKey(reservationKey);

        if (reservations.isEmpty()) {
            throw new IllegalArgumentException("Reservation not found");
        }

        StockReservation first = reservations.get(0);

        for (StockReservation reservation : reservations) {
            if (reservation.getStatus() != first.getStatus()
                    || !Objects.equals(
                    reservation.getOrderId(),
                    first.getOrderId()
            )) {
                throw new IllegalStateException(
                        "Inconsistent reservation state"
                );
            }
        }

        return new ReservationState(
                first.getStatus(),
                first.getOrderId()
        );
    }

    public record ReservationState(
            StockReservationStatus status,
            Long orderId
    ) {}
}