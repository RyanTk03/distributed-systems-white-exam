package ma.enset.ecom.inventoryservice.commonapi.commands;

import ma.enset.ecom.inventoryservice.commonapi.enums.ProductState;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commandes de l'agrégat Produit. */
public final class ProductCommands {

    private ProductCommands() {
    }

    public record CreateProductCommand(@TargetAggregateIdentifier String id, String name, double price,
                                       int quantity, ProductState state, String categoryId) {
    }

    public record UpdateProductCommand(@TargetAggregateIdentifier String id, String name, double price,
                                       String categoryId) {
    }

    /** Entrée en stock (réapprovisionnement). */
    public record AddProductStockCommand(@TargetAggregateIdentifier String id, int quantity) {
    }

    /** Sortie de stock. */
    public record RemoveProductStockCommand(@TargetAggregateIdentifier String id, int quantity) {
    }

    public record ChangeProductStateCommand(@TargetAggregateIdentifier String id, ProductState state) {
    }
}
