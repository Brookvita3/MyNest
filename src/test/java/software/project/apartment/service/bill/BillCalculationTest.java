package software.project.apartment.service.bill;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.project.apartment.entity.PricingTier;
import software.project.apartment.enums.PricingType;
import software.project.apartment.exception.DataNotFound;
import software.project.apartment.exception.InvalidRequest;
import software.project.apartment.repository.PricingTierRepository;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillCalculationTest {

    @Mock
    private PricingTierRepository pricingTierRepository;

    @InjectMocks
    private BillCalculation calculation;

    private List<PricingTier> mockWaterTiers;
    private List<PricingTier> mockElectricityTiers;

    @BeforeEach
    void setUp() {
        // --- Create sample WATER tier data ---
        PricingTier waterTier1 = new PricingTier();
        waterTier1.setTierLimit(new BigDecimal("24"));
        waterTier1.setPricePerUnit(new BigDecimal("5485"));
        waterTier1.setTierOrder(1);

        PricingTier waterTier2 = new PricingTier();
        waterTier2.setTierLimit(new BigDecimal("36"));
        waterTier2.setPricePerUnit(new BigDecimal("10557"));
        waterTier2.setTierOrder(2);

        PricingTier waterTier3 = new PricingTier();
        waterTier3.setTierLimit(new BigDecimal("999999"));
        waterTier3.setPricePerUnit(new BigDecimal("15000"));
        waterTier3.setTierOrder(3);

        mockWaterTiers = Arrays.asList(waterTier1, waterTier2, waterTier3);

        // --- Create sample ELECTRICITY tier data ---
        PricingTier electTier1 = new PricingTier();
        electTier1.setTierLimit(new BigDecimal("50"));
        electTier1.setPricePerUnit(new BigDecimal("1806"));
        electTier1.setTierOrder(1);

        PricingTier electTier2 = new PricingTier();
        electTier2.setTierLimit(new BigDecimal("100"));
        electTier2.setPricePerUnit(new BigDecimal("1866"));
        electTier2.setTierOrder(2);

        PricingTier electTier3 = new PricingTier();
        electTier3.setTierLimit(new BigDecimal("999999"));
        electTier3.setPricePerUnit(new BigDecimal("2167"));
        electTier3.setTierOrder(3);

        mockElectricityTiers = Arrays.asList(electTier1, electTier2, electTier3);
    }

    @Test
    @DisplayName("Validate success — FE and BE match (Electricity Tier 2)")
    void testValidateCalculations_Success() {
        // 1. Mock repository to return tier data
        when(pricingTierRepository.findByTypeOrderByTierOrderAsc(PricingType.ELECTRICITY))
                .thenReturn(mockElectricityTiers);
        when(pricingTierRepository.findByTypeOrderByTierOrderAsc(PricingType.WATER))
                .thenReturn(mockWaterTiers);

        // 2. Electricity usage: 150 kWh (from 100 → 250)
        // Expected BE charge = (50×1806) + (50×1866) + (50×2167) = 291950.00
        BigDecimal electStart = new BigDecimal("100.0");
        BigDecimal electEnd = new BigDecimal("250.0");
        BigDecimal feElectCharge = new BigDecimal("291950.00");

        // 3. Water usage: 30 m³ (from 50 → 80)
        // Expected BE charge = (24×5485) + (6×10557) = 194982.00
        BigDecimal waterStart = new BigDecimal("50.0");
        BigDecimal waterEnd = new BigDecimal("80.0");
        BigDecimal feWaterCharge = new BigDecimal("194982.00");

        // 4. Total expected charge
        BigDecimal feTotalAmount = new BigDecimal("486932.00"); // 291950.00 + 194982.00

        // 5. Execute and verify that no exception is thrown
        assertDoesNotThrow(() ->
                calculation.validateCalculations(
                        electStart, electEnd, feElectCharge,
                        waterStart, waterEnd, feWaterCharge,
                        feTotalAmount
                )
        );
    }

    @Test
    @DisplayName("Validate failure — FE electricity charge mismatch")
    void testValidateCalculations_Fail_ElectricityMismatch() {
        // 1. Mock repository
        when(pricingTierRepository.findByTypeOrderByTierOrderAsc(PricingType.ELECTRICITY))
                .thenReturn(mockElectricityTiers);
        when(pricingTierRepository.findByTypeOrderByTierOrderAsc(PricingType.WATER))
                .thenReturn(mockWaterTiers);

        // 2. Input data
        BigDecimal elecStart = new BigDecimal("100.0");
        BigDecimal elecEnd = new BigDecimal("250.0");
        BigDecimal feElecCharge = new BigDecimal("291950.01"); // Slight mismatch (off by 0.01)

        BigDecimal waterStart = new BigDecimal("50.0");
        BigDecimal waterEnd = new BigDecimal("80.0");
        BigDecimal feWaterCharge = new BigDecimal("194982.00"); // Correct

        BigDecimal feTotalAmount = new BigDecimal("486932.01");

        // 3. Expect an exception because FE and BE do not match
        Exception exception = assertThrows(InvalidRequest.class, () ->
                calculation.validateCalculations(
                        elecStart, elecEnd, feElecCharge,
                        waterStart, waterEnd, feWaterCharge,
                        feTotalAmount
                )
        );

        assertTrue(exception.getMessage().contains("Electricity charge mismatch"));
    }

    @Test
    @DisplayName("Validate failure — Pricing tiers not configured")
    void testValidateCalculations_Fail_NoTiersConfigured() {
        // 1. Mock repository to return empty tier lists
        when(pricingTierRepository.findByTypeOrderByTierOrderAsc(PricingType.ELECTRICITY))
                .thenReturn(Collections.emptyList());
        // (No need to mock water — validation will fail early due to missing electricity tiers)

        // 2. Execute and expect an exception
        Exception exception = assertThrows(DataNotFound.class, () ->
                calculation.validateCalculations(
                        BigDecimal.ONE, BigDecimal.TEN, BigDecimal.ONE,
                        BigDecimal.ONE, BigDecimal.TEN, BigDecimal.ONE,
                        BigDecimal.TEN
                )
        );

        assertTrue(exception.getMessage().contains("Pricing tiers are not configured"));
    }
}
