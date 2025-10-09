package software.project.apartment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.*;
import software.project.apartment.enums.RoomStatus;
import software.project.apartment.enums.RoomType;


@Entity
@Table(name = "rooms")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Room {

    @Id
    private Integer id;
    private Integer floor;

    @Enumerated(EnumType.STRING)
    private RoomStatus status;

    @Positive
    private Integer area;

    @Enumerated(EnumType.STRING)
    private RoomType type;

    private Integer price;
    private String description;
    private String images;

    @OneToOne(mappedBy = "room")
    private Contract contract;
}