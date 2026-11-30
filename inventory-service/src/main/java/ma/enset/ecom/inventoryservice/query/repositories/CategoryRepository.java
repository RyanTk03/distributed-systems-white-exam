package ma.enset.ecom.inventoryservice.query.repositories;

import ma.enset.ecom.inventoryservice.query.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, String> {
}
