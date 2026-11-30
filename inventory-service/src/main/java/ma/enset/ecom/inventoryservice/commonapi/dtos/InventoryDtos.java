package ma.enset.ecom.inventoryservice.commonapi.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import ma.enset.ecom.inventoryservice.commonapi.enums.ProductState;

/** Corps JSON reçus par les API de commande. */
public final class InventoryDtos {

    private InventoryDtos() {
    }

    public record CategoryRequestDTO(
            @NotBlank(message = "Le nom est obligatoire") String name,
            String description) {
    }

    public record ProductRequestDTO(
            @NotBlank(message = "Le nom est obligatoire") String name,
            @Positive(message = "Le prix doit être positif") double price,
            @Min(value = 0, message = "La quantité ne peut pas être négative") int quantity,
            ProductState state,
            @NotBlank(message = "La catégorie est obligatoire") String categoryId) {
    }

    public record StockRequestDTO(@Positive(message = "La quantité doit être positive") int quantity) {
    }

    public record StateRequestDTO(@NotNull(message = "L'état est obligatoire") ProductState state) {
    }
}
