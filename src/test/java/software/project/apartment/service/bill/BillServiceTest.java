package software.project.apartment.service.bill;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;


/**
 * Unit tests for {@link BillService}.
 */
@ExtendWith(MockitoExtension.class)
class BillServiceTest {

    @Mock
    private BillRepository billRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private BillCalculation billCalculation;

    @InjectMocks
    private BillService billService;

    // Sample data
    private Room sampleRoom;
    private Bill sampleBill;
    private CreateBillRequest createRequest;
    private UpdateBillRequest updateRequest;

    @BeforeEach
    void setUp() {
        // --- 1. Create sample entities ---
        sampleRoom = new Room(); // Assume Room has a no-args constructor and setter methods
        sampleRoom.setId(101);

        // Use YearMonth for the billing period
        YearMonth period = YearMonth.of(2025, 10);
        Instant periodStart = period.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        // Create a sample Bill entity using the builder
        sampleBill = Bill.builder()
                .id(1L)
                .room(sampleRoom)
                .billingPeriod(periodStart)
                .electricityStartReading(new BigDecimal("100"))
                .electricityEndReading(new BigDecimal("200"))
                .electricityCharge(new BigDecimal("150.00"))
                .waterStartReading(new BigDecimal("50"))
                .waterEndReading(new BigDecimal("70"))
                .waterCharge(new BigDecimal("40.00"))
                .totalAmount(new BigDecimal("190.00"))
                .createdAt(Instant.now())
                .build();

        // Create DTOs for test requests
        createRequest = new CreateBillRequest();
        createRequest.setRoomId(101);
        createRequest.setBillingPeriod(period);
        createRequest.setElectricityStartReading(new BigDecimal("100"));
        createRequest.setElectricityEndReading(new BigDecimal("200"));
        createRequest.setElectricityCharge(new BigDecimal("150.00"));
        createRequest.setWaterStartReading(new BigDecimal("50"));
        createRequest.setWaterEndReading(new BigDecimal("70"));
        createRequest.setWaterCharge(new BigDecimal("40.00"));
        createRequest.setTotalAmount(new BigDecimal("190.00"));

        updateRequest = new UpdateBillRequest();
        updateRequest.setElectricityStartReading(new BigDecimal("110")); // Updated value
        updateRequest.setElectricityEndReading(new BigDecimal("210"));   // Updated value (usage = 100)
        updateRequest.setElectricityCharge(new BigDecimal("150.00"));    // (100 * 1.5)
        updateRequest.setWaterStartReading(new BigDecimal("50"));
        updateRequest.setWaterEndReading(new BigDecimal("70"));
        updateRequest.setWaterCharge(new BigDecimal("40.00"));
        updateRequest.setTotalAmount(new BigDecimal("190.00"));
    }

    // --- Tests for createBill ---

    @Test
    void testCreateBill_Success() {
        // --- 1. Arrange ---
        when(roomRepository.findById(101)).thenReturn(Optional.of(sampleRoom));
        when(billRepository.existsByRoom_IdAndBillingPeriodBetween(anyInt(), any(Instant.class), any(Instant.class))).thenReturn(false);
        doNothing().when(billCalculation).validateCalculations(any(), any(), any(), any(), any(), any(), any());
        when(billRepository.save(any(Bill.class))).thenReturn(sampleBill);

        // --- 2. Act ---
        // Assume BillResponse has a static factory method: fromEntity()
        BillResponse response = billService.createBill(createRequest);

        // --- 3. Assert ---
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("150.00"), response.getElectricityCharge());

