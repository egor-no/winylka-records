package winylka.catalog.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import winylka.catalog.dto.ProductRestockedRequest;

@Component
public class NotificationClient {

    private final RestClient restClient;

    public NotificationClient(
            RestClient.Builder builder,
            @Value("${app.notification-service.url}") String url
    ) {
        this.restClient = builder.baseUrl(url).build();
    }

    public void notifyProductRestocked(ProductRestockedRequest request) {
        restClient.post()
                .uri("/api/notifications/product-restocked")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}