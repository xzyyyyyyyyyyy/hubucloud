package com.hubu.cloud.mq;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.hubu.cloud.websocket.NotificationController;
import com.hubu.cloud.websocket.NotificationMessage;

@Component
public class NotificationConsumer {

    private final NotificationController notificationController;

    public NotificationConsumer(NotificationController notificationController) {
        this.notificationController = notificationController;
    }

    @RabbitListener(queues = "notification.queue")
    public void receive(NotificationMessage message) {
        notificationController.notifyUser(message);
    }
}
