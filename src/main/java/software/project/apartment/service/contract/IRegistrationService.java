package software.project.apartment.service.contract;

import java.util.List;
import java.util.UUID;

import software.project.apartment.dto.contract.CreateContractRequest;
import software.project.apartment.dto.contract.CreateContractResponse;
import software.project.apartment.enums.ContractStatus;

public interface IRegistrationService {

    CreateContractResponse createContractRegistration(CreateContractRequest request);

    CreateContractResponse approveContractRegistration(UUID contractId);

    CreateContractResponse rejectContractRegistration(UUID contractId);

    CreateContractResponse getContractRegistrationDetail(UUID contractId);

    List<CreateContractResponse> getContractRegistrations(ContractStatus status);

    List<CreateContractResponse> getContractRegistrationsForCitizen(String citizenId);
}
