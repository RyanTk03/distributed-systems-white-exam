package ma.enset.ecom.customerservice.commonapi.events;

/**
 * ÉVÉNEMENT : un client A ÉTÉ créé (fait passé, immuable).
 * Il est stocké dans l'Event Store (Axon Server) puis diffusé à la partie Query.
 */
public record CustomerCreatedEvent(
        String id,
        String name,
        String address,
        String email,
        String phone) {
}
