package ma.enset.ecom.customerservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.ecom.customerservice.commonapi.events.CustomerCreatedEvent;
import ma.enset.ecom.customerservice.commonapi.events.CustomerUpdatedEvent;
import ma.enset.ecom.customerservice.query.entities.Customer;
import ma.enset.ecom.customerservice.query.repositories.CustomerRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * PROJECTION (partie Query) : écoute les événements et met à jour la base de lecture.
 * Si la base de lecture est vidée, Axon rejoue tous les événements depuis le début
 * et la reconstruit à l'identique.
 */
@Component
@Transactional
@Slf4j
public class CustomerEventHandler {

    private final CustomerRepository customerRepository;

    public CustomerEventHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        log.info("Projection <- CustomerCreatedEvent {}", event.id());
        customerRepository.save(Customer.builder()
                .id(event.id())
                .name(event.name())
                .address(event.address())
                .email(event.email())
                .phone(event.phone())
                .build());
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        log.info("Projection <- CustomerUpdatedEvent {}", event.id());
        customerRepository.findById(event.id()).ifPresent(customer -> {
            customer.setName(event.name());
            customer.setAddress(event.address());
            customer.setEmail(event.email());
            customer.setPhone(event.phone());
        });
    }

    /** Appelé avant un rejeu complet des événements : on repart d'une base vide. */
    @ResetHandler
    public void reset() {
        customerRepository.deleteAll();
    }
}
