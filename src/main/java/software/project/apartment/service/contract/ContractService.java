package software.project.apartment.service.contract;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.project.apartment.dto.contract.CreateContractRequest;
import software.project.apartment.entity.Contract;
import software.project.apartment.entity.Room;
import software.project.apartment.entity.User;
import software.project.apartment.enums.ContractStatus;
import software.project.apartment.exception.DataNotFound;
import software.project.apartment.exception.UserNotFound;
import software.project.apartment.repository.ContractRepository;
import software.project.apartment.repository.RoomRepository;
import software.project.apartment.repository.UserRepository;

import java.time.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final ContractRepository contractRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    @Transactional
    public Contract createContract(CreateContractRequest req) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new UserNotFound("User not found with ID: " + req.getUserId()));

        Room room = roomRepository.findById(req.getRoomId())
                .orElseThrow(() -> new DataNotFound("Room not found with ID: " + req.getRoomId()));

        // ====== Xử lý thời gian chính xác ======
        // Chuyển Instant thành LocalDate theo múi giờ hệ thống
        ZoneId zone = ZoneId.systemDefault();
        LocalDate startDate = req.getStartDate().atZone(zone).toLocalDate();

        // Cộng thêm số tháng tương ứng theo rentalTerm
        LocalDate endDateLocal = startDate.plusMonths(req.getRentalTerm().getMonths());

        // Chuyển lại về Instant để lưu vào DB
        Instant startInstant = startDate.atStartOfDay(zone).toInstant();
        Instant endInstant = endDateLocal.atStartOfDay(zone).toInstant();

        // ====== Tạo hợp đồng ======
        Contract contract = Contract.builder()
                .id(UUID.randomUUID())

                // ====== Bên cho thuê ======
                .lessorName(req.getLessorName())
                .lessorCitizenId(req.getLessorCitizenId())
                .lessorPhone(req.getLessorPhone())
                .lessorAddress(req.getLessorAddress())

                // ====== Bên thuê ======
                .lesseeName(req.getLesseeName())
                .lesseeCitizenId(req.getLesseeCitizenId())
                .lesseePhone(req.getLesseePhone())
                .lesseeAddress(req.getLesseeAddress())

                // ====== Phòng ======
                .room(room)
                .roomName("Phòng " + room.getId())
                .roomStatus(room.getStatus().name())
                .roomPrice(room.getPrice())

                // ====== Thông tin hợp đồng ======
                .startDate(startInstant)
                .endDate(endInstant)
                .rentalTerm(req.getRentalTerm())
                .status(ContractStatus.ACTIVE)
                .user(user)
                .build();

        return contractRepository.save(contract);
    }
}
