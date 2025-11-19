package software.project.apartment.service.notification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.notification.FloorNotificationRequest;
import software.project.apartment.dto.notification.NotificationResponse;
import software.project.apartment.dto.notification.RoomNotificationRequest;
import software.project.apartment.entity.Contract;
import software.project.apartment.entity.Floor;
import software.project.apartment.entity.Notification;
import software.project.apartment.entity.NotificationReadStatus;
import software.project.apartment.entity.Room;
import software.project.apartment.entity.User;
import software.project.apartment.repository.ContractRepository;
import software.project.apartment.repository.FloorRepository;
import software.project.apartment.repository.NotificationReadStatusRepository;
import software.project.apartment.repository.NotificationRepository;
import software.project.apartment.repository.RoomRepository;
import software.project.apartment.repository.UserRepository;

@SuppressWarnings("null")
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final NotificationReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;
    private final FloorRepository floorRepository;
    private final RoomRepository roomRepository;
    private final ContractRepository contractRepository;

    public void create(FloorNotificationRequest request) {
        List<Floor> floors = new ArrayList<>();
        if (request.getFloorIds() != null && !request.getFloorIds().isEmpty()) {
            floors = floorRepository.findAllById(request.getFloorIds());
        }
        Notification notification = FloorNotificationRequest.toEntity(request, floors);
        notificationRepository.save(notification);
    }

    @Transactional
    public void broadcastToBuilding(FloorNotificationRequest request) {
        // Create notification for all floors
        List<Floor> allFloors = floorRepository.findAll();
        Notification notification = FloorNotificationRequest.toEntity(request, allFloors);
        Notification savedNotification = notificationRepository.save(notification);

        // Get all rooms in the building
        List<Room> allRooms = roomRepository.findAll();
        List<Integer> roomIds = allRooms.stream().map(Room::getId).toList();

        // Get all active contracts for these rooms
        List<Contract> activeContracts = contractRepository.findActiveContractsByRoomIds(roomIds);

        // Create NotificationReadStatus for each renter
        for (Contract contract : activeContracts) {
            User user = contract.getUser();
            if (user != null
                    && !readStatusRepository.existsByNotificationIdAndUserId(savedNotification.getId(), user.getId())) {
                NotificationReadStatus readStatus = NotificationReadStatus.builder()
                        .notification(savedNotification)
                        .user(user)
                        .readAt(null) // Not read yet
                        .build();
                readStatusRepository.save(readStatus);
            }
        }
    }

    @Transactional
    public void broadcastToFloor(Integer floorId, FloorNotificationRequest request) {
        // Create notification for specific floor
        Floor floor = floorRepository.findById(floorId)
                .orElseThrow(() -> new RuntimeException("Floor not found with id: " + floorId));

        List<Floor> floors = List.of(floor);
        Notification notification = FloorNotificationRequest.toEntity(request, floors);
        Notification savedNotification = notificationRepository.save(notification);

        // Get all rooms on this floor
        List<Room> roomsOnFloor = roomRepository.findAllByFloorId(floorId);
        List<Integer> roomIds = roomsOnFloor.stream().map(Room::getId).toList();

        // Get all active contracts for these rooms
        List<Contract> activeContracts = contractRepository.findActiveContractsByRoomIds(roomIds);

        // Create NotificationReadStatus for each renter on this floor
        for (Contract contract : activeContracts) {
            User user = contract.getUser();
            if (user != null
                    && !readStatusRepository.existsByNotificationIdAndUserId(savedNotification.getId(), user.getId())) {
                NotificationReadStatus readStatus = NotificationReadStatus.builder()
                        .notification(savedNotification)
                        .user(user)
                        .readAt(null) // Not read yet
                        .build();
                readStatusRepository.save(readStatus);
            }
        }
    }

    @Transactional
    public void sendNotificationToRoom(Integer roomId, RoomNotificationRequest request) {
        // Find the room and its floor
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found with id: " + roomId));

        Floor floor = room.getFloor();
        if (floor == null) {
            throw new RuntimeException("Room " + roomId + " is not assigned to any floor");
        }

        // Create notification for this room's floor
        List<Floor> floors = List.of(floor);
        Notification notification = RoomNotificationRequest.toEntity(request, floors);
        notification.setRoom(room); // Set the room for ROOM scope
        Notification savedNotification = notificationRepository.save(notification);

        // Get active contract for this specific room
        List<Contract> activeContracts = contractRepository.findActiveContractsByRoomIds(List.of(roomId));

        // Create NotificationReadStatus for the renter of this room
        for (Contract contract : activeContracts) {
            User user = contract.getUser();
            if (user != null
                    && !readStatusRepository.existsByNotificationIdAndUserId(savedNotification.getId(), user.getId())) {
                NotificationReadStatus readStatus = NotificationReadStatus.builder()
                        .notification(savedNotification)
                        .user(user)
                        .readAt(null) // Not read yet
                        .build();
                readStatusRepository.save(readStatus);
            }
        }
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

    public void updateNotification(Long id, FloorNotificationRequest request) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));

        notification.setTitle(request.getTitle());
        notification.setContent(request.getContent());
        notification.setSender(request.getSender());
        notification.setUrgent(request.getUrgent() != null ? request.getUrgent() : false);
        notification.setScope(request.getScope());

        List<Floor> floors = new ArrayList<>();
        if (request.getFloorIds() != null && !request.getFloorIds().isEmpty()) {
            floors = floorRepository.findAllById(request.getFloorIds());
        }
        notification.setFloors(floors);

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

        NotificationReadStatus existingStatus = readStatusRepository
                .findByNotificationIdAndUserId(notificationId, userId)
                .orElse(null);

        if (existingStatus != null) {
            if (existingStatus.getReadAt() == null) {
                existingStatus.setReadAt(Instant.now());
                readStatusRepository.save(existingStatus);
            }
            return;
        }

        NotificationReadStatus readStatus = NotificationReadStatus.builder()
                .notification(notification)
                .user(user)
                .readAt(Instant.now())
                .build();

        if (readStatus == null) {
            throw new IllegalStateException("Failed to build NotificationReadStatus");
        }
        readStatusRepository.save(readStatus);
    }

    public boolean isNotificationReadByUser(Long notificationId, UUID userId) {
        return readStatusRepository.existsByNotificationIdAndUserId(notificationId, userId);
    }

    public List<NotificationResponse> getNotificationsForRenter(UUID userId) {
        // Find active contracts for this renter
        List<Contract> activeContracts = contractRepository.findActiveContractsByUserId(userId);

        if (activeContracts.isEmpty()) {
            return new ArrayList<>();
        }

        // Get all notifications that have a NotificationReadStatus entry for this user
        // This ensures the renter only sees notifications sent to their floor(s)
        List<NotificationReadStatus> readStatuses = readStatusRepository.findByUserId(userId);

        List<NotificationResponse> notificationResponses = new ArrayList<>();
        for (NotificationReadStatus readStatus : readStatuses) {
            Notification notification = readStatus.getNotification();
            NotificationResponse response = NotificationResponse.fromEntity(notification);

            // Add read status information
            response.setReadAt(readStatus.getReadAt() != null ? readStatus.getReadAt().toString() : null);

            notificationResponses.add(response);
        }

        return notificationResponses;
    }
}
