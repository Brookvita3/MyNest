package software.project.apartment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import software.project.apartment.dto.ResponseObject;
import software.project.apartment.entity.PricingTier;
import software.project.apartment.enums.PricingType;
import software.project.apartment.repository.PricingTierRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "${app.version}/pricing")
public class PricingController {

    private final PricingTierRepository pricingTierRepository;

    /**
     * API lấy bảng giá điện và nước
     * GET /v1/pricing
     */
    @GetMapping
    public ResponseEntity<ResponseObject> getPricingTiers() {
        List<PricingTier> electricityTiers = pricingTierRepository
                .findByTypeOrderByTierOrderAsc(PricingType.ELECTRICITY);
        List<PricingTier> waterTiers = pricingTierRepository.findByTypeOrderByTierOrderAsc(PricingType.WATER);

        Map<String, List<PricingTier>> data = new HashMap<>();
        data.put("electricity", electricityTiers);
        data.put("water", waterTiers);

        return ResponseEntity.ok(
                ResponseObject.builder()
                        .message("Get pricing tiers successfully")
                        .data(data)
                        .build());
    }
}
