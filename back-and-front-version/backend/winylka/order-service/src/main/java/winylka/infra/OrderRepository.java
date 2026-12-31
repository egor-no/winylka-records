package winylka.infra;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import winylka.model.CustomerOrder;
import winylka.model.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findAllByOrderByCreatedAtDesc();

    @Query("""
        select distinct o
        from CustomerOrder o
        left join fetch o.items
        where o.id = :id
        """)
    Optional<CustomerOrder> findDetailedById(@Param("id") Long id);

    @Query("""
        select distinct o
        from CustomerOrder o
        left join fetch o.items
        order by o.createdAt desc
        """)
    List<CustomerOrder> findAllForAdmin();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from CustomerOrder o where o.id = :id")
    Optional<CustomerOrder> findByIdForUpdate(@Param("id") Long id);

    List<CustomerOrder> findAllByStatus(OrderStatus status);
}