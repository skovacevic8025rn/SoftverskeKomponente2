package rs.raf.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.raf.notification.domain.Template;

import java.util.Optional;

public interface TemplateRepository extends JpaRepository<Template, Long> {

    Optional<Template> findByTypeName(String name);

    boolean existsByTypeId(Long typeId);
}