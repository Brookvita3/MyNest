package software.project.apartment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import software.project.apartment.entity.Bill;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long>, JpaSpecificationExecutor<Bill> {

    boolean existsByRoom_IdAndBillingPeriodBetween(Integer roomId, Instant startOfMonth, Instant endOfMonth);

    Optional<Bill> findByBillingCode(String billingCode);

    @Query(value = """
                SELECT 
                    EXTRACT(MONTH FROM b.billing_period) AS month,
                    COALESCE(SUM(c.room_price), 0) AS rent,
                    COALESCE(SUM(b.electricity_charge), 0) AS electricity,
                    COALESCE(SUM(b.water_charge), 0) AS water
                FROM bills b
                JOIN contracts c ON c.room_id = b.room_id 
                    AND c.status = 'ACTIVE'
                WHERE b.billing_period >= make_date(:year, 1, 1)
                  AND b.billing_period < make_date(:year + 1, 1, 1)
                  AND b.status = 'PAID'
                GROUP BY EXTRACT(MONTH FROM b.billing_period)
                ORDER BY month
            """, nativeQuery = true)
    List<Object[]> findMonthlyRevenueDetailByYear(@Param("year") int year);
}
