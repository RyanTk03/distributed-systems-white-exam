package ma.enset.ecom.orderservice.command.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Client REST vers inventory-service (prix, stock et état des produits). */
@FeignClient(name = "inventory-service")
public interface ProductRestClient {

    @GetMapping("/queries/products/{id}")
    Product getProductById(@PathVariable("id") String id);

    record Product(String id, String name, double price, int quantity, String state) {
    }
}
