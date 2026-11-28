package winylka.catalog.infra;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import winylka.catalog.model.StockReservation;

import java.util.List;

@Repository
public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {

    List<StockReservation> findAllByReservationKey(String reservationKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select r from StockReservation r
        where r.reservationKey = :key
        order by r.product.id
        """)
    List<StockReservation> findAllByKeyForUpdate(
            @Param("key") String key
    );
}