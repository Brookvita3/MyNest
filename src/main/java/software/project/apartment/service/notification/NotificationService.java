package software.project.apartment.service.notification;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.notification.NotificationRequest;
import software.project.apartment.dto.notification.NotificationResponse;
import software.project.apartment.entity.Notification;
import software.project.apartment.entity.NotificationReadStatus;
import software.project.apartment.entity.User;
import software.project.apartment.repository.NotificationReadStatusRepository;
import software.project.apartment.repository.NotificationRepository;
import software.project.apartment.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final NotificationReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;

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

    public void markAsRead(Long notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (readStatusRepository.existsByNotificationIdAndUserId(notificationId, userId)) {
            return;
        }

        NotificationReadStatus readStatus = NotificationReadStatus.builder()
                .notification(notification)
                .user(user)
                .readAt(Instant.now())
                .build();
        
        readStatusRepository.save(readStatus);
    }

    public boolean isNotificationReadByUser(Long notificationId, UUID userId) {
        return readStatusRepository.existsByNotificationIdAndUserId(notificationId, userId);
    }
}
