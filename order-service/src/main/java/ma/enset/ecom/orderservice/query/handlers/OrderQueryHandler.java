package ma.enset.ecom.orderservice.query.handlers;

import ma.enset.ecom.orderservice.commonapi.dtos.OrderDtos.OrderLineView;
import ma.enset.ecom.orderservice.commonapi.dtos.OrderDtos.OrderView;
import ma.enset.ecom.orderservice.commonapi.queries.OrderQueries.GetAllOrdersQuery;
import ma.enset.ecom.orderservice.commonapi.queries.OrderQueries.GetOrderByIdQuery;
import ma.enset.ecom.orderservice.commonapi.queries.OrderQueries.GetOrdersByCustomerQuery;
import ma.enset.ecom.orderservice.query.entities.Order;
import ma.enset.ecom.orderservice.query.repositories.OrderRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Répond aux requêtes avec des DTO (records) plutôt que des entités JPA. */
@Component
@Transactional(readOnly = true)
public class OrderQueryHandler {

    private final OrderRepository orderRepository;

    public OrderQueryHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @QueryHandler
    public OrderView[] on(GetAllOrdersQuery query) {
        // Tableaux plutôt que List : Jackson y garde le type des éléments (voir le guide, page Dépannage)
        return orderRepository.findAllByOrderByOrderDateDesc().stream().map(OrderQueryHandler::toView).toArray(OrderView[]::new);
    }

    @QueryHandler
    public OrderView on(GetOrderByIdQuery query) {
        return orderRepository.findById(query.id()).map(OrderQueryHandler::toView)
                .orElseThrow(() -> new IllegalArgumentException("Commande introuvable : " + query.id()));
    }

    @QueryHandler
    public OrderView[] on(GetOrdersByCustomerQuery query) {
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(query.customerId()).stream()
                .map(OrderQueryHandler::toView).toArray(OrderView[]::new);
    }

    private static OrderView toView(Order o) {
        List<OrderLineView> lines = o.getLines().stream()
                .map(l -> new OrderLineView(l.getId(), l.getProductId(), l.getProductName(), l.getQuantity(),
                        l.getUnitPrice(), l.getDiscount(), l.getAmount()))
                .toList();
        return new OrderView(o.getId(), o.getCustomerId(), o.getCustomerName(), o.getOrderDate(),
                o.getDeliveryDate(), o.getDeliveryAddress(), o.getStatus(), o.getTotal(), lines);
    }
}
