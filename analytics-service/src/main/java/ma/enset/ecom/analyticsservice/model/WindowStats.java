package ma.enset.ecom.analyticsservice.model;

/**
 * Résultat envoyé au front et publié dans le topic "orders-stats".
 *
 * @param start début de la fenêtre (epoch ms)
 * @param end   fin de la fenêtre (epoch ms)
 */
public record WindowStats(long start, long end, long count, double total) {
}
