package ma.enset.ecom.customerservice.query.controllers;

import ma.enset.ecom.customerservice.commonapi.queries.GetAllCustomersQuery;
import ma.enset.ecom.customerservice.commonapi.queries.GetCustomerByIdQuery;
import ma.enset.ecom.customerservice.query.entities.Customer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

/**
 * API de la partie QUERY : envoie des requêtes sur le Query Bus (QueryGateway).
 * Les listes sont demandées sous forme de TABLEAU (instanceOf(X[].class)) : avec la sérialisation
 * Jackson, une List perd le type de ses éléments en traversant Axon Server.
 */
@RestController
@RequestMapping("/queries/customers")
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<Customer[]> all() {
        return queryGateway.query(new GetAllCustomersQuery(), ResponseTypes.instanceOf(Customer[].class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Customer> byId(@PathVariable String id) {
        return queryGateway.query(new GetCustomerByIdQuery(id), ResponseTypes.instanceOf(Customer.class));
    }
}
