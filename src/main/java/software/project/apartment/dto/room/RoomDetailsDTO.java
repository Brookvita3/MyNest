package software.project.apartment.dto.room;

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
public class RoomDetailsDTO {
    private Integer id;
    private Integer floorId;
    private Integer area;
    private RoomStatus status;
    private RoomType type;
    private Integer price;
    private String description;
    private String images;
    private String renterFullName;
}
