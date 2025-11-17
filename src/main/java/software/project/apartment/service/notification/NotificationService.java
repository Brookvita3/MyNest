package software.project.apartment.service.notification;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.notification.NotificationRequest;
import software.project.apartment.dto.notification.NotificationResponse;
import software.project.apartment.entity.Notification;
import software.project.apartment.repository.NotificationRepository;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public void create(NotificationRequest request) {
        Notification notification = NotificationRequest.toEntity(request);
        notificationRepository.save(notification);
    }

    public NotificationResponse getNotificationById(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
        return NotificationResponse.fromEntity(notification);
    }

    public List<NotificationResponse> getAllNotifications() {
        List<Notification> notifications = notificationRepository.findAll();
        return notifications.stream()
                .map(NotificationResponse::fromEntity)
                .toList();
    }

    public void updateNotification(Long id, NotificationRequest request) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));

        notification.setTitle(request.getTitle());
        notification.setContent(request.getContent());
        notification.setSender(request.getSender());
        notification.setUrgent(request.getUrgent() != null ? request.getUrgent() : false);
        notification.setScope(request.getScope());

        notificationRepository.save(notification);
    }

    public void deleteNotificationById(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new RuntimeException("Notification not found with id: " + id);
        }
        notificationRepository.deleteById(id);
    }
}
