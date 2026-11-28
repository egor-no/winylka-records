package winylka.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StockNotificationService {

    private static final Logger log = LoggerFactory.getLogger(StockNotificationService.class);

    public void notifyProductRestocked(
            int productId,
            String email,
            String type
    ) {
        log.info(
                "RESTOCK NOTIFICATION: productId={}, email={}, type={}",
                productId,
                email,
                type
        );
    }
}