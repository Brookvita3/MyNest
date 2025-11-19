package software.project.apartment.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.ResponseObject;
import software.project.apartment.dto.notification.FloorNotificationRequest;
import software.project.apartment.dto.notification.NotificationResponse;
import software.project.apartment.dto.notification.RoomNotificationRequest;
import software.project.apartment.service.notification.NotificationService;

@RestController
@RequestMapping(path = "${app.version}/landlord/dashboard/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // create notification for all floors
    @PostMapping("/broadcast")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ResponseObject> broadcastToBuilding(@RequestBody FloorNotificationRequest request) {
        notificationService.broadcastToBuilding(request);
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Gửi thông báo đến toàn bộ tòa nhà thành công")
                        .data(null)
                        .build());
    }
    
    // create notification for all floors
    @PostMapping("/floor/{floorId}/broadcast")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ResponseObject> broadcastToFloor(@PathVariable Integer floorId, @RequestBody FloorNotificationRequest request) {
        notificationService.broadcastToFloor(floorId, request);
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Gửi thông báo đến tầng " + floorId + " thành công")
                        .data(null)
                        .build());
    }

    // create notification for a single room
    @PostMapping("/room/{roomId}")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ResponseObject> sendNotificationToRoom(@PathVariable Integer roomId, @RequestBody RoomNotificationRequest request) {
        notificationService.sendNotificationToRoom(roomId, request);
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Gửi thông báo đến phòng " + roomId + " thành công")
                        .data(null)
                        .build());
    }


    @GetMapping("/all")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ResponseObject> getAllNotifications() {
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Lấy danh sách thông báo thành công")
                        .data(notificationService.getAllNotifications())
                        .build());
    }

    @GetMapping("/renter/all")
    @PreAuthorize("hasRole('RENTER')")
    public ResponseEntity<ResponseObject> getNotificationsForRenter(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Lấy danh sách thông báo cho người thuê thành công")
                        .data(notificationService.getNotificationsForRenter(userId))
                        .build());
    }


    @GetMapping("/{id}")
    public ResponseEntity<ResponseObject> getNotificationById(@PathVariable Long id) {
        NotificationResponse notification = notificationService.getNotificationById(id);
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Lấy thông báo thành công")
                        .data(notification)
                        .build());
    }

    @PutMapping("{id}")
        @PreAuthorize("hasRole('LANDLORD')")
        public ResponseEntity<ResponseObject> updateNotification(@PathVariable Long id,
                @RequestBody FloorNotificationRequest request) {
                notificationService.updateNotification(id, request);
                return ResponseEntity.ok().body(
                        ResponseObject.builder()
                                .message("Cập nhật thông báo thành công")
                                .data(null)
                                .build());
        }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ResponseObject> deleteNotificationById(@PathVariable Long id) {
        notificationService.deleteNotificationById(id);
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Xóa thông báo thành công")
                        .data(null)
                        .build());
    }

    @PutMapping("/{id}/mark-as-read")
    @PreAuthorize("hasRole('RENTER') or hasRole('LANDLORD')")
    public ResponseEntity<ResponseObject> markNotificationAsRead(@PathVariable Long id, Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        notificationService.markAsRead(id, userId);
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Đánh dấu thông báo đã đọc thành công")
                        .data(null)
                        .build());
    }

}
