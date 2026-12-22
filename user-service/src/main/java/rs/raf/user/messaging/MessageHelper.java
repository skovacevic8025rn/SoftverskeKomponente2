package rs.raf.user.messaging;

import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class MessageHelper {

    private final ObjectMapper objectMapper;

    public MessageHelper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String createTextMessage(Object object) {
        return objectMapper.writeValueAsString(object);
    }
}