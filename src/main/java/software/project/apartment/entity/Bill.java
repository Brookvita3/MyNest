package software.project.apartment.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import software.project.apartment.enums.BillStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bills")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "bill_seq_gen")
    @SequenceGenerator(
            name = "bill_seq_gen",
            sequenceName = "bill_id_seq",
            allocationSize = 1
    )
    private Long id;

    /**
     * 2. Room (Many-to-One relationship to Room Entity)
     * Rule: Only show rooms with active contracts (This logic should be handled in the Service/Repository layer)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false) // Changed join column name
    @NotNull(message = "Room cannot be null")
    private Room room; // Assuming an entity named 'Room' exists

    /**
     * 3. Billing Period (Month/Year)
     * Stored as an Instant, typically representing the first moment of the billing month (e.g., 2025-10-01T00:00:00Z).
     * Defaulting to "Current Month" should be handled in the Service/Controller layer.
     */
    @Column(name = "billing_period", nullable = false)
    @NotNull(message = "Billing period (Month/Year) cannot be null")
    private Instant billingPeriod;

    /**
     * 4. Electricity Start Reading
     * Rule: >= 0
     */
    @Column(name = "electricity_start_reading", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Electricity start reading cannot be null")
    @DecimalMin(value = "0.0", message = "Electricity start reading must be >= 0")
    private BigDecimal electricityStartReading;

    /**
     * 5. Electricity End Reading
     * Rule: >= start reading (This validation should be handled in the Service layer or via a custom validator)
     */
    @Column(name = "electricity_end_reading", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Electricity end reading cannot be null")
    private BigDecimal electricityEndReading;

    /**
     * 6. Water Start Reading
     * Rule: >= 0
     */
    @Column(name = "water_start_reading", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Water start reading cannot be null")
    @DecimalMin(value = "0.0", message = "Water start reading must be >= 0")
    private BigDecimal waterStartReading;

    /**
     * 7. Water End Reading
     * Rule: >= start reading (This validation should be handled in the Service layer)
     */
    @Column(name = "water_end_reading", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Water end reading cannot be null")
    private BigDecimal waterEndReading;


    /**
     * 10. Electricity Charge
     * Calculated in the Service Layer before saving
     * = (End Reading - Start Reading) * Unit Price
     */
    @Column(name = "electricity_charge", nullable = false, precision = 12, scale = 2)
    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal electricityCharge;

    /**
     * 11. Water Charge
     * Calculated in the Service Layer before saving
     * = (End Reading - Start Reading) * Unit Price
     */
    @Column(name = "water_charge", nullable = false, precision = 12, scale = 2)
    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal waterCharge;

    /**
     * 12. Total Amount
     * Calculated in the Service Layer before saving
     * = Electricity Charge + Water Charge
     */
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal totalAmount;

    /**
     * 13. Notes (Optional)
     */
    @Column(name = "notes", length = 1000)
    private String notes;

    /**
     * 14. Payment Status (NEW)
     * Tracks if the bill is PAID or UNPAID.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @NotNull
    private BillStatus status;

    /**
     * 15. Billing Code (For payment)
     * Calculated in the Service Layer before saving
     * It uniquely identifies the bill
     */
    @Column(name = "billing_code", nullable = false)
    @NotNull
    private String billingCode;

    // --- Auditing Fields ---

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;


    // --- HÀM HOOK TỰ ĐỘNG CHẠY ---
    /**
     * Hàm này được JPA tự động gọi NGAY TRƯỚC KHI entity được lưu (persist)
     * lần đầu tiên. Vì chúng ta dùng SEQUENCE, 'this.id' đã có giá trị ở đây.
     */
    @PrePersist
    public void generateBillCode() {
        // Chỉ tạo mã nếu nó chưa tồn tại (tránh ghi đè khi update)
        if (this.billingCode == null && this.id != null) {
            // Định dạng "HD" + 6 số, ví dụ: id=1 -> "HD000001"
            this.billingCode = String.format("HD%06d", this.id);
        }
    }
}
