package software.project.apartment.service.bill;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import software.project.apartment.dto.bill.BillFilterParam;
import software.project.apartment.dto.bill.BillResponse;
import software.project.apartment.dto.bill.CreateBillRequest;
import software.project.apartment.dto.bill.UpdateBillRequest;
import software.project.apartment.entity.Bill;
import software.project.apartment.entity.Room;
import software.project.apartment.enums.BillStatus;
import software.project.apartment.exception.DataNotFound;
import software.project.apartment.exception.InvalidRequest;
import software.project.apartment.repository.BillRepository;
import software.project.apartment.repository.RoomRepository;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillService {

    private final BillRepository billRepository;
    private final RoomRepository roomRepository;
    private final BillCalculation billCalculation;
    private final BillSpecification billSpecification;

    @Transactional
    public BillResponse createBill(CreateBillRequest request) {
        
        // --- 1. Validation (Business Rules) ---

        // Rule 5: Electricity end reading must be >= start reading
        if (request.getElectricityEndReading().compareTo(request.getElectricityStartReading()) < 0) {
            throw new IllegalArgumentException("Electricity end reading must be greater than or equal to start reading.");
        }

        // Rule 7: Water end reading must be >= start reading
        if (request.getWaterEndReading().compareTo(request.getWaterStartReading()) < 0) {
            throw new IllegalArgumentException("Water end reading must be greater than or equal to start reading.");
        }

        // --- 2. Validation (Backend Calculations vs FE Data) ---
        billCalculation.validateCalculations(
                request.getElectricityStartReading(), request.getElectricityEndReading(), request.getElectricityCharge(),
                request.getWaterStartReading(), request.getWaterEndReading(), request.getWaterCharge(),
                request.getTotalAmount()
        );

        // --- 3. Find Related Entity (Room) ---
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new DataNotFound("Room not found with id: " + request.getRoomId()));

        // --- 4. Handle Billing Period & Check Duplicates (Rule 3) ---
        Instant billingPeriodStart = request.getBillingPeriod().atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant billingPeriodEnd = request.getBillingPeriod().atEndOfMonth().atTime(23, 59, 59).atZone(ZoneOffset.UTC).toInstant();

        if (billRepository.existsByRoom_IdAndBillingPeriodBetween(request.getRoomId(), billingPeriodStart, billingPeriodEnd)) {
            throw new IllegalStateException("A bill for room " + request.getRoomId() +
                    " for the period " + request.getBillingPeriod() + " already exists.");
        }

        // --- 5. Create Entity (using Builder) and Save ---
        Bill bill = Bill.builder()
                .room(room)
                .billingPeriod(billingPeriodStart)
                .electricityStartReading(request.getElectricityStartReading())
                .electricityEndReading(request.getElectricityEndReading())
                .waterStartReading(request.getWaterStartReading())
                .waterEndReading(request.getWaterEndReading())
                .electricityCharge(request.getElectricityCharge())
                .waterCharge(request.getWaterCharge())
                .totalAmount(request.getTotalAmount())
                .notes(request.getNotes())
                .status(BillStatus.UNPAID)
                .build();

        Bill savedBill = billRepository.save(bill);

        return BillResponse.fromEntity(savedBill);
    }

    @Transactional
    public BillResponse updateBill(Long id, UpdateBillRequest request) {
        // 1. Find existing bill
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new DataNotFound("Bill not found with id: " + id));

        // 2. Validation (Business Rules)
        if (request.getElectricityEndReading().compareTo(request.getElectricityStartReading()) < 0) {
            throw new IllegalArgumentException("Electricity end reading must be greater than or equal to start reading.");
        }
        if (request.getWaterEndReading().compareTo(request.getWaterStartReading()) < 0) {
            throw new IllegalArgumentException("Water end reading must be greater than or equal to start reading.");
        }
        if (request.getStatus() != BillStatus.PAID && request.getStatus() != BillStatus.UNPAID) {
            throw new IllegalArgumentException("Invalid status update. Can only set to PAID or UNPAID.");
        }

        // 3. Validation (Backend Calculations vs FE Data)
        billCalculation.validateCalculations(
                request.getElectricityStartReading(), request.getElectricityEndReading(), request.getElectricityCharge(),
                request.getWaterStartReading(), request.getWaterEndReading(), request.getWaterCharge(),
                request.getTotalAmount()
        );

        // 4. Update entity fields
        bill.setElectricityStartReading(request.getElectricityStartReading());
        bill.setElectricityEndReading(request.getElectricityEndReading());
        bill.setWaterStartReading(request.getWaterStartReading());
        bill.setWaterEndReading(request.getWaterEndReading());
        bill.setElectricityCharge(request.getElectricityCharge());
        bill.setWaterCharge(request.getWaterCharge());
        bill.setTotalAmount(request.getTotalAmount());
        bill.setStatus(request.getStatus());
        bill.setNotes(request.getNotes());

        // 5. Save (JPA handles update)
        Bill updatedBill = billRepository.save(bill);

        // 6. Return DTO
        return BillResponse.fromEntity(updatedBill);
    }

    @Transactional
    public void deleteBill(Long id) {
        if (!billRepository.existsById(id)) {
            throw new DataNotFound("Bill not found with id: " + id);
        }
        Bill existed = billRepository.findById(id)
                .orElseThrow(() -> new DataNotFound("Bill not found with id: " + id));
        if (existed.getStatus()==BillStatus.PAID) {
            throw new InvalidRequest("Not allowed to delete bill with id: " + id);
        }
        billRepository.deleteById(id);
    }

    @Transactional
    public List<BillResponse> getBillWithFilter(BillFilterParam filterParam) {
        Specification<Bill> spec = billSpecification.build(filterParam);
        List<Bill> bills = billRepository.findAll(spec);

        return bills.stream()
                .map(BillResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public BillResponse getBillWithId(Long id) {
        Bill bill = billRepository.findById(id).orElseThrow(() -> new DataNotFound("Bill not found with id: " + id));
        return BillResponse.fromEntity(bill);
    }
}
