package software.project.apartment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import software.project.apartment.entity.PricingTier;
import software.project.apartment.enums.PricingType;

import java.util.List;

public interface PricingTierRepository extends JpaRepository<PricingTier, Long> {

    /**
     * Finds all pricing tiers for a specific type (ELECTRICITY or WATER),
     * sorted by their defined order (1, 2, 3...).
     *
     * @param type The type of pricing (ELECTRICITY or WATER).
     * @return A sorted list of pricing tiers.
     */
    List<PricingTier> findByTypeOrderByTierOrderAsc(PricingType type);
}
