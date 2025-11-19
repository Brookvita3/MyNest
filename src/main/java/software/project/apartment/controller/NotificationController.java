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
import software.project.apartment.dto.notification.NotificationRequest;
import software.project.apartment.dto.notification.NotificationResponse;
import software.project.apartment.service.notification.NotificationService;

@RestController
@RequestMapping(path = "${app.version}/landlord/dashboard/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ResponseObject> createNotification(@RequestBody NotificationRequest request) {
        notificationService.create(request);
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Tạo thông báo thành công")
                        .data(null)
                        .build());
    }

    @GetMapping("")
    public ResponseEntity<ResponseObject> getAllNotifications() {
        return ResponseEntity.ok().body(
                ResponseObject.builder()
                        .message("Lấy danh sách thông báo thành công")
                        .data(notificationService.getAllNotifications())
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
                @RequestBody NotificationRequest request) {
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
