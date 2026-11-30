package ma.enset.ecom.inventoryservice.commonapi.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commandes de l'agrégat Catégorie (regroupées dans un seul fichier : ce sont de simples records). */
public final class CategoryCommands {

    private CategoryCommands() {
    }

    public record CreateCategoryCommand(@TargetAggregateIdentifier String id, String name, String description) {
    }

    public record UpdateCategoryCommand(@TargetAggregateIdentifier String id, String name, String description) {
    }
}
