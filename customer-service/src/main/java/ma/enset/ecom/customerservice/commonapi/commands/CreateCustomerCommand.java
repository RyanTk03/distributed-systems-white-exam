package ma.enset.ecom.customerservice.commonapi.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * COMMANDE : intention de créer un client.
 * Une commande exprime ce que l'on VEUT faire ; elle peut être refusée par l'agrégat.
 * @TargetAggregateIdentifier indique à Axon quel agrégat doit la traiter.
 */
public record CreateCustomerCommand(
        @TargetAggregateIdentifier String id,
        String name,
        String address,
        String email,
        String phone) {
}
