package ma.enset.ecom.orderservice.commonapi.queries;

/** Requêtes (Query Bus) du service de commandes. */
public final class OrderQueries {

    private OrderQueries() {
    }

    public record GetAllOrdersQuery() {
    }

    public record GetOrderByIdQuery(String id) {
    }

    public record GetOrdersByCustomerQuery(String customerId) {
    }
}
