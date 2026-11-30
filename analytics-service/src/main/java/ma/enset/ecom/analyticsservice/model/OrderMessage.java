package ma.enset.ecom.analyticsservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Message lu dans le topic "orders" (publié par order-service). Copie locale du contrat JSON. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderMessage(
        String orderId,
        String customerId,
        String customerName,
        double total,
        int itemsCount,
        String date) {
}
