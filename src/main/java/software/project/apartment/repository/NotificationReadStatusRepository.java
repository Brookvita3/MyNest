package software.project.apartment.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import software.project.apartment.entity.NotificationReadStatus;

@Repository
public interface NotificationReadStatusRepository extends JpaRepository<NotificationReadStatus, Long> {
    Optional<NotificationReadStatus> findByNotificationIdAndUserId(Long notificationId, UUID userId);
    boolean existsByNotificationIdAndUserId(Long notificationId, UUID userId);
    List<NotificationReadStatus> findByUserId(UUID userId);
}
