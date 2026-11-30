package ma.enset.ecom.orderservice.commonapi.enums;

import java.util.Set;

/**
 * Statut d'une commande (énoncé : Créée, Activée, Abandonnée, en Préparation, Expédiée, Livrée).
 * Cycle de vie autorisé :
 *   CREEE -> ACTIVEE -> EN_PREPARATION -> EXPEDIEE -> LIVREE
 *   (CREEE | ACTIVEE | EN_PREPARATION) -> ABANDONNEE
 */
public enum OrderStatus {
    CREEE,
    ACTIVEE,
    ABANDONNEE,
    EN_PREPARATION,
    EXPEDIEE,
    LIVREE;

    /** Statuts que l'on peut atteindre depuis le statut courant. */
    public Set<OrderStatus> nextStatuses() {
        return switch (this) {
            case CREEE -> Set.of(ACTIVEE, ABANDONNEE);
            case ACTIVEE -> Set.of(EN_PREPARATION, ABANDONNEE);
            case EN_PREPARATION -> Set.of(EXPEDIEE, ABANDONNEE);
            case EXPEDIEE -> Set.of(LIVREE);
            case LIVREE, ABANDONNEE -> Set.of();
        };
    }

    public boolean canMoveTo(OrderStatus target) {
        return nextStatuses().contains(target);
    }
}
