package winylka.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import winylka.client.CatalogClient;
import winylka.infra.OrderRepository;
import winylka.model.CustomerOrder;
import winylka.model.OrderStatus;
import winylka.service.OrderTransactionService;

import java.util.List;
import java.util.Objects;

@Component
public class OrderRecoveryJob {

    private static final Logger log =
            LoggerFactory.getLogger(OrderRecoveryJob.class);

    private final OrderRepository orderRepository;
    private final CatalogClient catalogClient;
    private final OrderTransactionService orderTransactionService;

    public OrderRecoveryJob(
            OrderRepository orderRepository,
            CatalogClient catalogClient,
            OrderTransactionService orderTransactionService
    ) {
        this.orderRepository = orderRepository;
        this.catalogClient = catalogClient;
        this.orderTransactionService = orderTransactionService;
    }

    @Scheduled(fixedDelay = 60000)
    public void recoverPendingOrders() {

        List<CustomerOrder> orders =
                orderRepository.findAllByStatus(OrderStatus.PENDING);

        for (CustomerOrder order : orders) {
            try {
                recover(order);
            } catch (RuntimeException e) {
                log.error(
                        "Failed to recover order: {}",
                        order.getId(),
                        e
                );
            }
        }
    }

    private void recover(CustomerOrder order) {

        String key = order.getReservationKey();

        if (key == null) {
            throw new IllegalStateException("Missing reservation key");
        }

        CatalogClient.ReservationState state =
                catalogClient.getReservationState(key);

        if (state == null || state.status() == null) {
            throw new IllegalStateException("Empty reservation state");
        }

        switch (state.status()) {

            case "RESERVED" -> {
                catalogClient.confirm(key, order.getId());
                orderTransactionService.markConfirmed(order.getId());
            }

            case "CONFIRMED" -> {
                if (!Objects.equals(state.orderId(), order.getId())) {
                    throw new IllegalStateException(
                            "Reservation belongs to another order"
                    );
                }

                orderTransactionService.markConfirmed(order.getId());
            }

            case "EXPIRED", "CANCELLED" ->
                    orderTransactionService.markCancelled(order.getId());

            default -> throw new IllegalStateException(
                    "Unknown reservation status: " + state.status()
            );
        }
    }
}