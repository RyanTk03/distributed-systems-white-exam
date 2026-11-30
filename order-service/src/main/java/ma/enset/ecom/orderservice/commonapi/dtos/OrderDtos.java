package ma.enset.ecom.orderservice.commonapi.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import ma.enset.ecom.orderservice.commonapi.enums.OrderStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Objets JSON échangés avec le front (entrée des commandes, sortie des requêtes). */
public final class OrderDtos {

    private OrderDtos() {
    }

    // ---------------- Entrée (API de commande) ----------------

    public record OrderLineRequestDTO(
            @NotBlank(message = "Produit obligatoire") String productId,
            @Positive(message = "La quantité doit être positive") int quantity,
            @DecimalMin(value = "0", message = "Remise invalide")
            @DecimalMax(value = "100", message = "La remise ne peut pas dépasser 100 %") double discount) {
    }

    public record CreateOrderRequestDTO(
            @NotBlank(message = "Client obligatoire") String customerId,
            String deliveryAddress,
            @NotNull(message = "Date de livraison obligatoire") LocalDate deliveryDate,
            @NotEmpty(message = "La commande doit contenir au moins une ligne") List<@Valid OrderLineRequestDTO> lines) {
    }

    public record ChangeStatusRequestDTO(@NotNull(message = "Statut obligatoire") OrderStatus status) {
    }

    // ---------------- Sortie (API de requête) ----------------

    public record OrderLineView(String id, String productId, String productName, int quantity,
                                double unitPrice, double discount, double amount) {
    }

    public record OrderView(String id, String customerId, String customerName, Instant orderDate,
                            LocalDate deliveryDate, String deliveryAddress, OrderStatus status,
                            double total, List<OrderLineView> lines) {
    }
}
