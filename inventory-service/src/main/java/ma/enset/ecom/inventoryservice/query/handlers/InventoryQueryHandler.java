package ma.enset.ecom.inventoryservice.query.handlers;

import ma.enset.ecom.inventoryservice.commonapi.queries.InventoryQueries.*;
import ma.enset.ecom.inventoryservice.query.entities.Category;
import ma.enset.ecom.inventoryservice.query.entities.Product;
import ma.enset.ecom.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.ecom.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryQueryHandler {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryQueryHandler(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @QueryHandler
    public Category[] on(GetAllCategoriesQuery query) {
        // Tableaux plutôt que List : Jackson y garde le type des éléments (voir le guide, page Dépannage)
        return categoryRepository.findAll().toArray(Category[]::new);
    }

    @QueryHandler
    public Category on(GetCategoryByIdQuery query) {
        return categoryRepository.findById(query.id())
                .orElseThrow(() -> new IllegalArgumentException("Catégorie introuvable : " + query.id()));
    }

    @QueryHandler
    public Product[] on(GetAllProductsQuery query) {
        return productRepository.findAll().toArray(Product[]::new);
    }

    @QueryHandler
    public Product on(GetProductByIdQuery query) {
        return productRepository.findById(query.id())
                .orElseThrow(() -> new IllegalArgumentException("Produit introuvable : " + query.id()));
    }

    @QueryHandler
    public Product[] on(GetProductsByCategoryQuery query) {
        return productRepository.findByCategoryId(query.categoryId()).toArray(Product[]::new);
    }
}
