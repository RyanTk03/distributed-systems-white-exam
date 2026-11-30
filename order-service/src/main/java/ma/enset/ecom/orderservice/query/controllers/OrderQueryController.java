package ma.enset.ecom.orderservice.query.controllers;

import ma.enset.ecom.orderservice.commonapi.dtos.OrderDtos.OrderView;
import ma.enset.ecom.orderservice.commonapi.queries.OrderQueries.GetAllOrdersQuery;
import ma.enset.ecom.orderservice.commonapi.queries.OrderQueries.GetOrderByIdQuery;
import ma.enset.ecom.orderservice.commonapi.queries.OrderQueries.GetOrdersByCustomerQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

/**
 * API de la partie QUERY. Les listes sont demandées sous forme de TABLEAU (instanceOf(X[].class)) :
 * avec la sérialisation Jackson, une List perd le type de ses éléments en traversant Axon Server.
 */
@RestController
@RequestMapping("/queries/orders")
public class OrderQueryController {

    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    /** Toutes les commandes, ou celles d'un client : /queries/orders?customerId=C-001 */
    @GetMapping
    public CompletableFuture<OrderView[]> all(@RequestParam(required = false) String customerId) {
        Object query = customerId == null ? new GetAllOrdersQuery() : new GetOrdersByCustomerQuery(customerId);
        return queryGateway.query(query, ResponseTypes.instanceOf(OrderView[].class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<OrderView> byId(@PathVariable String id) {
        return queryGateway.query(new GetOrderByIdQuery(id), ResponseTypes.instanceOf(OrderView.class));
    }
}
