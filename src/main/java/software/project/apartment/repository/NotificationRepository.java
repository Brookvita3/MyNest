package software.project.apartment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import software.project.apartment.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

}
