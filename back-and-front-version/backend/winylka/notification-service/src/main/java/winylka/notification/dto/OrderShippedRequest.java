package winylka.notification.dto;

public record OrderShippedRequest(
        long orderId,
        String customerFullName,
        String customerEmail,
        String trackingNumber
) {
}