package ma.enset.ecom.orderservice.commonapi.commands;

import ma.enset.ecom.orderservice.commonapi.enums.OrderStatus;
import ma.enset.ecom.orderservice.commonapi.model.OrderLineData;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;
import java.util.List;

/** Commandes de l'agrégat Commande (Order). */
public final class OrderCommands {

    private OrderCommands() {
    }

    public record CreateOrderCommand(
            @TargetAggregateIdentifier String id,
            String customerId,
            String customerName,
            String deliveryAddress,
            LocalDate deliveryDate,
            List<OrderLineData> lines) {
    }

    public record ChangeOrderStatusCommand(@TargetAggregateIdentifier String id, OrderStatus status) {
    }
}
