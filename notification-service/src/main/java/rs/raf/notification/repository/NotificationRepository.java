package rs.raf.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.raf.notification.domain.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserId(Long userId);
}