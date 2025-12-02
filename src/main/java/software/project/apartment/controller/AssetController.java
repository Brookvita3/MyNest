package software.project.apartment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.ResponseObject;
import software.project.apartment.dto.asset.AssetDTO;
import software.project.apartment.dto.asset.CreateAssetRequest;
import software.project.apartment.dto.asset.UpdateAssetRequest;
import software.project.apartment.service.asset.AssetService;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "${app.version}/landlord/dashboard/assets")
public class AssetController {
    private final AssetService assetService;

    @GetMapping
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> getAllAssets() {
        List<AssetDTO> assets = assetService.getAllAssets();
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Get all assets successfully")
                        .data(assets)
                        .build());
    }

        @GetMapping("/room/{roomId}")
        public ResponseEntity<ResponseObject> getAssetsByRoom(@PathVariable Integer roomId) {
                List<AssetDTO> assets = assetService.getAssetsByRoomId(roomId);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(ResponseObject.builder()
                                                .message("Get assets for room successfully")
                                                .data(assets)
                                                .build());
        }

    @GetMapping("/{assetCode}")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> getAssetById(@PathVariable String assetCode) {
        AssetDTO asset = assetService.getAssetById(assetCode);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Get asset successfully")
                        .data(asset)
                        .build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> createAsset(@RequestBody CreateAssetRequest request) {
        AssetDTO createdAsset = assetService.createAsset(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseObject.builder()
                        .message("Create asset successfully")
                        .data(createdAsset)
                        .build());
    }

    @PutMapping("/{assetCode}")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> updateAsset(
            @PathVariable String assetCode,
            @RequestBody UpdateAssetRequest request) {
        AssetDTO updatedAsset = assetService.updateAsset(assetCode, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Update asset successfully")
                        .data(updatedAsset)
                        .build());
    }

    @DeleteMapping("/{assetCode}")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> deleteAsset(@PathVariable String assetCode) {
        assetService.deleteAsset(assetCode);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Delete asset successfully")
                        .build());
    }

    
}
