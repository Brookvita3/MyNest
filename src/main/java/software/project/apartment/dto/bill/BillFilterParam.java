package software.project.apartment.dto.bill;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import software.project.apartment.enums.BillStatus;

import java.time.YearMonth;

@Getter
@Setter
@Builder
public class BillFilterParam {
    /**
     * Filter by billing month (e.g., "2025-10").
     */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private YearMonth time;

    /**
     * Filter by payment status (PAID, UNPAID, OVERDUE).
     */
    private BillStatus status;
}


