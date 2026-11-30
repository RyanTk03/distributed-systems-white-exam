package ma.enset.ecom.customerservice.command.controllers;

import jakarta.validation.Valid;
import ma.enset.ecom.customerservice.commonapi.commands.CreateCustomerCommand;
import ma.enset.ecom.customerservice.commonapi.commands.UpdateCustomerCommand;
import ma.enset.ecom.customerservice.commonapi.dtos.CustomerRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * API de la partie COMMAND : elle n'écrit rien en base, elle envoie des commandes
 * sur le Command Bus (Axon Server) et renvoie l'identifiant de l'agrégat.
 */
@RestController
@RequestMapping("/commands/customers")
public class CustomerCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CustomerCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompletableFuture<String> create(@Valid @RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new CreateCustomerCommand(
                UUID.randomUUID().toString(),
                request.name(), request.address(), request.email(), request.phone()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @Valid @RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(
                id, request.name(), request.address(), request.email(), request.phone()));
    }

    /** Event Sourcing : l'historique complet des événements d'un client, lu dans l'Event Store. */
    @GetMapping("/{id}/events")
    public List<Map<String, Object>> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(e -> Map.<String, Object>of(
                        "sequence", e.getSequenceNumber(),
                        "type", e.getPayloadType().getSimpleName(),
                        "timestamp", e.getTimestamp().toString(),
                        "payload", e.getPayload()))
                .toList();
    }
}
