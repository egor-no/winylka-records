package winylka;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import winylka.client.NotificationClient;
import winylka.dto.OrderShippedRequest;
import winylka.event.OrderShippedEvent;
import winylka.event.OrderShippedEventListener;

import java.time.Instant;

import static org.mockito.Mockito.*;

class OrderShippedEventListenerTest {

    private NotificationClient notificationClient;
    private OrderShippedEventListener listener;

    @BeforeEach
    void setUp() {
        notificationClient = mock(NotificationClient.class);
        listener = new OrderShippedEventListener(notificationClient);
    }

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

        verify(notificationClient).notifyOrderShipped(
                new OrderShippedRequest(
                        1001L,
                        "Egor Test",
                        "egor@example.com",
                        "TRACK-12345"
                )
        );

        verifyNoMoreInteractions(notificationClient);
    }
}