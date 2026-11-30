package ma.enset.ecom.orderservice.commonapi.model;

/**
 * Une ligne de commande telle qu'elle voyage dans les commandes et les événements.
 * Le nom et le prix du produit sont COPIÉS au moment de la commande : si le prix change
 * plus tard dans l'inventaire, la commande garde le prix payé.
 *
 * @param discount remise en pourcentage (0 à 100)
 */
public record OrderLineData(
        String lineId,
        String productId,
        String productName,
        int quantity,
        double unitPrice,
        double discount) {

    /** Montant de la ligne après remise. */
    public double amount() {
        return Math.round(quantity * unitPrice * (1 - discount / 100) * 100.0) / 100.0;
    }
}
