package ma.enset.ecom.orderservice.query.repositories;

import ma.enset.ecom.orderservice.query.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findAllByOrderByOrderDateDesc();

    List<Order> findByCustomerIdOrderByOrderDateDesc(String customerId);
}
