package ma.enset.ecom.inventoryservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.ecom.inventoryservice.commonapi.commands.CategoryCommands.CreateCategoryCommand;
import ma.enset.ecom.inventoryservice.commonapi.commands.CategoryCommands.UpdateCategoryCommand;
import ma.enset.ecom.inventoryservice.commonapi.events.CategoryEvents.CategoryCreatedEvent;
import ma.enset.ecom.inventoryservice.commonapi.events.CategoryEvents.CategoryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/** Agrégat Catégorie (Event Sourcing). */
@Aggregate
@NoArgsConstructor
public class CategoryAggregate {

    @AggregateIdentifier
    private String categoryId;
    private String name;
    private String description;

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {
        if (command.name() == null || command.name().isBlank())
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire");
        apply(new CategoryCreatedEvent(command.id(), command.name(), command.description()));
    }

    @CommandHandler
    public void handle(UpdateCategoryCommand command) {
        if (command.name() == null || command.name().isBlank())
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire");
        apply(new CategoryUpdatedEvent(command.id(), command.name(), command.description()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        this.categoryId = event.id();
        this.name = event.name();
        this.description = event.description();
    }

    @EventSourcingHandler
    public void on(CategoryUpdatedEvent event) {
        this.name = event.name();
        this.description = event.description();
    }
}
