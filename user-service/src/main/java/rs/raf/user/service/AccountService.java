package rs.raf.user.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.raf.user.domain.User;
import rs.raf.user.domain.VerificationToken;
import rs.raf.user.domain.VerificationToken.Type;
import rs.raf.user.exception.ApiException;
import rs.raf.user.messaging.NotificationMessage;
import rs.raf.user.repository.UserRepository;
import rs.raf.user.repository.VerificationTokenRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;

@Service
@Transactional
public class AccountService {

    private final SecureRandom random = new SecureRandom();
    private final VerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher events;
    private final String baseUrl;

    public AccountService(VerificationTokenRepository tokenRepository, UserRepository userRepository,
                          PasswordEncoder passwordEncoder, ApplicationEventPublisher events,
                          @Value("${app.base-url}") String baseUrl) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.events = events;
        this.baseUrl = baseUrl;
    }

    public void sendActivation(User user) {
        String token = issue(user, Type.ACTIVATION, Duration.ofHours(24));
        events.publishEvent(new NotificationMessage("ACCOUNT_ACTIVATION", user.getId(), user.getEmail(),
                Map.of("firstName", user.getFirstName(),
                        "link", baseUrl + "/auth/activate?token=" + token)));
    }

    public void activate(String token) {
        consume(token, Type.ACTIVATION).setActive(true);
    }

    public void forgotPassword(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            if (!user.isActive()) {
                sendActivation(user);
                return;
            }
            String token = issue(user, Type.PASSWORD_RESET, Duration.ofMinutes(30));
            events.publishEvent(new NotificationMessage("PASSWORD_RESET", user.getId(), user.getEmail(),
                    Map.of("firstName", user.getFirstName(), "code", token)));
        });
    }

    public void resetPassword(String token, String newPassword) {
        if (newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Lozinka je preduga.");
        }
        consume(token, Type.PASSWORD_RESET).setPassword(passwordEncoder.encode(newPassword));
    }

    private String issue(User user, Type type, Duration validity) {
        tokenRepository.invalidate(user, type, Instant.now());

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        VerificationToken token = new VerificationToken();
        token.setUser(user);
        token.setType(type);
        token.setTokenHash(hash(raw));
        token.setExpiresAt(Instant.now().plus(validity));
        tokenRepository.save(token);
        return raw;
    }

    private User consume(String raw, Type type) {
        String hash = hash(raw);
        if (tokenRepository.markUsed(hash, type, Instant.now()) != 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Link nije ispravan, istekao je ili je vec iskoriscen.");
        }
        return tokenRepository.findByTokenHash(hash).orElseThrow().getUser();
    }

    private String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}