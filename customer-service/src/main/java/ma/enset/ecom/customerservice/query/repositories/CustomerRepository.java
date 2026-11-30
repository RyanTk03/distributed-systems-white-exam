package ma.enset.ecom.customerservice.query.repositories;

import ma.enset.ecom.customerservice.query.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}
