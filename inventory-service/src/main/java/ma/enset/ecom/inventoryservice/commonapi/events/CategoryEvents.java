package ma.enset.ecom.inventoryservice.commonapi.events;

/** Événements de l'agrégat Catégorie. */
public final class CategoryEvents {

    private CategoryEvents() {
    }

    public record CategoryCreatedEvent(String id, String name, String description) {
    }

    public record CategoryUpdatedEvent(String id, String name, String description) {
    }
}
