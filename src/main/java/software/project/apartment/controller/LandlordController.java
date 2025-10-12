package software.project.apartment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import software.project.apartment.dto.ResponseObject;
import software.project.apartment.enums.RoomStatus;
import software.project.apartment.enums.RoomType;
import software.project.apartment.service.landlord.LandlordService;
import software.project.apartment.service.landlord.RoomFilter;

import java.time.Instant;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "${app.version}/landlord")
public class LandlordController {
    private final LandlordService landlordService;

    @GetMapping("/dashboard/rooms")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ResponseObject> getAllRoomWithRenter(
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) RoomStatus status,
            @RequestParam(required = false) Integer minArea,
            @RequestParam(required = false) Integer maxArea,
            @RequestParam(required = false) RoomType type,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) Instant dateExp) {

        RoomFilter filter = RoomFilter.builder()
                .roomId(roomId)
                .status(status)
                .minArea(minArea)
                .maxArea(maxArea)
                .type(type)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .dateExp(dateExp)
                .build();

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("get list room with renter successfully")
                        .data(landlordService.getRoomsWithFilter(filter))
                        .build());
    }

    @DeleteMapping("/dashboard/rooms")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ResponseObject> deleteRoom(@RequestParam(required = false) Integer roomId) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("get list room with renter successfully")
                        .data(landlordService.deleteRoom(roomId))
                        .build());
    }
}
