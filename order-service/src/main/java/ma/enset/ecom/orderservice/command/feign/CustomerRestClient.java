package ma.enset.ecom.orderservice.command.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client REST vers customer-service. "customer-service" est le nom Eureka :
 * Spring Cloud LoadBalancer trouve l'adresse réelle dans l'annuaire.
 */
@FeignClient(name = "customer-service")
public interface CustomerRestClient {

    @GetMapping("/queries/customers/{id}")
    Customer getCustomerById(@PathVariable("id") String id);

    record Customer(String id, String name, String address, String email, String phone) {
    }
}