        verify(roomRepository, times(1)).findById(101);
        verify(billCalculation, times(1)).validateCalculations(any(), any(), any(), any(), any(), any(), any());
        verify(billRepository, times(1)).existsByRoom_IdAndBillingPeriodBetween(anyInt(), any(Instant.class), any(Instant.class));
        verify(billRepository, times(1)).save(any(Bill.class));
    }

    @Test
    void testCreateBill_Fail_RoomNotFound() {
        // --- 1. Arrange ---
        when(roomRepository.findById(999)).thenReturn(Optional.empty());
        createRequest.setRoomId(999);

        // --- 2. Act & 3. Assert ---
        Exception exception = assertThrows(DataNotFound.class, () -> {
            billService.createBill(createRequest);
        });

        assertEquals("Room not found with id: 999", exception.getMessage());
        verify(billRepository, never()).save(any());
    }

    @Test
    void testCreateBill_Fail_DuplicateBill() {
        // --- 1. Arrange ---
        when(roomRepository.findById(101)).thenReturn(Optional.of(sampleRoom));
        when(billRepository.existsByRoom_IdAndBillingPeriodBetween(anyInt(), any(Instant.class), any(Instant.class))).thenReturn(true);

        // --- 2. Act & 3. Assert ---
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            billService.createBill(createRequest);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(billRepository, never()).save(any());
    }

    @Test
    void testCreateBill_Fail_InvalidReadings() {
        // --- 1. Arrange ---
        createRequest.setElectricityEndReading(new BigDecimal("99")); // End (99) < Start (100)

        // --- 2. Act & 3. Assert ---
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            billService.createBill(createRequest);
        });

        assertTrue(exception.getMessage().contains("must be greater than or equal to start reading"));
        verify(billCalculation, never()).validateCalculations(any(), any(), any(), any(), any(), any(), any());
        verify(billRepository, never()).save(any());
    }

    @Test
    void testCreateBill_Fail_InvalidCalculation() {
        // --- 1. Arrange ---
        doThrow(new InvalidRequest("Electricity charge mismatch"))
                .when(billCalculation).validateCalculations(any(), any(), any(), any(), any(), any(), any());

        // --- 2. Act & 3. Assert ---
        Exception exception = assertThrows(InvalidRequest.class, () -> {
            billService.createBill(createRequest);
        });

        assertEquals("Electricity charge mismatch", exception.getMessage());
        verify(billRepository, never()).save(any());
    }

    // --- Tests for updateBill ---

    @Test
    void testUpdateBill_Success() {
        // --- 1. Arrange ---
        when(billRepository.findById(1L)).thenReturn(Optional.of(sampleBill));
        doNothing().when(billCalculation).validateCalculations(any(), any(), any(), any(), any(), any(), any());

        // This test simulates that 'save' returns an updated Bill entity
        // (could be the same instance or a copy with updated values)
        // and the DTO is created from that updated entity.

        // Create an updated Bill object to simulate the repository response
        Bill returnedBillAfterSave = Bill.builder()
                .id(1L)
                .room(sampleRoom) // Unchanged
                .billingPeriod(sampleBill.getBillingPeriod()) // Unchanged
                .electricityStartReading(updateRequest.getElectricityStartReading()) // 110 (new)
                .electricityEndReading(updateRequest.getElectricityEndReading())     // 210 (new)
                .electricityCharge(updateRequest.getElectricityCharge())
                .waterStartReading(updateRequest.getWaterStartReading())
                .waterEndReading(updateRequest.getWaterEndReading())
                .waterCharge(updateRequest.getWaterCharge())
                .totalAmount(updateRequest.getTotalAmount())
                .build();

        when(billRepository.save(any(Bill.class))).thenReturn(returnedBillAfterSave);
        updateRequest.setStatus(BillStatus.PAID);

        // --- 2. Act ---
        BillResponse response = billService.updateBill(1L, updateRequest);

        // --- 3. Assert ---
        assertNotNull(response);
        assertEquals(1L, response.getId());
        // Verify the updated fields match the returned entity
        assertEquals(new BigDecimal("110"), response.getElectricityStartReading());
        assertEquals(new BigDecimal("210"), response.getElectricityEndReading());

        verify(billRepository, times(1)).findById(1L);
        verify(billCalculation, times(1)).validateCalculations(any(), any(), any(), any(), any(), any(), any());
        verify(billRepository, times(1)).save(any(Bill.class));
    }

    @Test
    void testUpdateBill_Fail_BillNotFound() {
        // --- 1. Arrange ---
        when(billRepository.findById(999L)).thenReturn(Optional.empty());

        // --- 2. Act & 3. Assert ---
        Exception exception = assertThrows(DataNotFound.class, () -> {
            billService.updateBill(999L, updateRequest);
        });

        assertEquals("Bill not found with id: 999", exception.getMessage());
        verify(billRepository, never()).save(any());
    }

    // --- Tests for deleteBill ---

    @Test
    void testDeleteBill_Success() {
        // Arrange
        Bill bill = new Bill();
        bill.setId(1L);
        bill.setStatus(BillStatus.UNPAID);

        // --- 1. Arrange ---
        when(billRepository.existsById(1L)).thenReturn(true);
        when(billRepository.findById(1L)).thenReturn(Optional.of(bill));
        doNothing().when(billRepository).deleteById(1L);

        // --- 2. Act ---
        assertDoesNotThrow(() -> billService.deleteBill(1L));

        // --- 3. Assert ---
        verify(billRepository, times(1)).existsById(1L);
        verify(billRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteBill_Fail_BillNotFound() {
        // --- 1. Arrange ---
        when(billRepository.existsById(999L)).thenReturn(false);

        // --- 2. Act & 3. Assert ---
        Exception exception = assertThrows(DataNotFound.class, () -> {
            billService.deleteBill(999L);
        });

        assertEquals("Bill not found with id: 999", exception.getMessage());
        verify(billRepository, never()).deleteById(anyLong());
    }
}
