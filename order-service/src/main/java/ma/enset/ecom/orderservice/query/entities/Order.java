package ma.enset.ecom.orderservice.query.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.ecom.orderservice.commonapi.enums.OrderStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Modèle de lecture : commande (table "orders" : "order" est un mot réservé SQL). */
@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id
    private String id;
    private String customerId;
    private String customerName;
    private Instant orderDate;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private double total;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<OrderLine> lines = new ArrayList<>();
}
