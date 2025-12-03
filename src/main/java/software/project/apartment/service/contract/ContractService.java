package software.project.apartment.service.contract;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.contract.CreateContractRequest;
import software.project.apartment.dto.contract.CreateContractResponse;
import software.project.apartment.entity.Contract;
import software.project.apartment.entity.Room;
import software.project.apartment.entity.User;
import software.project.apartment.enums.ContractStatus;
import software.project.apartment.enums.Role;
import software.project.apartment.enums.RoomStatus;
import software.project.apartment.exception.DataNotFound;
import software.project.apartment.exception.InvalidRequest;
import software.project.apartment.exception.UserNotFound;
import software.project.apartment.repository.ContractRepository;
import software.project.apartment.repository.RoomRepository;
import software.project.apartment.repository.UserRepository;
import software.project.apartment.service.mail.EmailService;
import software.project.apartment.service.user.UserService;

@Service
@RequiredArgsConstructor
public class ContractService implements IRegistrationService {

    private final ContractRepository contractRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final UserService userService;

    private static final int FULL_NAME_MAX_LENGTH = 100;
    private static final int PHONE_MAX_LENGTH = 15;
    private static final int ADDRESS_MAX_LENGTH = 100;
    private static final Pattern CITIZEN_ID_PATTERN = Pattern.compile("^\\d{12}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9,14}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private void validateRegistrationForm(CreateContractRequest request) {
        if (request == null) {
            throw new InvalidRequest("Thông tin đăng ký không được để trống");
        }

        validateRentalInfo(request);
        validateLesseeInfo(request);
    }

    private void validateLesseeInfo(CreateContractRequest request) {
        String firstName = request.getLesseFirstName();
        if (!StringUtils.hasText(firstName)) {
            throw new InvalidRequest("Tên là bắt buộc");
        }

        String lastName = request.getLesseLastName();
        if (!StringUtils.hasText(lastName)) {
            throw new InvalidRequest("Họ là bắt buộc");
        }

        // Họ và tên không được vượt quá 100 ký tự
        if ((firstName.trim() + " " + lastName.trim()).length() > FULL_NAME_MAX_LENGTH) {
            throw new InvalidRequest("Họ và tên không được vượt quá " + FULL_NAME_MAX_LENGTH + " ký tự");
        }

        String citizenId = request.getLesseeCitizenId();
        if (!StringUtils.hasText(citizenId) || !CITIZEN_ID_PATTERN.matcher(citizenId.trim()).matches()) {
            throw new InvalidRequest("CCCD phải đủ 12 ký tự số");
        }

        String phone = request.getLesseePhone();
        if (!StringUtils.hasText(phone)) {
            throw new InvalidRequest("Số điện thoại là bắt buộc");
        }
        String normalizedPhone = phone.replaceAll("\\s+", "");
        if (normalizedPhone.length() > PHONE_MAX_LENGTH || !PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            throw new InvalidRequest("Số điện thoại phải bắt đầu bằng 0 và tối đa 15 ký tự");
        }

        String email = request.getEmail();
        if (StringUtils.hasText(email)) {
            String normalizedEmail = email.trim();
            if (normalizedEmail.length() > 100) {
                throw new InvalidRequest("Email không được vượt quá 100 ký tự");
            }
            // Contract saved = contractRepository.save(contract);

            // emailService.notifyContractCreations(saved);
            if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
                throw new InvalidRequest("Email không đúng định dạng");
            }
        }

