package rs.raf.user.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.JmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(NotificationPublisher.class);

    private final JmsTemplate jmsTemplate;
    private final MessageHelper messageHelper;
    private final String destination;

    public NotificationPublisher(JmsTemplate jmsTemplate, MessageHelper messageHelper,
                                 @Value("${destination.notifications}") String destination) {
        this.jmsTemplate = jmsTemplate;
        this.messageHelper = messageHelper;
        this.destination = destination;
    }

    // salje tek kad je transakcija uspesno sacuvana
    @TransactionalEventListener
    public void send(NotificationMessage message) {
        log.debug("Poruka za slanje: {}", message);
        try {
            jmsTemplate.convertAndSend(destination, messageHelper.createTextMessage(message));
        } catch (JmsException e) {
            log.error("Broker nije dostupan, poruka nije poslata: {}", e.getMessage());
        }
    }
}