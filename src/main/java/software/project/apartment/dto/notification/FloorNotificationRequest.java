package software.project.apartment.dto.notification;

import java.util.List;

import lombok.Builder;
import lombok.Data;
import software.project.apartment.entity.Floor;
import software.project.apartment.entity.Notification;
import software.project.apartment.enums.NotificationScope;

@Data
@Builder
public class FloorNotificationRequest {
    private String title;
    private String content;
    private String sender;
    private Boolean urgent;
    private NotificationScope scope;
    private List<Integer> floorIds;

    public static Notification toEntity(FloorNotificationRequest request, List<Floor> floors) {
        Notification notification = new Notification();
        notification.setTitle(request.getTitle());
        notification.setContent(request.getContent());
        notification.setSender(request.getSender());
        notification.setUrgent(request.getUrgent() != null ? request.getUrgent() : false);
        notification.setScope(request.getScope());
        notification.setFloors(floors);
        return notification;
    }
}
