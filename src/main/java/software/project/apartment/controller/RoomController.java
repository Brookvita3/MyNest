package software.project.apartment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import software.project.apartment.dto.ResponseObject;
import software.project.apartment.dto.room.RoomDetailsDTO;
import software.project.apartment.enums.RoomStatus;
import software.project.apartment.enums.RoomType;
import software.project.apartment.service.landlord.RoomService;
import software.project.apartment.service.landlord.RoomFilter;

import java.time.Instant;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "${app.version}/landlord/dashboard")
public class RoomController {
    private final RoomService roomService;

    @GetMapping("/rooms")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> getAllRoomWithRenter(
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) RoomStatus status,
            @RequestParam(required = false) Integer minArea,
            @RequestParam(required = false) Integer maxArea,
            @RequestParam(required = false) RoomType type,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) Instant fromDate,
            @RequestParam(required = false) Instant toDate) {

        RoomFilter filter = RoomFilter.builder()
                .roomId(roomId)
                .status(status)
                .minArea(minArea)
                .maxArea(maxArea)
                .type(type)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .fromDate(fromDate)
                .toDate(toDate)
                .build();

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("get list room with renter successfully")
                        .data(roomService.getRoomsWithFilter(filter))
                        .build());
    }

    @GetMapping("/dashboard/rooms/{id}")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> getRoomDetailById(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK)
            .body(ResponseObject.builder()
                .message("Get room detail successfully")
                .data(roomService.getRoomDetailById(id))
                .build());
    }

    // Write a controller to create new room by id using the landlord role
    @PostMapping("/dashboard/rooms")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> createNewRoom(@RequestBody RoomDetailsDTO roomDetailsDTO) {
        RoomDetailsDTO createdRoom = roomService.createNewRoom(roomDetailsDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseObject.builder()
                    .message("Create new room successfully")
                    .data(createdRoom)
                    .build());
    }

    // Write a controller to edit room by id using the landlord role
    @PutMapping("/dashboard/rooms/{id}")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> editRoomById(@PathVariable Integer id, @RequestBody RoomDetailsDTO roomDetailsDTO) {
        RoomDetailsDTO updatedRoom = roomService.editRoom(id, roomDetailsDTO);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Edit room successfully")
                        .data(updatedRoom)
                        .build());
    }

    @DeleteMapping("/dashboard/rooms")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> deleteRoomById(
            @RequestParam Integer roomId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Edit room successfully")
                        .data(roomService.deleteRoom(roomId))
                        .build());
    }
}
