package ma.enset.ecom.inventoryservice.command.controllers;

import jakarta.validation.Valid;
import ma.enset.ecom.inventoryservice.commonapi.commands.CategoryCommands.CreateCategoryCommand;
import ma.enset.ecom.inventoryservice.commonapi.commands.CategoryCommands.UpdateCategoryCommand;
import ma.enset.ecom.inventoryservice.commonapi.dtos.InventoryDtos.CategoryRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/categories")
public class CategoryCommandController {

    private final CommandGateway commandGateway;

    public CategoryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompletableFuture<String> create(@Valid @RequestBody CategoryRequestDTO request) {
        return commandGateway.send(new CreateCategoryCommand(UUID.randomUUID().toString(),
                request.name(), request.description()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @Valid @RequestBody CategoryRequestDTO request) {
        return commandGateway.send(new UpdateCategoryCommand(id, request.name(), request.description()));
    }
}
