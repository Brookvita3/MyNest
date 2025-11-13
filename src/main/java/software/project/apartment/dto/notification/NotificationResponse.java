package software.project.apartment.dto.notification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.project.apartment.entity.Notification;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String title;
    private String content;
    private String sender;
    private Boolean urgent;
    private String scope;
    private String createdAt;

    public static NotificationResponse fromEntity(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setContent(notification.getContent());
        response.setSender(notification.getSender());
        response.setUrgent(notification.getUrgent());
        response.setScope(notification.getScope());
        response.setCreatedAt(notification.getCreatedAt().toString());
        return response;
    }

}
