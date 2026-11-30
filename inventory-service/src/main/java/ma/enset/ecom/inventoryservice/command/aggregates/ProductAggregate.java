package ma.enset.ecom.inventoryservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.ecom.inventoryservice.commonapi.commands.ProductCommands.*;
import ma.enset.ecom.inventoryservice.commonapi.enums.ProductState;
import ma.enset.ecom.inventoryservice.commonapi.events.ProductEvents.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Agrégat Produit. Il porte les règles métier du stock :
 *  - on ne peut pas sortir plus que la quantité disponible ;
 *  - stock à 0 -> le produit passe automatiquement en RUPTURE ;
 *  - réapprovisionnement d'un produit en RUPTURE -> il redevient DISPONIBLE ;
 *  - un produit ABANDON ne peut plus être réapprovisionné.
 */
@Aggregate
@NoArgsConstructor
public class ProductAggregate {

    @AggregateIdentifier
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        if (command.price() <= 0) throw new IllegalArgumentException("Le prix doit être positif");
        if (command.quantity() < 0) throw new IllegalArgumentException("La quantité ne peut pas être négative");
        ProductState state = command.state() != null ? command.state()
                : (command.quantity() > 0 ? ProductState.DISPONIBLE : ProductState.RUPTURE);
        apply(new ProductCreatedEvent(command.id(), command.name(), command.price(), command.quantity(),
                state, command.categoryId()));
    }

    @CommandHandler
    public void handle(UpdateProductCommand command) {
        if (command.price() <= 0) throw new IllegalArgumentException("Le prix doit être positif");
        apply(new ProductUpdatedEvent(command.id(), command.name(), command.price(), command.categoryId()));
    }

    @CommandHandler
    public void handle(AddProductStockCommand command) {
        if (command.quantity() <= 0) throw new IllegalArgumentException("La quantité doit être positive");
        if (state == ProductState.ABANDON)
            throw new IllegalStateException("Produit abandonné : réapprovisionnement impossible");
        apply(new ProductStockChangedEvent(productId, command.quantity(), quantity + command.quantity()));
        if (state == ProductState.RUPTURE) {
            apply(new ProductStateChangedEvent(productId, state, ProductState.DISPONIBLE));
        }
    }

    @CommandHandler
    public void handle(RemoveProductStockCommand command) {
        if (command.quantity() <= 0) throw new IllegalArgumentException("La quantité doit être positive");
        if (command.quantity() > quantity)
            throw new IllegalStateException("Stock insuffisant : " + quantity + " disponible(s)");
        int newQuantity = quantity - command.quantity();
        apply(new ProductStockChangedEvent(productId, -command.quantity(), newQuantity));
        if (newQuantity == 0 && state == ProductState.DISPONIBLE) {
            apply(new ProductStateChangedEvent(productId, state, ProductState.RUPTURE));
        }
    }

    @CommandHandler
    public void handle(ChangeProductStateCommand command) {
        if (command.state() == state) throw new IllegalStateException("Le produit est déjà dans l'état " + state);
        if (command.state() == ProductState.DISPONIBLE && quantity == 0)
            throw new IllegalStateException("Stock vide : le produit ne peut pas être DISPONIBLE");
        apply(new ProductStateChangedEvent(productId, state, command.state()));
    }

    // ---------------- Event Sourcing : reconstruction de l'état ----------------

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.productId = event.id();
        this.name = event.name();
        this.price = event.price();
        this.quantity = event.quantity();
        this.state = event.state();
        this.categoryId = event.categoryId();
    }

    @EventSourcingHandler
    public void on(ProductUpdatedEvent event) {
        this.name = event.name();
        this.price = event.price();
        this.categoryId = event.categoryId();
    }

    @EventSourcingHandler
    public void on(ProductStockChangedEvent event) {
        this.quantity = event.newQuantity();
    }

    @EventSourcingHandler
    public void on(ProductStateChangedEvent event) {
        this.state = event.newState();
    }
}