        String address = request.getLesseeAddress();
        if (!StringUtils.hasText(address)) {
            throw new InvalidRequest("Địa chỉ không được bỏ trống");
        }
        if (address.trim().length() > ADDRESS_MAX_LENGTH) {
            throw new InvalidRequest("Địa chỉ không được vượt quá 100 ký tự");
        }
    }

    private void validateRentalInfo(CreateContractRequest request) {
        Integer roomId = request.getRoomId();
        if (roomId == null) {
            throw new InvalidRequest("Phòng yêu cầu là bắt buộc");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new DataNotFound("Không tìm thấy phòng với mã: " + roomId));
        if (room.getStatus() != RoomStatus.AVAILABLE) {
            throw new InvalidRequest("Phòng đã được sử dụng hoặc không sẵn sàng");
        }

        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();
        if (startDate == null || endDate == null) {
            throw new InvalidRequest("Ngày bắt đầu và kết thúc thuê là bắt buộc");
        }
        if (endDate.isBefore(startDate)) {
            throw new InvalidRequest("Ngày kết thúc phải sau ngày bắt đầu");
        }
    }

    @Override
    public CreateContractResponse approveContractRegistration(UUID registrationId) {
        if (registrationId == null) {
            throw new InvalidRequest("Mã đăng ký hợp đồng không hợp lệ");
        }

        Contract contract = contractRepository.findById(registrationId)
                .orElseThrow(() -> new DataNotFound("Không tìm thấy đăng ký hợp đồng với mã: " + registrationId));

        if (contract.getStatus() != ContractStatus.PENDING) {
            throw new InvalidRequest("Chỉ hợp đồng đang chờ duyệt mới có thể được phê duyệt");
        }

        Room room = contract.getRoom();
        if (room == null) {
            throw new DataNotFound("Hợp đồng không chứa thông tin phòng");
        }
        // Cho phép approve khi phòng đang AVAILABLE hoặc REQUESTED
        if (room.getStatus() != RoomStatus.AVAILABLE && room.getStatus() != RoomStatus.REQUESTED) {
            throw new InvalidRequest("Phòng không còn sẵn sàng để phê duyệt hợp đồng");
        }

        room.setStatus(RoomStatus.OCCUPIED);
        contract.setStatus(ContractStatus.ACTIVE);

        roomRepository.save(room);
        Contract activated = contractRepository.save(contract);

        User lesseeUser = userService.createUserFromContract(activated);
        emailService.notifyContractApproval(activated, lesseeUser.getUsername(), lesseeUser.getPassword());

        return toCreateContractResponse(activated);
    }

    @Override
    public CreateContractResponse rejectContractRegistration(UUID registrationId) {
        if (registrationId == null) {
            throw new InvalidRequest("Mã đăng ký hợp đồng không hợp lệ");
        }

        Contract contract = contractRepository.findById(registrationId)
                .orElseThrow(() -> new DataNotFound("Không tìm thấy đăng ký hợp đồng với mã: " + registrationId));

        if (contract.getStatus() != ContractStatus.PENDING) {
            throw new InvalidRequest("Chỉ hợp đồng đang chờ duyệt mới có thể bị từ chối");
        }

        // set room status back to AVAILABLE
        Room room = contract.getRoom();
        if (room != null) {
            room.setStatus(RoomStatus.AVAILABLE);
            roomRepository.save(room);
        }

        contract.setStatus(ContractStatus.REJECTED);

        return toCreateContractResponse(contractRepository.save(contract));
    }

    @Override
    public CreateContractResponse getContractRegistrationDetail(UUID registrationId) {
        if (registrationId == null) {
            throw new InvalidRequest("Mã đăng ký hợp đồng không hợp lệ");
        }

        return toCreateContractResponse(contractRepository.findById(registrationId)
                .orElseThrow(() -> new DataNotFound("Không tìm thấy đăng ký hợp đồng với mã: " + registrationId)));
    }

    @Override
    public List<CreateContractResponse> getContractRegistrations(ContractStatus status) {
        List<Contract> contracts = status == null
                ? contractRepository.findAll()
                : contractRepository.findByStatus(status);
        return contracts.stream().map(this::toCreateContractResponse).toList();
    }

    @Override
    public List<CreateContractResponse> getContractRegistrationsForCitizen(String citizenId) {
        if (!StringUtils.hasText(citizenId)) {
            throw new InvalidRequest("CCCD không được bỏ trống");
        }

        String normalizedId = citizenId.trim();
        if (!CITIZEN_ID_PATTERN.matcher(normalizedId).matches()) {
            throw new InvalidRequest("CCCD phải đủ 12 ký tự số");
        }

        return contractRepository.findByLesseeCitizenId(normalizedId)
                .stream()
                .map(this::toCreateContractResponse)
                .toList();
    }

    /**
     * Lấy hợp đồng ACTIVE theo roomId
     */
    public CreateContractResponse getActiveContractByRoomId(Integer roomId) {
        if (roomId == null) {
            throw new InvalidRequest("Mã phòng không hợp lệ");
        }

        Contract contract = contractRepository.findActiveContractByRoomId(roomId)
                .orElseThrow(() -> new DataNotFound("Không tìm thấy hợp đồng đang hiệu lực cho phòng: " + roomId));

        return toCreateContractResponse(contract);
    }

    /**
     * Lấy hợp đồng ACTIVE hoặc PENDING theo roomId - cho trang chi tiết phòng
     */
    public CreateContractResponse getContractByRoomId(Integer roomId) {
        if (roomId == null) {
            throw new InvalidRequest("Mã phòng không hợp lệ");
        }

        Contract contract = contractRepository.findActiveOrPendingContractByRoomId(roomId)
                .orElseThrow(() -> new DataNotFound("Không tìm thấy hợp đồng cho phòng: " + roomId));

        return toCreateContractResponse(contract);
    }

    @Override
    @Transactional
    public CreateContractResponse createContractRegistration(CreateContractRequest req) {
        validateRegistrationForm(req);

        User landlord = userRepository.findFirstByRole(Role.LANDLORD)
                .orElseThrow(() -> new UserNotFound("Không tìm thấy chủ trọ (LANDLORD) trong hệ thống"));

        // User user = userRepository.findById(req.getUserId())
        // .orElseThrow(() -> new UserNotFound("User not found with ID: " +
        // req.getUserId()));

        Room room = roomRepository.findById(req.getRoomId())
                .orElseThrow(() -> new DataNotFound("Room not found with ID: " + req.getRoomId()));

        // ====== Xử lý thời gian chính xác ======
        LocalDate startDate = req.getStartDate();
        LocalDate endDate = req.getEndDate();
        if (startDate == null || endDate == null) {
            throw new InvalidRequest("Ngày bắt đầu và kết thúc thuê là bắt buộc");
        }

        if (!endDate.isAfter(startDate)) {
            throw new InvalidRequest("Ngày kết thúc phải sau ngày bắt đầu");
        }

        // Change the status of the room to REQUESTED
        room.setStatus(RoomStatus.REQUESTED);

        // ====== Tạo hợp đồng ======
        Contract contract = Contract.builder()
                .id(UUID.randomUUID())

                // ====== Bên thuê ======
                .lesseeFirstName(req.getLesseFirstName())
                .lesseeLastName(req.getLesseLastName())
                .lesseeCitizenId(req.getLesseeCitizenId())
                .lesseePhone(req.getLesseePhone())
                .lesseeAddress(req.getLesseeAddress())

                // ====== Phòng ======
                .room(room)
                .roomName("Phòng " + room.getId())
                .startDate(startDate)
                .endDate(endDate)
                .email(req.getEmail())
                .note(req.getNote())
                .status(ContractStatus.PENDING)
                .landlord(landlord)
                .build();

        Contract saved = contractRepository.save(contract);
        roomRepository.save(room);

        emailService.notifyContractCreations(saved);

        return toCreateContractResponse(saved);
    }

    private CreateContractResponse toCreateContractResponse(Contract contract) {
        return CreateContractResponse.builder()
                .id(contract.getId())
                .roomId(contract.getRoom() != null ? contract.getRoom().getId() : null)
                .roomName(contract.getRoomName())
                .startDate(contract.getStartDate())
                .endDate(contract.getEndDate())
                .lesseeFirstName(contract.getLesseeFirstName())
                .lesseeLastName(contract.getLesseeLastName())
                .lesseeCitizenId(contract.getLesseeCitizenId())
                .lesseePhone(contract.getLesseePhone())
                .lesseeAddress(contract.getLesseeAddress())
                .email(contract.getEmail())
                .note(contract.getNote())
                .status(contract.getStatus())
                .landlordId(contract.getLandlord() != null ? contract.getLandlord().getId() : null)
                .build();
    }

}
