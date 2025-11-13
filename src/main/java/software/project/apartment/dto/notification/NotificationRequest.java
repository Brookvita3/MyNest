package software.project.apartment.dto.notification;

import lombok.Builder;
import lombok.Data;
import software.project.apartment.entity.Notification;

@Data
@Builder
public class NotificationRequest {
    private String title;
    private String content;
    private String sender;
    private Boolean urgent;
    private String scope;

    public static Notification toEntity(NotificationRequest request) {
        Notification notification = new Notification();
        notification.setTitle(request.getTitle());
        notification.setContent(request.getContent());
        notification.setSender(request.getSender());
        notification.setUrgent(request.getUrgent() != null ? request.getUrgent() : false);
        notification.setScope(request.getScope());
        return notification;
    }
}
