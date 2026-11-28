package winylka.event;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import winylka.client.NotificationClient;
import winylka.dto.OrderShippedRequest;

@Component
public class OrderShippedEventListener {

    private final NotificationClient notificationClient;

    public OrderShippedEventListener(
            NotificationClient notificationClient
    ) {
        this.notificationClient = notificationClient;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handle(OrderShippedEvent event) {
        notificationClient.notifyOrderShipped(
                new OrderShippedRequest(
                        event.getOrderId(),
                        event.getCustomerFullName(),
                        event.getCustomerEmail(),
                        event.getTrackingNumber()
                )
        );
    }
}