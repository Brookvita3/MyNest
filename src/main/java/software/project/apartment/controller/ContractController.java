package software.project.apartment.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.ResponseObject;
import software.project.apartment.dto.contract.CreateContractRequest;
import software.project.apartment.dto.contract.CreateContractResponse;
import software.project.apartment.enums.ContractStatus;
import software.project.apartment.service.contract.ContractService;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "${app.version}/contracts")
public class ContractController {

	private final ContractService contractService;

	@PostMapping("/renter/registration-forms")
	public ResponseEntity<ResponseObject> submitRegistration(@RequestBody @Valid CreateContractRequest request) {
		CreateContractResponse form = contractService.createContractRegistration(request);

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ResponseObject.builder()
						.message("Tạo phiếu đăng ký và hợp đồng đang chờ duyệt thành công")
						.data(form)
						.build());
	}

	@GetMapping("/landlord/registration-forms/list")
	@PreAuthorize("hasRole('ROLE_LANDLORD')")
	public ResponseEntity<ResponseObject> listRegistrationForms(@RequestParam(required = false) ContractStatus status) {
		List<CreateContractResponse> forms = contractService.getContractRegistrations(status);

		return ResponseEntity.ok(ResponseObject.builder()
				.message("Lấy danh sách hợp đồng thành công")
				.data(forms)
				.build());
	}

	@GetMapping("/landlord/registration-forms/detail")
	@PreAuthorize("hasRole('RENTER') or hasRole('LANDLORD')")
	public ResponseEntity<ResponseObject> getRegistrationDetail(@RequestParam UUID registrationId) {
		CreateContractResponse form = contractService.getContractRegistrationDetail(registrationId);

		return ResponseEntity.ok(ResponseObject.builder()
				.message("Lấy chi tiết hợp đồng thành công")
				.data(form)
				.build());
	}

	@PutMapping("/landlord/registration-forms/approve")
	@PreAuthorize("hasRole('ROLE_LANDLORD')")
	public ResponseEntity<ResponseObject> approveRegistration(@RequestParam UUID registrationId) {
		CreateContractResponse contract = contractService.approveContractRegistration(registrationId);

		return ResponseEntity.ok(ResponseObject.builder()
				.message("Phê duyệt hợp đồng thành công")
				.data(contract)
				.build());
	}

	@PutMapping("/landlord/registration-forms/reject")
	@PreAuthorize("hasRole('ROLE_LANDLORD')")
	public ResponseEntity<ResponseObject> rejectRegistration(@RequestParam UUID registrationId) {
		CreateContractResponse contract = contractService.rejectContractRegistration(registrationId);

		return ResponseEntity.ok(ResponseObject.builder()
				.message("Từ chối hợp đồng thành công")
				.data(contract)
				.build());
	}

	/**
	 * Lấy hợp đồng ACTIVE hoặc PENDING theo roomId - cho trang chi tiết phòng
	 */
	@GetMapping("/landlord/room/{roomId}")
	@PreAuthorize("hasRole('ROLE_LANDLORD')")
	public ResponseEntity<ResponseObject> getContractByRoomId(@PathVariable Integer roomId) {
		CreateContractResponse contract = contractService.getContractByRoomId(roomId);

		return ResponseEntity.ok(ResponseObject.builder()
				.message("Lấy hợp đồng theo phòng thành công")
				.data(contract)
				.build());
	}

}
