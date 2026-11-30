package ma.enset.ecom.inventoryservice.query.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.ecom.inventoryservice.commonapi.enums.ProductState;

/** Modèle de lecture : produit (chaque produit appartient à une catégorie). */
@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id
    private String id;
    private String name;
    private double price;
    private int quantity;
    @Enumerated(EnumType.STRING)
    private ProductState state;
    @ManyToOne(fetch = FetchType.EAGER)
    private Category category;
}
