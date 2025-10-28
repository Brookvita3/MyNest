package software.project.apartment.service.bill;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.project.apartment.entity.PricingTier;
import software.project.apartment.enums.PricingType;
import software.project.apartment.exception.DataNotFound;
import software.project.apartment.exception.InvalidRequest;
import software.project.apartment.repository.PricingTierRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillCalculation {

    private final PricingTierRepository pricingTierRepository;

    /**
     * Validates that the charges provided by the client (frontend)
     * match the calculations performed by the server (backend)
     * based on readings and pricing tiers from the database.
     *
     * @throws InvalidRequest if any calculated charge differs between FE and BE.
     * @throws DataNotFound if pricing tiers are not configured in the database.
     */
    public void validateCalculations(BigDecimal electStart, BigDecimal electEnd, BigDecimal electCharge,
                                     BigDecimal waterStart, BigDecimal waterEnd, BigDecimal waterCharge,
                                     BigDecimal totalAmount) {

        // 1. Calculate usage amounts (difference between meter readings)
        BigDecimal electricityUsage = electEnd.subtract(electStart);
        BigDecimal waterUsage = waterEnd.subtract(waterStart);

        // 2. Retrieve pricing tiers from the database
        List<PricingTier> electricityTiers = pricingTierRepository.findByTypeOrderByTierOrderAsc(PricingType.ELECTRICITY);
        List<PricingTier> waterTiers = pricingTierRepository.findByTypeOrderByTierOrderAsc(PricingType.WATER);

        if (electricityTiers.isEmpty() || waterTiers.isEmpty()) {
            throw new DataNotFound("Pricing tiers are not configured in the database.");
        }

        // 3. Perform backend charge calculations using pricing tiers
        BigDecimal beExpectedElectricityCharge = calculateCharge(electricityUsage, electricityTiers);
        BigDecimal beExpectedWaterCharge = calculateCharge(waterUsage, waterTiers);
        BigDecimal beExpectedTotalAmount = beExpectedElectricityCharge.add(beExpectedWaterCharge);

        // 4. Round all frontend values to 2 decimal places for fair comparison
        BigDecimal feElect = electCharge.setScale(2, RoundingMode.HALF_UP);
        BigDecimal feWater = waterCharge.setScale(2, RoundingMode.HALF_UP);
        BigDecimal feTotal = totalAmount.setScale(2, RoundingMode.HALF_UP);

        // 5. Compare calculated values from FE and BE (rounded to 2 decimal places)
        if (feElect.compareTo(beExpectedElectricityCharge) != 0) {
            throw new InvalidRequest(
                    String.format("Electricity charge mismatch. FE provided: %s, BE calculated: %s",
                            feElect, beExpectedElectricityCharge));
        }
        if (feWater.compareTo(beExpectedWaterCharge) != 0) {
            throw new InvalidRequest(
                    String.format("Water charge mismatch. FE provided: %s, BE calculated: %s",
                            feWater, beExpectedWaterCharge));
        }
        if (feTotal.compareTo(beExpectedTotalAmount) != 0) {
            throw new InvalidRequest(
                    String.format("Total amount mismatch. FE provided: %s, BE calculated: %s",
                            feTotal, beExpectedTotalAmount));
        }
    }

    /**
     * Calculates a tiered (progressive) charge dynamically
     * based on the provided list of pricing tiers.
     *
     * Each tier has a usage limit and a price per unit.
     * The method distributes the total usage across tiers
     * until all usage is accounted for or tiers are exhausted.
     *
     * @param usage Total consumption (e.g., kWh or m³).
     * @param tiers Ordered list of pricing tiers (ascending by limit).
     * @return Total charge for the given usage.
     */
    public BigDecimal calculateCharge(BigDecimal usage, List<PricingTier> tiers) {
        // Return 0 if usage is zero or negative
        if (usage.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal totalCharge = BigDecimal.ZERO;
        BigDecimal lastTierLimit = BigDecimal.ZERO;
        BigDecimal remainingUsage = usage;

        // Iterate through pricing tiers
        for (PricingTier tier : tiers) {
            if (remainingUsage.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal currentTierLimit = tier.getTierLimit();
            BigDecimal tierRange = currentTierLimit.subtract(lastTierLimit);

            // Determine how much of the remaining usage falls into this tier
            BigDecimal usageInTier = remainingUsage.min(tierRange);

            // Add charge for this tier (usage × price per unit)
            totalCharge = totalCharge.add(usageInTier.multiply(tier.getPricePerUnit()));

            // Update remaining usage and previous tier limit
            remainingUsage = remainingUsage.subtract(usageInTier);
            lastTierLimit = currentTierLimit;
        }

        // Return total charge rounded to 2 decimal places
        return totalCharge.setScale(2, RoundingMode.HALF_UP);
    }
}
