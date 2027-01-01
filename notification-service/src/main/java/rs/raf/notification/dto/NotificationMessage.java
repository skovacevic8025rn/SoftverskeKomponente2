package rs.raf.notification.dto;

import java.util.Map;

public record NotificationMessage(String type, Long userId, String email, Map<String, String> params) {
}