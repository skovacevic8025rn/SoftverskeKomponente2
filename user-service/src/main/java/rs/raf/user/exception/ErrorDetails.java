package rs.raf.user.exception;

import java.time.Instant;

public record ErrorDetails(int status, String message, Instant timestamp) {
}
