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

    // ====== BÊN CHO THUÊ ======
    private String lessorName;
    private String lessorCitizenId;
    private String lessorPhone;
    private String lessorAddress;

    // ====== BÊN THUÊ ======
    private String lesseeName;
    private String lesseeCitizenId;
    private String lesseePhone;
    private String lesseeAddress;

    // ====== THÔNG TIN PHÒNG & HỢP ĐỒNG ======
    private Instant startDate;
    private Instant endDate;
    private String roomName;
    private Integer roomPrice;
    private String roomStatus;

    private String contractTerm;
    
    private String image;

    @Enumerated(EnumType.STRING)
    private RentalTerm rentalTerm;

    @Enumerated(EnumType.STRING)
    private ContractStatus status;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user; // người thuê
}
