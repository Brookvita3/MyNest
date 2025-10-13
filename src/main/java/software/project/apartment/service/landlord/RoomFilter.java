package software.project.apartment.service.landlord;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import software.project.apartment.enums.RoomStatus;
import software.project.apartment.enums.RoomType;

import java.time.Instant;

@Getter
@Setter
@Builder
public class RoomFilter {
    private Integer roomId;
    private RoomStatus status;
    private Integer minArea;
    private Integer maxArea;
    private RoomType type;
    private Integer minPrice;
    private Integer maxPrice;
    private Instant fromDate;
    private Instant toDate;
}
