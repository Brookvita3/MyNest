package software.project.apartment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import software.project.apartment.entity.Bill;

import java.time.Instant;

public interface BillRepository extends JpaRepository<Bill, Long>, JpaSpecificationExecutor<Bill> {

    /**
     * Checks if a bill already exists for a specific room within a given billing period.
     * This is used to enforce Rule 3 (No duplicate months).
     *
     * @param roomId The ID of the room.
     * @param startOfMonth The beginning of the billing month (Instant).
     * @param endOfMonth The end of the billing month (Instant).
     * @return true if a bill exists, false otherwise.
     */
    boolean existsByRoom_IdAndBillingPeriodBetween(Integer roomId, Instant startOfMonth, Instant endOfMonth);
}


