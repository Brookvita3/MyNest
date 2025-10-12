package software.project.apartment.dto.contract;

import lombok.Getter;
import lombok.Setter;
import software.project.apartment.enums.RentalTerm;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class CreateContractRequest {
    private UUID userId;
    private Integer roomId;

    // Bên cho thuê (A)
    private String lessorName;
    private String lessorCitizenId;
    private String lessorPhone;
    private String lessorAddress;

    // Bên thuê (B)
    private String lesseeName;
    private String lesseeCitizenId;
    private String lesseePhone;
    private String lesseeAddress;
    // Thông tin phòng
    private String roomName;
    private Integer roomPrice;
    // Thông tin hợp đồng
    private Instant startDate;
    private RentalTerm rentalTerm;

}
