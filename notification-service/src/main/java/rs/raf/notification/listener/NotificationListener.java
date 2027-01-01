package rs.raf.notification.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import rs.raf.notification.dto.NotificationMessage;
import rs.raf.notification.service.NotificationService;
import tools.jackson.databind.ObjectMapper;

@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    public NotificationListener(ObjectMapper objectMapper, NotificationService notificationService) {
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
    }

    @JmsListener(destination = "${destination.notifications}")
    public void receive(String json) {
        try {
            notificationService.process(objectMapper.readValue(json, NotificationMessage.class));
        } catch (Exception e) {
            log.error("Poruka nije obradjena: {}", e.getMessage());
        }
    }
}