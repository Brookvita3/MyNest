package software.project.apartment.dto.bill;

import lombok.Builder;
import lombok.Data;
import software.project.apartment.entity.Bill;
import software.project.apartment.enums.BillStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;

@Data
@Builder
public class BillResponse {
    private Long id;
    private Integer roomId;
    private Instant billingPeriod;
    private BigDecimal electricityStartReading;
    private BigDecimal electricityEndReading;
    private BigDecimal waterStartReading;
    private BigDecimal waterEndReading;
    private BigDecimal electricityCharge;
    private BigDecimal waterCharge;
    private BigDecimal totalAmount;
    private BillStatus status;
    private String notes;
    private Instant createdAt;
    private Instant updatedAt;
    private String billing_code;

    /**
     * Maps a Bill entity to this BillResponse DTO.
     * @param bill The Bill entity to map from.
     * @return A new BillResponse DTO.
     */
    public static BillResponse fromEntity(Bill bill) {
        if (bill == null) {
            return null;
        }

        BillStatus effectiveStatus = bill.getStatus();

        if (effectiveStatus == BillStatus.UNPAID) {

            Instant dueDate = YearMonth.from(bill.getBillingPeriod().atZone(ZoneOffset.UTC))
                    .plusMonths(1)
                    .atDay(1)
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant();

            if (Instant.now().isAfter(dueDate)) {
                effectiveStatus = BillStatus.OVERDUE;
            }
        }

        return BillResponse.builder()
                .id(bill.getId())
                .roomId(bill.getRoom() != null ? bill.getRoom().getId() : null)
                .billingPeriod(bill.getBillingPeriod())
                .electricityStartReading(bill.getElectricityStartReading())
                .electricityEndReading(bill.getElectricityEndReading())
                .waterStartReading(bill.getWaterStartReading())
                .waterEndReading(bill.getWaterEndReading())
                .electricityCharge(bill.getElectricityCharge())
                .waterCharge(bill.getWaterCharge())
                .status(effectiveStatus)
                .totalAmount(bill.getTotalAmount())
                .notes(bill.getNotes())
                .createdAt(bill.getCreatedAt())
                .billing_code(bill.getBillingCode())
                .updatedAt(bill.getUpdatedAt())
                .build();
    }
}
