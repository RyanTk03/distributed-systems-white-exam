package ma.enset.ecom.orderservice.commonapi.events;

import ma.enset.ecom.orderservice.commonapi.enums.OrderStatus;
import ma.enset.ecom.orderservice.commonapi.model.OrderLineData;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Événements de l'agrégat Commande. */
public final class OrderEvents {

    private OrderEvents() {
    }

    public record OrderCreatedEvent(
            String id,
            String customerId,
            String customerName,
            Instant orderDate,
            LocalDate deliveryDate,
            String deliveryAddress,
            OrderStatus status,
            List<OrderLineData> lines,
            double total) {
    }

    public record OrderStatusChangedEvent(String id, OrderStatus oldStatus, OrderStatus newStatus, Instant date) {
    }
}
