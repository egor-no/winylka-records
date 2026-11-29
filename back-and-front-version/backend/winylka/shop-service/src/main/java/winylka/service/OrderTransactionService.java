package winylka.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import winylka.infra.OrderRepository;
import winylka.model.CustomerOrder;
import winylka.model.OrderStatus;

@Service
public class OrderTransactionService {

    private final OrderRepository orderRepository;

    public OrderTransactionService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CustomerOrder savePending(
            CustomerOrder order,
            String reservationKey
    ) {
        order.setStatus(OrderStatus.PENDING);
        order.setReservationKey(reservationKey);

        return orderRepository.save(order);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markConfirmed(long orderId) {
        CustomerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found: " + orderId
                ));

        if (order.getStatus() == OrderStatus.NEW
                || order.getStatus() == OrderStatus.SHIPPED) {
            return;
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Order is not pending"
            );
        }

        order.setStatus(OrderStatus.NEW);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markCancelled(long orderId) {

        CustomerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found: " + orderId
                ));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return;
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Order is not pending");
        }

        order.setStatus(OrderStatus.CANCELLED);
    }
}