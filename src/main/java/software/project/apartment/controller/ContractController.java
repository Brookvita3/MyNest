package software.project.apartment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import software.project.apartment.dto.ResponseObject;
import software.project.apartment.dto.contract.CreateContractRequest;
import software.project.apartment.entity.Contract;
import software.project.apartment.service.contract.ContractService;

@RestController
@RequestMapping(path = "${app.version}/landlord/dashboard")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;

    @PostMapping("/contracts")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ResponseObject> createContract(@RequestBody CreateContractRequest request) {
        Contract contract = contractService.createContract(request);

        ResponseObject response = ResponseObject.builder()
                .message("Tạo hợp đồng thành công")
                .data(contract)
                .build();

        return ResponseEntity.ok(response);
    }
}
