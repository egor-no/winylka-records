package winylka;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import winylka.dto.OrderShippedRequest;
import winylka.event.OrderShippedEvent;
import winylka.event.OrderShippedEventListener;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OrderShippedEventListenerTest {

    private RestClient.Builder builder;
    private RestClient restClient;
    private RestClient.RequestBodyUriSpec requestSpec;
    private RestClient.ResponseSpec responseSpec;
    private OrderShippedEventListener listener;

    @BeforeEach
    void setUp() {
        builder = mock(RestClient.Builder.class);
        restClient = mock(RestClient.class);
        requestSpec = mock(RestClient.RequestBodyUriSpec.class);
        responseSpec = mock(RestClient.ResponseSpec.class);

        when(builder.baseUrl(anyString())).thenReturn(builder);
        when(builder.build()).thenReturn(restClient);
        when(restClient.post()).thenReturn(requestSpec);
        when(requestSpec.uri(anyString())).thenReturn(requestSpec);
        when(requestSpec.body(any(OrderShippedRequest.class)))
                .thenReturn(requestSpec);
        when(requestSpec.retrieve()).thenReturn(responseSpec);

        listener = new OrderShippedEventListener(
                builder,
                "http://localhost:8081"
        );    }

    @Test
    void shouldSendOrderShippedNotification() {
        OrderShippedEvent event = new OrderShippedEvent(
                1001L,
                "Egor Test",
                "egor@example.com",
                "TRACK-12345",
                Instant.parse("2026-07-20T12:00:00Z")
        );

        listener.handle(event);

        verify(requestSpec).uri("/api/notifications/order-shipped");

        verify(requestSpec).body(argThat((OrderShippedRequest request) ->
                request.orderId() == 1001L
                        && "Egor Test".equals(request.customerFullName())
                        && "egor@example.com".equals(request.customerEmail())
                        && "TRACK-12345".equals(request.trackingNumber())
        ));

        verify(responseSpec).toBodilessEntity();
    }
}