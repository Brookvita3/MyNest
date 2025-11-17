package software.project.apartment.dto.asset;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.project.apartment.enums.AssetStatus;
import software.project.apartment.enums.AssetType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateAssetRequest {
    private String assetName;
    private AssetType assetType;
    private Instant commissioningDate;
    private Instant lastMaintenanceDate;
    private AssetStatus status;
    private Integer roomId;
    private Boolean isCommonAsset;
}
