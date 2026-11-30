package ma.enset.ecom.orderservice.kafka;

import lombok.extern.slf4j.Slf4j;
import ma.enset.ecom.orderservice.commonapi.events.OrderEvents.OrderCreatedEvent;
import ma.enset.ecom.orderservice.commonapi.model.OrderLineData;
import org.apache.kafka.clients.admin.NewTopic;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Pont Axon -> Kafka : chaque OrderCreatedEvent (Axon) est republié dans le topic Kafka "orders".
 * Groupe de traitement "kafka-publisher" en mode subscribing (voir config-repo) : le handler
 * s'exécute au moment où l'événement est publié, il ne rejoue pas l'historique au démarrage.
 */
@Component
@ProcessingGroup("kafka-publisher")
@Slf4j
public class OrderKafkaPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public OrderKafkaPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                               @Value("${app.kafka.orders-topic:orders}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        int items = event.lines().stream().mapToInt(OrderLineData::quantity).sum();
        OrderMessage message = new OrderMessage(event.id(), event.customerId(), event.customerName(),
                event.total(), items, event.orderDate().toString());
        kafkaTemplate.send(topic, event.id(), message)
                .whenComplete((result, error) -> {
                    if (error != null) log.error("Kafka : échec de publication de la commande {}", event.id(), error);
                    else log.info("Kafka -> topic {} : commande {} ({} DH)", topic, event.id(), event.total());
                });
    }

    /** Crée le topic au démarrage s'il n'existe pas (KafkaAdmin). */
    @Bean
    NewTopic ordersTopic(@Value("${app.kafka.orders-topic:orders}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }
}
