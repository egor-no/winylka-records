package winylka.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import winylka.catalog.infra.ProductRepository;
import winylka.catalog.infra.StockReservationRepository;
import winylka.catalog.model.Product;
import winylka.catalog.model.StockReservation;
import winylka.catalog.model.StockReservationStatus;
import winylka.catalog.service.StockReservationService;

import java.time.Instant;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StockReservationServiceTest {

    private ProductRepository productRepository;
    private StockReservationRepository reservationRepository;
    private StockReservationService service;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        reservationRepository = mock(StockReservationRepository.class);

        service = new StockReservationService(
                productRepository,
                reservationRepository
        );
    }

    @Test
    void shouldReserveStock() {
        Product product = createProduct(5, 0);

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        String key = service.reserve(Map.of(1, 2));

        assertNotNull(key);
        assertEquals(5, product.getStockQuantity());
        assertEquals(2, product.getReservedQuantity());
        assertEquals(3, product.getAvailableQuantity());

        ArgumentCaptor<StockReservation> captor =
                ArgumentCaptor.forClass(StockReservation.class);

        verify(reservationRepository).save(captor.capture());

        StockReservation reservation = captor.getValue();

        assertEquals(key, reservation.getReservationKey());
        assertEquals(product, reservation.getProduct());
        assertEquals(2, reservation.getQuantity());
        assertEquals(
                StockReservationStatus.RESERVED,
                reservation.getStatus()
        );

        assertEquals(
                Duration.ofMinutes(15),
                Duration.between(
                        reservation.getCreatedAt(),
                        reservation.getExpiresAt()
                )
        );
    }

    @Test
    void shouldRejectReservationWhenAvailableStockIsNotEnough() {
        Product product = createProduct(5, 3);

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.reserve(Map.of(1, 3))
        );

        assertEquals(5, product.getStockQuantity());
        assertEquals(3, product.getReservedQuantity());

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldConfirmReservation() {
        Product product = createProduct(5, 2);
        StockReservation reservation = createReservation(product, 2);

        mockReservation(reservation, product);

        service.confirm("reservation-1", 1001L);

        assertEquals(3, product.getStockQuantity());
        assertEquals(0, product.getReservedQuantity());
        assertEquals(3, product.getAvailableQuantity());

        assertEquals(
                StockReservationStatus.CONFIRMED,
                reservation.getStatus()
        );

        assertEquals(1001L, reservation.getOrderId());
        assertNotNull(reservation.getCompletedAt());
    }

    @Test
    void shouldCancelReservation() {
        Product product = createProduct(5, 2);
        StockReservation reservation = createReservation(product, 2);

        mockReservation(reservation, product);

        service.cancel("reservation-1");

        assertEquals(5, product.getStockQuantity());
        assertEquals(0, product.getReservedQuantity());
        assertEquals(5, product.getAvailableQuantity());

        assertEquals(
                StockReservationStatus.CANCELLED,
                reservation.getStatus()
        );

        assertNull(reservation.getOrderId());
        assertNotNull(reservation.getCompletedAt());
    }

    @Test
    void shouldNotDeductStockTwiceWhenConfirmingReservation() {
        Product product = createProduct(5, 2);
        StockReservation reservation = createReservation(product, 2);

        mockReservation(reservation, product);

        service.confirm("reservation-1", 1001L);
        service.confirm("reservation-1", 1001L);

        assertEquals(3, product.getStockQuantity());
        assertEquals(0, product.getReservedQuantity());

        verify(productRepository, times(1))
                .findByIdForUpdate(1);
    }

    @Test
    void shouldNotReleaseStockTwiceWhenCancellingReservation() {
        Product product = createProduct(5, 2);
        StockReservation reservation = createReservation(product, 2);

        mockReservation(reservation, product);

        service.cancel("reservation-1");
        service.cancel("reservation-1");

        assertEquals(5, product.getStockQuantity());
        assertEquals(0, product.getReservedQuantity());

        verify(productRepository, times(1))
                .findByIdForUpdate(1);
    }

    @Test
    void shouldRejectExpiredReservationConfirmation() {
        Product product = createProduct(5, 2);
        StockReservation reservation = createReservation(product, 2);

        reservation.setExpiresAt(
                Instant.now().minusSeconds(60)
        );

        when(reservationRepository.findAllByKeyForUpdate("reservation-1"))
                .thenReturn(List.of(reservation));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.confirm("reservation-1", 1001L)
        );

        assertEquals("Reservation has expired", exception.getMessage());

        assertEquals(5, product.getStockQuantity());
        assertEquals(2, product.getReservedQuantity());

        assertEquals(
                StockReservationStatus.RESERVED,
                reservation.getStatus()
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldRejectConfirmationForDifferentOrder() {
        Product product = createProduct(5, 2);
        StockReservation reservation = createReservation(product, 2);

        mockReservation(reservation, product);

        service.confirm("reservation-1", 1001L);

        assertThrows(
                IllegalStateException.class,
                () -> service.confirm("reservation-1", 1002L)
        );

        assertEquals(3, product.getStockQuantity());
        assertEquals(0, product.getReservedQuantity());
        assertEquals(1001L, reservation.getOrderId());
    }

    private Product createProduct(int stock, int reserved) {
        Product product = new Product();

        product.setId(1);
        product.setArtist("Madonna");
        product.setName("Music");
        product.setStockQuantity(stock);
        product.setReservedQuantity(reserved);

        return product;
    }

    private StockReservation createReservation(
            Product product,
            int quantity
    ) {
        StockReservation reservation = new StockReservation();

        reservation.setReservationKey("reservation-1");
        reservation.setProduct(product);
        reservation.setQuantity(quantity);
        reservation.setStatus(StockReservationStatus.RESERVED);
        reservation.setCreatedAt(Instant.now());
        reservation.setExpiresAt(
                Instant.now().plusSeconds(900)
        );

        return reservation;
    }

    private void mockReservation(
            StockReservation reservation,
            Product product
    ) {
        when(reservationRepository.findAllByKeyForUpdate("reservation-1"))
                .thenReturn(List.of(reservation));

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));
    }
}