package winylka.event;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;
import winylka.dto.OrderShippedRequest;
import org.springframework.beans.factory.annotation.Value;

@Component
public class OrderShippedEventListener {

    private final RestClient restClient;

    public OrderShippedEventListener(
            RestClient.Builder builder,
            @Value("${app.notification-service.url}") String notificationServiceUrl
    ) {
        this.restClient = builder
                .baseUrl(notificationServiceUrl)
                .build();
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(OrderShippedEvent event) {

        OrderShippedRequest request = new OrderShippedRequest(
                event.getOrderId(),
                event.getCustomerFullName(),
                event.getCustomerEmail(),
                event.getTrackingNumber()
        );

        restClient.post()
                .uri("/api/notifications/order-shipped")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}