package winylka.catalog.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import winylka.catalog.infra.StockReservationRepository;
import winylka.catalog.model.StockReservationStatus;
import winylka.catalog.service.StockReservationService;

import java.time.Instant;
import java.util.List;

@Component
public class StockReservationExpiryJob {
    private static final Logger log = LoggerFactory.getLogger(StockReservationExpiryJob.class);

    private final StockReservationRepository reservationRepository;
    private final StockReservationService reservationService;

    public StockReservationExpiryJob(
            StockReservationRepository reservationRepository,
            StockReservationService reservationService
    ) {
        this.reservationRepository = reservationRepository;
        this.reservationService = reservationService;
    }

    @Scheduled(fixedDelay = 60000)
    public void releaseExpiredReservations() {

        List<String> keys =
                reservationRepository.findExpiredReservationKeys(
                        StockReservationStatus.RESERVED,
                        Instant.now()
                );

        for (String key : keys) {
            try {
                reservationService.expire(key);
            } catch (RuntimeException e) {
                log.error(
                        "Failed to expire reservation: {}",
                        key,
                        e
                );
            }
        }
    }
}