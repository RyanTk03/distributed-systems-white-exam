package ma.enset.ecom.customerservice.commonapi.events;

/** ÉVÉNEMENT : les informations d'un client ont été modifiées. */
public record CustomerUpdatedEvent(
        String id,
        String name,
        String address,
        String email,
        String phone) {
}
