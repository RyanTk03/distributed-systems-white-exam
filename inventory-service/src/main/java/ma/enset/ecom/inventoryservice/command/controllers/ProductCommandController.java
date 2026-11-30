package ma.enset.ecom.inventoryservice.command.controllers;

import jakarta.validation.Valid;
import ma.enset.ecom.inventoryservice.commonapi.commands.ProductCommands.*;
import ma.enset.ecom.inventoryservice.commonapi.dtos.InventoryDtos.ProductRequestDTO;
import ma.enset.ecom.inventoryservice.commonapi.dtos.InventoryDtos.StateRequestDTO;
import ma.enset.ecom.inventoryservice.commonapi.dtos.InventoryDtos.StockRequestDTO;
import ma.enset.ecom.inventoryservice.commonapi.queries.InventoryQueries.GetCategoryByIdQuery;
import ma.enset.ecom.inventoryservice.query.entities.Category;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/products")
public class ProductCommandController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final EventStore eventStore;

    public ProductCommandController(CommandGateway commandGateway, QueryGateway queryGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompletableFuture<String> create(@Valid @RequestBody ProductRequestDTO request) {
        checkCategory(request.categoryId());
        return commandGateway.send(new CreateProductCommand(UUID.randomUUID().toString(), request.name(),
                request.price(), request.quantity(), request.state(), request.categoryId()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @Valid @RequestBody ProductRequestDTO request) {
        checkCategory(request.categoryId());
        return commandGateway.send(new UpdateProductCommand(id, request.name(), request.price(), request.categoryId()));
    }

    @PostMapping("/{id}/stock/add")
    public CompletableFuture<Void> addStock(@PathVariable String id, @Valid @RequestBody StockRequestDTO request) {
        return commandGateway.send(new AddProductStockCommand(id, request.quantity()));
    }

    @PostMapping("/{id}/stock/remove")
    public CompletableFuture<Void> removeStock(@PathVariable String id, @Valid @RequestBody StockRequestDTO request) {
        return commandGateway.send(new RemoveProductStockCommand(id, request.quantity()));
    }

    @PutMapping("/{id}/state")
    public CompletableFuture<Void> changeState(@PathVariable String id, @Valid @RequestBody StateRequestDTO request) {
        return commandGateway.send(new ChangeProductStateCommand(id, request.state()));
    }

    /** Historique des événements d'un produit (Event Store). */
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

    /** La catégorie doit exister : on interroge la partie Query via le Query Bus. */
    private void checkCategory(String categoryId) {
        try {
            queryGateway.query(new GetCategoryByIdQuery(categoryId), ResponseTypes.instanceOf(Category.class)).join();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Catégorie introuvable : " + categoryId);
        }
    }
}
