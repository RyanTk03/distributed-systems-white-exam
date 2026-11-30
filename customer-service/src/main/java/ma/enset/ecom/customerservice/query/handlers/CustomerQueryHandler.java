package ma.enset.ecom.customerservice.query.handlers;

import ma.enset.ecom.customerservice.commonapi.queries.GetAllCustomersQuery;
import ma.enset.ecom.customerservice.commonapi.queries.GetCustomerByIdQuery;
import ma.enset.ecom.customerservice.query.entities.Customer;
import ma.enset.ecom.customerservice.query.repositories.CustomerRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

/** Répond aux requêtes envoyées sur le Query Bus en lisant la base de lecture. */
@Component
public class CustomerQueryHandler {

    private final CustomerRepository customerRepository;

    public CustomerQueryHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @QueryHandler
    public Customer[] on(GetAllCustomersQuery query) {
        // Un tableau (et non une List) : avec Jackson, Axon ne garde pas le type des éléments d'une List
        // et le QueryGateway ne saurait plus la reconvertir (voir le guide, page Dépannage)
        return customerRepository.findAll().toArray(Customer[]::new);
    }

    @QueryHandler
    public Customer on(GetCustomerByIdQuery query) {
        return customerRepository.findById(query.id())
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable : " + query.id()));
    }
}
