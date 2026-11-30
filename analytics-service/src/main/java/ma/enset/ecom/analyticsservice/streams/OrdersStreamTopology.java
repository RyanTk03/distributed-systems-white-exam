package ma.enset.ecom.analyticsservice.streams;

import lombok.extern.slf4j.Slf4j;
import ma.enset.ecom.analyticsservice.model.OrderMessage;
import ma.enset.ecom.analyticsservice.model.OrderStats;
import ma.enset.ecom.analyticsservice.model.WindowStats;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.errors.StreamsUncaughtExceptionHandler;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.config.StreamsBuilderFactoryBeanConfigurer;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Duration;

/**
 * Topologie Kafka Streams (Real time Data Analytics) :
 *
 *   topic "orders"  --(groupBy "ALL")--> fenêtres de 5 s --(aggregate)--> {count, total}
 *                                                              |
 *                                    state store "order-stats-store" (lu par l'API REST)
 *                                                              |
 *                                                     topic "orders-stats"
 */
@Configuration
@EnableKafkaStreams
@Slf4j
public class OrdersStreamTopology {

    /** Nom du state store interrogé par AnalyticsController (Interactive Queries). */
    public static final String STATS_STORE = "order-stats-store";
    /** Toutes les commandes sont regroupées sous la même clé : statistiques globales. */
    public static final String ALL = "ALL";

    @Value("${app.kafka.orders-topic:orders}")
    private String ordersTopic;
    @Value("${app.kafka.stats-topic:orders-stats}")
    private String statsTopic;
    @Value("${app.analytics.window-seconds:5}")
    private long windowSeconds;

    @Bean
    KStream<String, OrderMessage> ordersStream(StreamsBuilder builder) {
        // Sérialisation JSON sans en-tête de type (le producteur n'en envoie pas)
        JsonSerde<OrderMessage> orderSerde = new JsonSerde<>(OrderMessage.class).ignoreTypeHeaders().noTypeInfo();
        JsonSerde<OrderStats> statsSerde = new JsonSerde<>(OrderStats.class).ignoreTypeHeaders().noTypeInfo();
        JsonSerde<WindowStats> windowSerde = new JsonSerde<>(WindowStats.class).ignoreTypeHeaders().noTypeInfo();

        KStream<String, OrderMessage> orders = builder.stream(ordersTopic, Consumed.with(Serdes.String(), orderSerde));

        orders
                .filter((key, order) -> order != null && order.total() >= 0)
                // 1) une seule clé -> un seul groupe : toutes les commandes
                .groupBy((key, order) -> ALL, Grouped.with(Serdes.String(), orderSerde))
                // 2) fenêtres "tumbling" de 5 secondes (sans délai de grâce)
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(windowSeconds)))
                // 3) nombre et total des commandes de chaque fenêtre
                .aggregate(OrderStats::empty,
                        (key, order, stats) -> stats.add(order.total()),
                        Materialized.<String, OrderStats, WindowStore<Bytes, byte[]>>as(STATS_STORE)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(statsSerde))
                // 4) chaque mise à jour est aussi publiée dans le topic orders-stats
                .toStream()
                .map((windowedKey, stats) -> KeyValue.pair(
                        windowedKey.key() + "@" + windowedKey.window().start(),
                        new WindowStats(windowedKey.window().start(), windowedKey.window().end(),
                                stats.count(), stats.total())))
                .peek((key, stats) -> log.info("Fenêtre {} : {} commande(s), total {} DH", key, stats.count(), stats.total()))
                .to(statsTopic, Produced.with(Serdes.String(), windowSerde));

        return orders;
    }

    /** Un thread Kafka Streams en erreur est remplacé au lieu d'arrêter toute l'application. */
    @Bean
    StreamsBuilderFactoryBeanConfigurer streamsErrorHandler() {
        return factoryBean -> factoryBean.setStreamsUncaughtExceptionHandler(exception -> {
            log.error("Erreur Kafka Streams, remplacement du thread", exception);
            return StreamsUncaughtExceptionHandler.StreamThreadExceptionResponse.REPLACE_THREAD;
        });
    }

    /** Les topics doivent exister avant le démarrage de Kafka Streams : KafkaAdmin les crée. */
    @Bean
    NewTopic ordersTopicDefinition() {
        return TopicBuilder.name(ordersTopic).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic statsTopicDefinition() {
        return TopicBuilder.name(statsTopic).partitions(1).replicas(1).build();
    }
}
