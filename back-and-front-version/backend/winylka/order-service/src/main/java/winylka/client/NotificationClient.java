package winylka.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import winylka.dto.OrderShippedRequest;

@Component
public class NotificationClient {

    private final RestClient restClient;

    public NotificationClient(
            RestClient.Builder builder,
            @Value("${app.notification-service.url}") String url
    ) {
        this.restClient = builder.baseUrl(url).build();
    }

    public void notifyOrderShipped(OrderShippedRequest request) {
        restClient.post()
                .uri("/api/notifications/order-shipped")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}