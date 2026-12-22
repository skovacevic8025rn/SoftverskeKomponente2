package rs.raf.user.messaging;

import java.util.Map;

public record NotificationMessage(String type, String email, Map<String, String> params) {
}