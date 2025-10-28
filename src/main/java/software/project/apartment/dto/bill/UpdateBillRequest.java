package software.project.apartment.dto.bill;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import software.project.apartment.enums.BillStatus;

import java.math.BigDecimal;

/**
 * DTO for updating an existing bill.
 * Room ID and Billing Period are not allowed to be updated.
 */
@Data
public class UpdateBillRequest {

    // RoomID and BillingPeriod are intentionally omitted.
    // An "update" should not change the bill's core identity.
    // If these change, it should be a new bill.

    /**
     * 4. Electricity Start Reading
     */
    @NotNull(message = "Electricity start reading cannot be null")
    @DecimalMin(value = "0.0", message = "Electricity start reading must be >= 0")
    private BigDecimal electricityStartReading;

    /**
     * 5. Electricity End Reading
     */
    @NotNull(message = "Electricity end reading cannot be null")
    @DecimalMin(value = "0.0", message = "Electricity end reading must be >= 0")
    private BigDecimal electricityEndReading;

    /**
     * 6. Water Start Reading
     */
    @NotNull(message = "Water start reading cannot be null")
    @DecimalMin(value = "0.0", message = "Water start reading must be >= 0")
    private BigDecimal waterStartReading;

    /**
     * 7. Water End Reading
     */
    @NotNull(message = "Water end reading cannot be null")
    @DecimalMin(value = "0.0", message = "Water end reading must be >= 0")
    private BigDecimal waterEndReading;

    // --- Fields calculated by FE ---

    /**
     * 10. Electricity Charge (Calculated by FE, Validated by BE)
     */
    @NotNull(message = "Electricity charge cannot be null")
    @DecimalMin(value = "0.0", message = "Electricity charge must be >= 0")
    private BigDecimal electricityCharge;

    /**
     * 11. Water Charge (Calculated by FE, Validated by BE)
     */
    @NotNull(message = "Water charge cannot be null")
    @DecimalMin(value = "0.0", message = "Water charge must be >= 0")
    private BigDecimal waterCharge;

    /**
     * 12. Total Amount (Calculated by FE, Validated by BE)
     */
    @NotNull(message = "Total amount cannot be null")
    @DecimalMin(value = "0.0", message = "Total amount must be >= 0")
    private BigDecimal totalAmount;

    /**
     * 13. Status of Bill (PAID, UNPAID)
     */
    @Enumerated(EnumType.STRING)
    @NotNull
    private BillStatus status;

    /**
     * 13. Notes (Optional)
     */
    private String notes;
}

