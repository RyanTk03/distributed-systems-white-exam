package ma.enset.ecom.orderservice.kafka;

/**
 * Message publié dans le topic Kafka "orders" à chaque commande créée.
 * C'est le contrat d'intégration avec analytics-service (JSON, sans type Java).
 */
public record OrderMessage(
        String orderId,
        String customerId,
        String customerName,
        double total,
        int itemsCount,
        String date) {
}
