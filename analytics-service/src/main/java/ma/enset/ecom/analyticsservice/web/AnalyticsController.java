package ma.enset.ecom.analyticsservice.web;

import ma.enset.ecom.analyticsservice.model.OrderMessage;
import ma.enset.ecom.analyticsservice.model.OrderStats;
import ma.enset.ecom.analyticsservice.model.WindowStats;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.apache.kafka.streams.state.WindowStoreIterator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import static ma.enset.ecom.analyticsservice.streams.OrdersStreamTopology.ALL;
import static ma.enset.ecom.analyticsservice.streams.OrdersStreamTopology.STATS_STORE;

/**
 * Lecture des résultats Kafka Streams (Interactive Queries sur le state store).
 */
@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final StreamsBuilderFactoryBean streamsFactory;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String ordersTopic;
    private final long windowMs;

    public AnalyticsController(StreamsBuilderFactoryBean streamsFactory, KafkaTemplate<String, Object> kafkaTemplate,
                               @Value("${app.kafka.orders-topic:orders}") String ordersTopic,
                               @Value("${app.analytics.window-seconds:5}") long windowSeconds) {
        this.streamsFactory = streamsFactory;
        this.kafkaTemplate = kafkaTemplate;
        this.ordersTopic = ordersTopic;
        this.windowMs = windowSeconds * 1000;
    }

    /** Les N dernières fenêtres (les fenêtres sans commande valent 0). */
    @GetMapping("/windows")
    public List<WindowStats> windows(@RequestParam(defaultValue = "12") int count) {
        return lastWindows(Math.min(Math.max(count, 1), 120));
    }

    /**
     * Flux temps réel (Server-Sent Events) : chaque seconde, la fenêtre courante
     * et les 12 dernières fenêtres.
     */
    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Map<String, Object>> stream() {
        return Flux.interval(Duration.ZERO, Duration.ofSeconds(1)).map(tick -> {
            List<WindowStats> windows = lastWindows(12);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("windowSeconds", windowMs / 1000);
            payload.put("current", windows.get(windows.size() - 1));
            payload.put("windows", windows);
            payload.put("streamsState", state());
            return payload;
        });
    }

    /**
     * Données de TEST : publie N commandes fictives dans le topic "orders" (réparties sur ~10 s)
     * pour voir les fenêtres se remplir sans saisir de vraies commandes.
     */
    @PostMapping("/simulate")
    public Map<String, Object> simulate(@RequestParam(defaultValue = "30") int count) {
        int n = Math.min(Math.max(count, 1), 500);
        Thread.ofVirtual().start(() -> {
            for (int i = 0; i < n; i++) {
                double total = Math.round(ThreadLocalRandom.current().nextDouble(100, 20000) * 100.0) / 100.0;
                String id = "SIM-" + UUID.randomUUID();
                kafkaTemplate.send(ordersTopic, id, new OrderMessage(id, "SIM", "Simulation", total,
                        ThreadLocalRandom.current().nextInt(1, 6), Instant.now().toString()));
                try {
                    Thread.sleep(10_000L / n);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });
        return Map.of("published", n, "topic", ordersTopic);
    }

    // ------------------------------------------------------------------

    private String state() {
        KafkaStreams streams = streamsFactory.getKafkaStreams();
        return streams == null ? "NOT_STARTED" : streams.state().name();
    }

    /** Lit le state store et aligne le résultat sur les fenêtres de 5 s (les plus anciennes d'abord). */
    private List<WindowStats> lastWindows(int count) {
        long now = System.currentTimeMillis();
        long currentStart = now - (now % windowMs);
        long firstStart = currentStart - (count - 1) * windowMs;

        Map<Long, OrderStats> found = new HashMap<>();
        KafkaStreams streams = streamsFactory.getKafkaStreams();
        if (streams != null && streams.state() == KafkaStreams.State.RUNNING) {
            try {
                ReadOnlyWindowStore<String, OrderStats> store = streams.store(
                        StoreQueryParameters.fromNameAndType(STATS_STORE, QueryableStoreTypes.windowStore()));
                try (WindowStoreIterator<OrderStats> it = store.fetch(ALL, Instant.ofEpochMilli(firstStart), Instant.ofEpochMilli(now))) {
                    while (it.hasNext()) {
                        KeyValue<Long, OrderStats> kv = it.next(); // clé = début de la fenêtre
                        found.put(kv.key, kv.value);
                    }
                }
            } catch (Exception e) {
                // store pas encore prêt (rééquilibrage) : on renvoie des fenêtres vides
            }
        }

        List<WindowStats> result = new ArrayList<>(count);
        for (long start = firstStart; start <= currentStart; start += windowMs) {
            OrderStats s = found.getOrDefault(start, OrderStats.empty());
            result.add(new WindowStats(start, start + windowMs, s.count(), s.total()));
        }
        return result;
    }
}
