package com.microservicelab.notification.resource;

import java.util.List;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.microservicelab.notification.messaging.OrderCreatedEvent;
import com.microservicelab.notification.service.NotificationLog;

/**
 * Solo para poder inspeccionar (demo/manual) qué eventos se consumieron.
 * No es el propósito central del servicio, que es reaccionar a mensajes.
 */
@Path("/notifications")
@Produces(MediaType.APPLICATION_JSON)
public class NotificationResource {

    private final NotificationLog notificationLog;

    public NotificationResource(NotificationLog notificationLog) {
        this.notificationLog = notificationLog;
    }

    @GET
    public List<OrderCreatedEvent> listReceived() {
        return notificationLog.getReceived();
    }
}
