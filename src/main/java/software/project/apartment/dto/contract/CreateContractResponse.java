package software.project.apartment.dto.contract;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Builder;
import lombok.Value;
import software.project.apartment.enums.ContractStatus;

@Value
@Builder
public class CreateContractResponse {
    UUID id;
    Integer roomId;
    String roomName;
    LocalDate startDate;
    LocalDate endDate;
    String lesseeFirstName;
    String lesseeLastName;
    String lesseeCitizenId;
    String lesseePhone;
    String lesseeAddress;
    String email;
    String note;
    ContractStatus status;
    UUID landlordId;
}
