package rs.raf.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import rs.raf.notification.domain.Notification;
import rs.raf.notification.domain.Template;
import rs.raf.notification.dto.NotificationMessage;
import rs.raf.notification.repository.NotificationRepository;
import rs.raf.notification.repository.TemplateRepository;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    // kod i link se ne cuvaju u arhivi
    private static final Set<String> SECRET = Set.of("code", "link");

    private final TemplateRepository templates;
    private final NotificationRepository notifications;
    private final JavaMailSender mailSender;
    private final String from;

    public NotificationService(TemplateRepository templates, NotificationRepository notifications,
                               JavaMailSender mailSender, @Value("${spring.mail.from}") String from) {
        this.templates = templates;
        this.notifications = notifications;
        this.mailSender = mailSender;
        this.from = from;
    }

    public void process(NotificationMessage message) {
        Template template = templates.findByTypeName(message.type())
                .orElseThrow(() -> new IllegalStateException("Nema sablona za tip " + message.type()));

        String subject = fill(template.getSubject(), message.params(), false);

        Notification notification = new Notification();
        notification.setUserId(message.userId());
        notification.setType(message.type());
        notification.setRecipient(message.email());
        notification.setSubject(subject);
        notification.setContent(fill(template.getBody(), message.params(), true));
        notification.setCreatedAt(Instant.now());

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(message.email());
        mail.setSubject(subject);
        mail.setText(fill(template.getBody(), message.params(), false));
        try {
            mailSender.send(mail);
            notification.setSent(true);
        } catch (MailException e) {
            log.error("Email nije poslat: {}", e.getMessage());
        }
        notifications.save(notification);
    }

    private String fill(String text, Map<String, String> params, boolean mask) {
        for (Map.Entry<String, String> p : params.entrySet()) {
            String value = mask && SECRET.contains(p.getKey()) ? "***" : p.getValue();
            text = text.replace("{{" + p.getKey() + "}}", value);
        }
        return text;
    }
}