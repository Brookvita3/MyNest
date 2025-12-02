package software.project.apartment.service.contract;

import java.util.List;
import java.util.UUID;

import software.project.apartment.dto.contract.CreateContractRequest;
import software.project.apartment.dto.contract.CreateContractResponse;
import software.project.apartment.entity.Contract;
import software.project.apartment.enums.ContractStatus;

public interface IRegistrationService {

    CreateContractResponse createContractRegistration(CreateContractRequest request);

    Contract approveContractRegistration(UUID contractId);

    Contract rejectContractRegistration(UUID contractId);

    Contract getContractRegistrationDetail(UUID contractId);

    List<Contract> getContractRegistrations(ContractStatus status);

    List<Contract> getContractRegistrationsForCitizen(String citizenId);
}
