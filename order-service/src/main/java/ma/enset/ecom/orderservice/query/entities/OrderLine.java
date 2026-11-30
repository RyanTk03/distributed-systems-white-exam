package ma.enset.ecom.orderservice.query.entities;

import jakarta.persistence.*;
import lombok.*;

/** Modèle de lecture : ligne de commande (un produit, une quantité, un prix unitaire, une remise). */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderLine {
    @Id
    private String id;
    private String productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    /** Remise en pourcentage. */
    private double discount;
    private double amount;

    @ManyToOne
    private Order order;
}
