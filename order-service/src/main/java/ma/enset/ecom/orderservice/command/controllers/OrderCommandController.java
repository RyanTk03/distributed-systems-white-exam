package ma.enset.ecom.orderservice.command.controllers;

import feign.FeignException;
import jakarta.validation.Valid;
import ma.enset.ecom.orderservice.command.feign.CustomerRestClient;
import ma.enset.ecom.orderservice.command.feign.CustomerRestClient.Customer;
import ma.enset.ecom.orderservice.command.feign.ProductRestClient;
import ma.enset.ecom.orderservice.command.feign.ProductRestClient.Product;
import ma.enset.ecom.orderservice.commonapi.commands.OrderCommands.ChangeOrderStatusCommand;
import ma.enset.ecom.orderservice.commonapi.commands.OrderCommands.CreateOrderCommand;
import ma.enset.ecom.orderservice.commonapi.dtos.OrderDtos.ChangeStatusRequestDTO;
import ma.enset.ecom.orderservice.commonapi.dtos.OrderDtos.CreateOrderRequestDTO;
import ma.enset.ecom.orderservice.commonapi.dtos.OrderDtos.OrderLineRequestDTO;
import ma.enset.ecom.orderservice.commonapi.model.OrderLineData;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * API de la partie Command des commandes.
 * Avant d'envoyer la commande Axon, on interroge customer-service et inventory-service
 * (OpenFeign + Eureka) pour vérifier le client, le stock et récupérer le prix des produits.
 */
@RestController
@RequestMapping("/commands/orders")
public class OrderCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;
    private final CustomerRestClient customerRestClient;
    private final ProductRestClient productRestClient;

    public OrderCommandController(CommandGateway commandGateway, EventStore eventStore,
                                  CustomerRestClient customerRestClient, ProductRestClient productRestClient) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
        this.customerRestClient = customerRestClient;
        this.productRestClient = productRestClient;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompletableFuture<String> create(@Valid @RequestBody CreateOrderRequestDTO request) {
        Customer customer = fetchCustomer(request.customerId());

        List<OrderLineData> lines = new ArrayList<>();
        for (OrderLineRequestDTO line : request.lines()) {
            Product product = fetchProduct(line.productId());
            if (!"DISPONIBLE".equals(product.state()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Produit « " + product.name() + " » non disponible (" + product.state() + ")");
            if (line.quantity() > product.quantity())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Stock insuffisant pour « " + product.name() + " » : " + product.quantity() + " disponible(s)");
            lines.add(new OrderLineData(UUID.randomUUID().toString(), product.id(), product.name(),
                    line.quantity(), product.price(), line.discount()));
        }

        String address = request.deliveryAddress() != null && !request.deliveryAddress().isBlank()
                ? request.deliveryAddress() : customer.address();
        return commandGateway.send(new CreateOrderCommand(UUID.randomUUID().toString(), customer.id(),
                customer.name(), address, request.deliveryDate(), lines));
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<Void> changeStatus(@PathVariable String id, @Valid @RequestBody ChangeStatusRequestDTO request) {
        return commandGateway.send(new ChangeOrderStatusCommand(id, request.status()));
    }

    /** Historique des événements d'une commande (Event Store). */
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

    private Customer fetchCustomer(String id) {
        try {
            return customerRestClient.getCustomerById(id);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client introuvable : " + id);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "customer-service indisponible");
        }
    }

    private Product fetchProduct(String id) {
        try {
            return productRestClient.getProductById(id);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produit introuvable : " + id);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "inventory-service indisponible");
        }
    }
}
