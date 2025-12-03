package software.project.apartment.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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

    @ManyToOne
    @JoinColumn(name = "floor_id", nullable = false)
    private Floor floor;

    @Enumerated(EnumType.STRING)
    private RoomStatus status;

    @Positive
    private Integer area;

    @Enumerated(EnumType.STRING)
    private RoomType type;

    private Integer price;
    private String description;
    private String images;

    @Default
    @OneToMany(mappedBy = "room", fetch = FetchType.LAZY)
    private List<Contract> contracts = new ArrayList<>();
}