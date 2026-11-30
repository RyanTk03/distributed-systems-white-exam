package ma.enset.ecom.inventoryservice.query.controllers;

import ma.enset.ecom.inventoryservice.commonapi.queries.InventoryQueries.*;
import ma.enset.ecom.inventoryservice.query.entities.Category;
import ma.enset.ecom.inventoryservice.query.entities.Product;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

/**
 * API de la partie QUERY. Les listes sont demandées sous forme de TABLEAU (instanceOf(X[].class)) :
 * avec la sérialisation Jackson, une List perd le type de ses éléments en traversant Axon Server.
 */
@RestController
@RequestMapping("/queries")
public class InventoryQueryController {

    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/categories")
    public CompletableFuture<Category[]> categories() {
        return queryGateway.query(new GetAllCategoriesQuery(), ResponseTypes.instanceOf(Category[].class));
    }

    @GetMapping("/categories/{id}")
    public CompletableFuture<Category> category(@PathVariable String id) {
        return queryGateway.query(new GetCategoryByIdQuery(id), ResponseTypes.instanceOf(Category.class));
    }

    @GetMapping("/categories/{id}/products")
    public CompletableFuture<Product[]> productsOfCategory(@PathVariable String id) {
        return queryGateway.query(new GetProductsByCategoryQuery(id), ResponseTypes.instanceOf(Product[].class));
    }

    @GetMapping("/products")
    public CompletableFuture<Product[]> products() {
        return queryGateway.query(new GetAllProductsQuery(), ResponseTypes.instanceOf(Product[].class));
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<Product> product(@PathVariable String id) {
        return queryGateway.query(new GetProductByIdQuery(id), ResponseTypes.instanceOf(Product.class));
    }
}
