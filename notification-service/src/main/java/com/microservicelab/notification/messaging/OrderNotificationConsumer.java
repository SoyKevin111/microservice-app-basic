package com.microservicelab.notification.messaging;

import jakarta.enterprise.context.ApplicationScoped;

import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.jboss.logging.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.microservicelab.notification.service.NotificationLog;

/**
 * Lado consumidor del evento order-created. No expone API pública propia
 * más que /notifications (para inspección) — el trabajo de este servicio
 * es enteramente reactivo a mensajes de RabbitMQ.
 *
 * El payload llega como texto JSON (Order Service lo serializa a mano al
 * publicarlo) y se deserializa acá explícitamente, en vez de depender de
 * conversión automática del conector — mismo criterio en ambos extremos.
 */
@ApplicationScoped
public class OrderNotificationConsumer {

    private static final Logger LOG = Logger.getLogger(OrderNotificationConsumer.class);

    private final NotificationLog notificationLog;
    private final ObjectMapper objectMapper;

    public OrderNotificationConsumer(NotificationLog notificationLog, ObjectMapper objectMapper) {
        this.notificationLog = notificationLog;
        this.objectMapper = objectMapper;
    }

    @Incoming("order-events")
    public void onOrderCreated(String payload) throws Exception {
        OrderCreatedEvent event = objectMapper.readValue(payload, OrderCreatedEvent.class);
        LOG.infof("Notificación (simulada) para pedido %d: total %s -> se enviaría email/SMS al cliente",
                event.orderId(), event.totalPrice());
        notificationLog.record(event);
    }
}
