package ma.enset.ecom.inventoryservice.commonapi.queries;

/** Requêtes (Query Bus) du service d'inventaire. */
public final class InventoryQueries {

    private InventoryQueries() {
    }

    public record GetAllCategoriesQuery() {
    }

    public record GetCategoryByIdQuery(String id) {
    }

    public record GetAllProductsQuery() {
    }

    public record GetProductByIdQuery(String id) {
    }

    public record GetProductsByCategoryQuery(String categoryId) {
    }
}
