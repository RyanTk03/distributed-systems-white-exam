package ma.enset.ecom.analyticsservice.model;

/**
 * Agrégat calculé par Kafka Streams pour UNE fenêtre temporelle :
 * nombre de commandes et montant total.
 */
public record OrderStats(long count, double total) {

    public static OrderStats empty() {
        return new OrderStats(0, 0);
    }

    /** Ajoute une commande à la fenêtre (objet immuable : on renvoie une nouvelle instance). */
    public OrderStats add(double orderTotal) {
        return new OrderStats(count + 1, Math.round((total + orderTotal) * 100.0) / 100.0);
    }
}
