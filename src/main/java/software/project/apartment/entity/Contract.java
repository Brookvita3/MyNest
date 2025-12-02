package software.project.apartment.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.project.apartment.enums.ContractStatus;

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

    // ====== BÊN THUÊ ======
    private String lesseeFirstName;
    private String lesseeLastName;
    private String lesseeCitizenId;
    private String lesseePhone;
    private String lesseeAddress;

    // ====== THÔNG TIN PHÒNG & HỢP ĐỒNG ======
    private LocalDate startDate;
    private LocalDate endDate;


    private String email;


    // Lấy "Phòng" + romm.getId() chứ room không có roomName
    private String roomName;
    // private Integer roomPrice;
    // private String roomStatus;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    private String image;

    @Enumerated(EnumType.STRING)
    private ContractStatus status;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lessee_id")
    private User user; // người thuê

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "landlord_id")
    private User landlord;

    private String note;

}
