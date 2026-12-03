package com.hubu.cloud.websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/notify")
    @SendTo("/topic/notify")
    public NotificationMessage notifyAll(NotificationMessage message) {
        return message;
    }

    // 单用户推送
    public void notifyUser(NotificationMessage message) {
        if (message.getToUserId() != null) {
            messagingTemplate.convertAndSend("/topic/notify/" + message.getToUserId(), message);
        }
    }
}
