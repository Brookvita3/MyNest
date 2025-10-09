package software.project.apartment.entity;

import jakarta.persistence.*;
import lombok.*;
import software.project.apartment.enums.ContractStatus;
import software.project.apartment.enums.RentalTerm;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contracts")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Contract {

    @Id
    private UUID id;

    private Instant startDate;

    private Instant endDate;

    private String image;

    private String contractTerm;

    @Enumerated(EnumType.STRING)
    private RentalTerm rentalTerm;

    @Enumerated(EnumType.STRING)
    private ContractStatus status;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
