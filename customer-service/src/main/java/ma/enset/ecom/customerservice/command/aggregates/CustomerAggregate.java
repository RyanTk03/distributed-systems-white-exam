package ma.enset.ecom.customerservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.ecom.customerservice.commonapi.commands.CreateCustomerCommand;
import ma.enset.ecom.customerservice.commonapi.commands.UpdateCustomerCommand;
import ma.enset.ecom.customerservice.commonapi.events.CustomerCreatedEvent;
import ma.enset.ecom.customerservice.commonapi.events.CustomerUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * AGRÉGAT (partie Command) : il reçoit les commandes, applique les règles métier
 * et produit des événements. Son état n'est PAS stocké en base : il est reconstruit
 * à chaque commande en rejouant ses événements (Event Sourcing).
 */
@Aggregate
@NoArgsConstructor // obligatoire : Axon crée l'agrégat vide puis rejoue les événements
public class CustomerAggregate {

    @AggregateIdentifier
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;

    /** Commande de création -> constructeur annoté @CommandHandler. */
    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        if (command.name() == null || command.name().isBlank())
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        if (command.email() == null || !command.email().contains("@"))
            throw new IllegalArgumentException("E-mail invalide");
        apply(new CustomerCreatedEvent(command.id(), command.name(), command.address(),
                command.email(), command.phone()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        if (command.name() == null || command.name().isBlank())
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        apply(new CustomerUpdatedEvent(command.id(), command.name(), command.address(),
                command.email(), command.phone()));
    }

    /** Les @EventSourcingHandler MODIFIENT l'état (jamais de règle métier ici). */
    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.customerId = event.id();
        this.name = event.name();
        this.address = event.address();
        this.email = event.email();
        this.phone = event.phone();
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        this.name = event.name();
        this.address = event.address();
        this.email = event.email();
        this.phone = event.phone();
    }
}
