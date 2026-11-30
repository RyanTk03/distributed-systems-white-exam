package ma.enset.ecom.customerservice.commonapi.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** COMMANDE : modifier les informations d'un client existant. */
public record UpdateCustomerCommand(
        @TargetAggregateIdentifier String id,
        String name,
        String address,
        String email,
        String phone) {
}
