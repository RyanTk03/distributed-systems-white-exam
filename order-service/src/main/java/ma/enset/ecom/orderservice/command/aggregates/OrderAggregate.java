package ma.enset.ecom.orderservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.ecom.orderservice.commonapi.commands.OrderCommands.ChangeOrderStatusCommand;
import ma.enset.ecom.orderservice.commonapi.commands.OrderCommands.CreateOrderCommand;
import ma.enset.ecom.orderservice.commonapi.enums.OrderStatus;
import ma.enset.ecom.orderservice.commonapi.events.OrderEvents.OrderCreatedEvent;
import ma.enset.ecom.orderservice.commonapi.events.OrderEvents.OrderStatusChangedEvent;
import ma.enset.ecom.orderservice.commonapi.model.OrderLineData;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Agrégat Commande : valide la commande et fait respecter le cycle de vie des statuts.
 */
@Aggregate
@NoArgsConstructor
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;
    private String customerId;
    private OrderStatus status;
    private List<OrderLineData> lines;

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.lines() == null || command.lines().isEmpty())
            throw new IllegalArgumentException("La commande doit contenir au moins une ligne");
        if (command.deliveryDate() != null && command.deliveryDate().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("La date de livraison ne peut pas être dans le passé");
        for (OrderLineData line : command.lines()) {
            if (line.quantity() <= 0) throw new IllegalArgumentException("Quantité invalide pour " + line.productName());
            if (line.discount() < 0 || line.discount() > 100) throw new IllegalArgumentException("Remise invalide");
        }
        double total = Math.round(command.lines().stream().mapToDouble(OrderLineData::amount).sum() * 100.0) / 100.0;
        apply(new OrderCreatedEvent(command.id(), command.customerId(), command.customerName(), Instant.now(),
                command.deliveryDate(), command.deliveryAddress(), OrderStatus.CREEE, command.lines(), total));
    }

    @CommandHandler
    public void handle(ChangeOrderStatusCommand command) {
        if (!status.canMoveTo(command.status())) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + command.status()
                    + (status.nextStatuses().isEmpty() ? " (statut final)" : " (autorisé : " + status.nextStatuses() + ")"));
        }
        apply(new OrderStatusChangedEvent(orderId, status, command.status(), Instant.now()));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.id();
        this.customerId = event.customerId();
        this.status = event.status();
        this.lines = event.lines();
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        this.status = event.newStatus();
    }
}
