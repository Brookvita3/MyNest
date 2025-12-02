package software.project.apartment.dto.contract;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateContractRequest {
    private Integer roomId;

//    // Bên cho thuê (A)
//    private String lessorName;
//    private String lessorCitizenId;
//    private String lessorPhone;
//    private String lessorAddress;

    // Bên thuê (B)
    @NotBlank
    @Size(max = 120)
    private String lesseFirstName;

    @NotBlank
    @Size(max = 120)
    private String lesseLastName;

    @NotBlank
    @Size(max = 20)
    private String lesseeCitizenId;

    @NotBlank
    @Size(max = 20)
    private String lesseePhone;

    @Size(max = 255)
    private String lesseeAddress;
    // Thông tin phòng
//    private String roomName; => dùng roomName = "phòng " + room.getId()
    // private Integer roomPrice; => đã có từ room rồi nên không cần nữa
    // Thông tin hợp đồng

    @Email
    @NotBlank
    @Size(max = 150)
    private String email;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    // @NotNull
    // private RentalTerm rentalTerm;

    @Size(max = 1000)
    private String note;

}
