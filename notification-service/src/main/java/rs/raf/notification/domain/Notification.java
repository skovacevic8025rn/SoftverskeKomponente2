package rs.raf.notification.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String type;
    private String recipient;
    private String subject;

    @Column(length = 4000)
    private String content;

    private boolean sent;
    private Instant createdAt;
}