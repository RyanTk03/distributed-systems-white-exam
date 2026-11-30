package ma.enset.ecom.inventoryservice.query.repositories;

import ma.enset.ecom.inventoryservice.query.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, String> {
    List<Product> findByCategoryId(String categoryId);
}
