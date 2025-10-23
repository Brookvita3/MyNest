package software.project.apartment.service.bill;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import software.project.apartment.dto.bill.BillFilterParam;
import software.project.apartment.entity.Bill;
import software.project.apartment.enums.BillStatus;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;

/**
 * Builds a dynamic JPA Specification for filtering bills.
 */
@Component
public class BillSpecification {

    /**
     * Combines all filter criteria into a single Specification.
     */
    public Specification<Bill> build(BillFilterParam filter) {
        Specification<Bill> spec = Specification.unrestricted();

        if (filter.getStatus() != null) {
            spec = spec.and(hasCalculatedStatus(filter.getStatus()));
        }

        if (filter.getTime() != null) {
            spec = spec.and(isForMonth(filter.getTime()));
        }

        return spec;
    }

    /**
     * Creates a specification to filter by calculated status (PAID, UNPAID, OVERDUE).
     * This is the exact logic you need.
     */
    private Specification<Bill> hasCalculatedStatus(BillStatus status) {
        return (root, query, cb) -> {

            // Deadline (e.g., the first day of the current month)
            // Any UNPAID bill with billingPeriod BEFORE this date is considered OVERDUE.
            Instant startOfCurrentMonth = YearMonth.now(ZoneOffset.UTC)
                    .atDay(1)
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant();
            return switch (status) {
                case PAID ->
                    // 1. Filter PAID bills: simply find status = PAID
                        cb.equal(root.get("status"), BillStatus.PAID);
                case UNPAID ->
                    // 2. Filter UNPAID bills: status = UNPAID AND not overdue
                    // (billingPeriod must be >= the first day of this month)
                        cb.and(
                                cb.equal(root.get("status"), BillStatus.UNPAID),
                                cb.greaterThanOrEqualTo(root.get("billingPeriod"), startOfCurrentMonth)
                        );
                case OVERDUE ->
                    // 3. Filter OVERDUE bills: status = UNPAID AND overdue
                    // (billingPeriod must be < the first day of this month)
                        cb.and(
                                cb.equal(root.get("status"), BillStatus.UNPAID),
                                cb.lessThan(root.get("billingPeriod"), startOfCurrentMonth)
                        );
            };
        };
    }

    /**
     * Creates a specification to filter by billing month (YearMonth).
     */
    private Specification<Bill> isForMonth(YearMonth month) {
        return (root, query, builder) -> {
            // "billingPeriod" (Instant) must be within the range
            // from 00:00:00 on the first day of the month
            Instant startOfMonth = month.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            // to 23:59:59 on the last day of the month
            Instant endOfMonth = month.atEndOfMonth().atTime(23, 59, 59).atZone(ZoneOffset.UTC).toInstant();

            return builder.between(root.get("billingPeriod"), startOfMonth, endOfMonth);
        };
    }
}
