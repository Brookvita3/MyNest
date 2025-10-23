package software.project.apartment.dto.bill;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * DTO for creating a new bill.
 * Captures user input fields, including calculations from FE.
 */
@Data
public class CreateBillRequest {

    /**
     * 2. Room (ID)
     */
    @NotNull(message = "Room ID cannot be null")
    private Integer roomId;

    /**
     * 3. Billing Period (Month/Year)
     */
    @NotNull(message = "Billing period cannot be null")
    private YearMonth billingPeriod;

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
     * 13. Notes (Optional)
     */
    private String notes;
}
