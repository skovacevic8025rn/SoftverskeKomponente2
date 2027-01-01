package rs.raf.notification.runner;

import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;
import rs.raf.notification.domain.NotificationType;
import rs.raf.notification.domain.Template;
import rs.raf.notification.repository.NotificationTypeRepository;
import rs.raf.notification.repository.TemplateRepository;

@Component
public class DefaultTemplates implements SmartInitializingSingleton {

    private final NotificationTypeRepository types;
    private final TemplateRepository templates;

    public DefaultTemplates(NotificationTypeRepository types, TemplateRepository templates) {
        this.types = types;
        this.templates = templates;
    }

    @Override
    public void afterSingletonsInstantiated() {
        add("ACCOUNT_ACTIVATION", "Aktivacija naloga",
                "Zdravo {{firstName}},\n\naktivirajte nalog: {{link}}");
        add("PASSWORD_RESET", "Promena lozinke",
                "Zdravo {{firstName}},\n\nvas kod za novu lozinku: {{code}}");
        add("RESERVATION_CONFIRMED", "Rezervacija potvrdjena",
                "Zdravo {{firstName}},\n\nrezervacija za {{startTime}} je potvrdjena.");
        add("RESERVATION_CANCELLED", "Rezervacija otkazana",
                "Zdravo {{firstName}},\n\nrezervacija za {{startTime}} je otkazana.");
        add("RESERVATION_EXPIRED", "Rezervacija istekla",
                "Zdravo {{firstName}},\n\nrezervacija za {{startTime}} je istekla jer nije potvrdjena.");
        add("RESERVATION_REMINDER", "Podsetnik za termin",
                "Zdravo {{firstName}},\n\nvas termin pocinje {{startTime}}.");
    }

    private void add(String name, String subject, String body) {
        if (types.existsByName(name)) {
            return;
        }
        NotificationType type = new NotificationType();
        type.setName(name);
        type.setDescription(subject);
        Template template = new Template();
        template.setType(types.save(type));
        template.setSubject(subject);
        template.setBody(body);
        templates.save(template);
    }
}