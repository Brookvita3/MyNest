package software.project.apartment.dto.room;

import java.time.Instant;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.project.apartment.enums.RoomStatus;
import software.project.apartment.enums.RoomType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoomWithRenterDTO {

    private Integer id;
    private Integer floorId;
    private Integer area;
    private RoomStatus status;
    private RoomType type;
    private Integer price;
    private LocalDate dateExp;

    private String renterFullName;

}
