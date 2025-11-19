package software.project.apartment.dto.notification;

import java.util.List;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.project.apartment.entity.Notification;
import software.project.apartment.enums.NotificationScope;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String title;
    private String content;
    private String sender;
    private Boolean urgent;
    private NotificationScope scope;
    private String createdAt;
    private List<Integer> floorIds;
    private Integer roomId; // Room ID for ROOM scope notifications
    private String readAt; // Timestamp when user read the notification (null if unread)

    public static NotificationResponse fromEntity(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setContent(notification.getContent());
        response.setSender(notification.getSender());
        response.setUrgent(notification.getUrgent());
        response.setScope(notification.getScope());
        response.setCreatedAt(notification.getCreatedAt().toString());
        if (notification.getFloors() != null) {
            response.setFloorIds(notification.getFloors().stream()
                    .map(floor -> floor.getId())
                    .collect(Collectors.toList()));
        }
        if (notification.getRoom() != null) {
            response.setRoomId(notification.getRoom().getId());
        }
        return response;
    }

}
