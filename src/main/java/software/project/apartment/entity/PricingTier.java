package software.project.apartment.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.project.apartment.enums.PricingType;

import java.math.BigDecimal;

@Entity
@Table(name = "pricing_tiers")
@Getter
@Setter
@NoArgsConstructor
public class PricingTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @NotNull
    private PricingType type;

    @Column(name = "tier_limit", nullable = false, precision = 10, scale = 2)
    @NotNull
    private BigDecimal tierLimit;

    @Column(name = "price_per_unit", nullable = false, precision = 10, scale = 2)
    @NotNull
    private BigDecimal pricePerUnit;

    @Column(name = "tier_order", nullable = false)
    @NotNull
    private Integer tierOrder;
}
