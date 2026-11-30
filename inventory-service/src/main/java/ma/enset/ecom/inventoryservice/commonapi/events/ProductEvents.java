package ma.enset.ecom.inventoryservice.commonapi.events;

import ma.enset.ecom.inventoryservice.commonapi.enums.ProductState;

/** Événements de l'agrégat Produit. */
public final class ProductEvents {

    private ProductEvents() {
    }

    public record ProductCreatedEvent(String id, String name, double price, int quantity,
                                      ProductState state, String categoryId) {
    }

    public record ProductUpdatedEvent(String id, String name, double price, String categoryId) {
    }

    /** delta > 0 : entrée en stock ; delta < 0 : sortie. newQuantity : stock après l'opération. */
    public record ProductStockChangedEvent(String id, int delta, int newQuantity) {
    }

    public record ProductStateChangedEvent(String id, ProductState oldState, ProductState newState) {
    }
}
