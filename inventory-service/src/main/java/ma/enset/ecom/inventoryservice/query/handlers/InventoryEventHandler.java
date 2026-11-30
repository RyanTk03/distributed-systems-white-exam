package ma.enset.ecom.inventoryservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.ecom.inventoryservice.commonapi.events.CategoryEvents.CategoryCreatedEvent;
import ma.enset.ecom.inventoryservice.commonapi.events.CategoryEvents.CategoryUpdatedEvent;
import ma.enset.ecom.inventoryservice.commonapi.events.ProductEvents.*;
import ma.enset.ecom.inventoryservice.query.entities.Category;
import ma.enset.ecom.inventoryservice.query.entities.Product;
import ma.enset.ecom.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.ecom.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Projection : met à jour les tables category et product à partir des événements.
 * Un seul handler pour les deux agrégats : les événements sont traités dans l'ordre
 * (une catégorie est toujours créée avant les produits qui la référencent).
 */
@Component
@Transactional
@Slf4j
public class InventoryEventHandler {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryEventHandler(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    // ---------------- Catégories ----------------

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        log.info("Projection <- CategoryCreatedEvent {}", event.id());
        categoryRepository.save(new Category(event.id(), event.name(), event.description()));
    }

    @EventHandler
    public void on(CategoryUpdatedEvent event) {
        categoryRepository.findById(event.id()).ifPresent(c -> {
            c.setName(event.name());
            c.setDescription(event.description());
        });
    }

    // ---------------- Produits ----------------

    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("Projection <- ProductCreatedEvent {}", event.id());
        productRepository.save(Product.builder()
                .id(event.id())
                .name(event.name())
                .price(event.price())
                .quantity(event.quantity())
                .state(event.state())
                .category(categoryRepository.findById(event.categoryId()).orElse(null))
                .build());
    }

    @EventHandler
    public void on(ProductUpdatedEvent event) {
        productRepository.findById(event.id()).ifPresent(p -> {
            p.setName(event.name());
            p.setPrice(event.price());
            p.setCategory(categoryRepository.findById(event.categoryId()).orElse(null));
        });
    }

    @EventHandler
    public void on(ProductStockChangedEvent event) {
        productRepository.findById(event.id()).ifPresent(p -> p.setQuantity(event.newQuantity()));
    }

    @EventHandler
    public void on(ProductStateChangedEvent event) {
        productRepository.findById(event.id()).ifPresent(p -> p.setState(event.newState()));
    }

    @ResetHandler
    public void reset() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }
}
