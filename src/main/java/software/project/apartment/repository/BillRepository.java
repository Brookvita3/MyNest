package software.project.apartment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import software.project.apartment.entity.Bill;

import java.time.Instant;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long>, JpaSpecificationExecutor<Bill> {

    boolean existsByRoom_IdAndBillingPeriodBetween(Integer roomId, Instant startOfMonth, Instant endOfMonth);

    Optional<Bill> findByBillingCode(String billingCode);
}


