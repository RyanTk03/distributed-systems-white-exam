package ma.enset.ecom.customerservice;

import lombok.extern.slf4j.Slf4j;
import ma.enset.ecom.customerservice.commonapi.commands.CreateCustomerCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
@Slf4j
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    /**
     * Données de démo envoyées sous forme de COMMANDES (et non insérées en base).
     * Les identifiants sont fixes : au redémarrage, la commande est refusée par Axon
     * (l'agrégat existe déjà dans l'Event Store) et on l'ignore -> pas de doublon.
     */
    @Bean
    CommandLineRunner seedCustomers(CommandGateway commandGateway) {
        return args -> {
            List<CreateCustomerCommand> seed = List.of(
                    new CreateCustomerCommand("C-001", "Mohammed Alaoui", "12 Bd Zerktouni, Casablanca", "mohammed@gmail.com", "0611223344"),
                    new CreateCustomerCommand("C-002", "Amine Boussaid", "5 Rue Allal Ben Abdellah, Rabat", "amine@gmail.com", "0622334455"),
                    new CreateCustomerCommand("C-003", "Yassine Idrissi", "8 Av. Hassan II, Mohammedia", "yassine@gmail.com", "0633445566"));
            for (CreateCustomerCommand command : seed) {
                try {
                    commandGateway.sendAndWait(command);
                    log.info("Client de démo créé : {}", command.id());
                } catch (Exception e) {
                    log.info("Client de démo {} déjà présent dans l'Event Store", command.id());
                }
            }
        };
    }
}
