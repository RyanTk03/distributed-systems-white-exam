package ma.enset.ecom.inventoryservice.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Modèle de lecture : catégorie. */
@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Category {
    @Id
    private String id;
    private String name;
    private String description;
}
