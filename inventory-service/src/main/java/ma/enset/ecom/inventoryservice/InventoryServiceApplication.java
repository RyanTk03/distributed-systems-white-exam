package ma.enset.ecom.inventoryservice;

import lombok.extern.slf4j.Slf4j;
import ma.enset.ecom.inventoryservice.commonapi.commands.CategoryCommands.CreateCategoryCommand;
import ma.enset.ecom.inventoryservice.commonapi.commands.ProductCommands.CreateProductCommand;
import ma.enset.ecom.inventoryservice.commonapi.enums.ProductState;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
@Slf4j
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    /** Catalogue de démo envoyé sous forme de commandes (identifiants fixes -> pas de doublon au redémarrage). */
    @Bean
    CommandLineRunner seedInventory(CommandGateway commandGateway) {
        return args -> {
            List<Object> seed = List.of(
                    new CreateCategoryCommand("CAT-1", "Informatique", "Ordinateurs, écrans et périphériques"),
                    new CreateCategoryCommand("CAT-2", "Téléphonie", "Smartphones et tablettes"),
                    new CreateCategoryCommand("CAT-3", "Accessoires", "Câbles, chargeurs, sacs"),
                    new CreateProductCommand("P-001", "Laptop HP EliteBook", 9500, 25, ProductState.DISPONIBLE, "CAT-1"),
                    new CreateProductCommand("P-002", "Écran Dell 27\"", 2800, 40, ProductState.DISPONIBLE, "CAT-1"),
                    new CreateProductCommand("P-003", "Imprimante Epson", 1500, 0, ProductState.RUPTURE, "CAT-1"),
                    new CreateProductCommand("P-004", "iPhone 16", 11000, 15, ProductState.DISPONIBLE, "CAT-2"),
                    new CreateProductCommand("P-005", "Samsung Galaxy S25", 9000, 20, ProductState.DISPONIBLE, "CAT-2"),
                    new CreateProductCommand("P-006", "Tablette Lenovo", 3200, 0, ProductState.PRODUCTION, "CAT-2"),
                    new CreateProductCommand("P-007", "Chargeur USB-C 65W", 250, 120, ProductState.DISPONIBLE, "CAT-3"),
                    new CreateProductCommand("P-008", "Sac à dos 15\"", 400, 60, ProductState.DISPONIBLE, "CAT-3"));
            for (Object command : seed) {
                try {
                    commandGateway.sendAndWait(command);
                } catch (Exception e) {
                    log.debug("Déjà présent dans l'Event Store : {}", command);
                }
            }
            log.info("Catalogue de démo prêt");
        };
    }
}
