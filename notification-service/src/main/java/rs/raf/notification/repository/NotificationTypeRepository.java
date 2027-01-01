package rs.raf.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.raf.notification.domain.NotificationType;

public interface NotificationTypeRepository extends JpaRepository<NotificationType, Long> {

    boolean existsByName(String name);
}