package ma.enset.ecom.orderservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.ecom.orderservice.commonapi.events.OrderEvents.OrderCreatedEvent;
import ma.enset.ecom.orderservice.commonapi.events.OrderEvents.OrderStatusChangedEvent;
import ma.enset.ecom.orderservice.query.entities.Order;
import ma.enset.ecom.orderservice.query.entities.OrderLine;
import ma.enset.ecom.orderservice.query.repositories.OrderRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Projection : construit les tables orders / order_line à partir des événements. */
@Component
@Transactional
@Slf4j
public class OrderEventHandler {

    private final OrderRepository orderRepository;

    public OrderEventHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        log.info("Projection <- OrderCreatedEvent {} ({} DH)", event.id(), event.total());
        Order order = Order.builder()
                .id(event.id())
                .customerId(event.customerId())
                .customerName(event.customerName())
                .orderDate(event.orderDate())
                .deliveryDate(event.deliveryDate())
                .deliveryAddress(event.deliveryAddress())
                .status(event.status())
                .total(event.total())
                .build();
        event.lines().forEach(l -> order.getLines().add(OrderLine.builder()
                .id(l.lineId())
                .productId(l.productId())
                .productName(l.productName())
                .quantity(l.quantity())
                .unitPrice(l.unitPrice())
                .discount(l.discount())
                .amount(l.amount())
                .order(order)
                .build()));
        orderRepository.save(order);
    }

    @EventHandler
    public void on(OrderStatusChangedEvent event) {
        log.info("Projection <- OrderStatusChangedEvent {} : {} -> {}", event.id(), event.oldStatus(), event.newStatus());
        orderRepository.findById(event.id()).ifPresent(o -> o.setStatus(event.newStatus()));
    }

    @ResetHandler
    public void reset() {
        orderRepository.deleteAll();
    }
}
