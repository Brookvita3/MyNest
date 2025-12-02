package software.project.apartment.service.asset;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.asset.AssetDTO;
import software.project.apartment.dto.asset.CreateAssetRequest;
import software.project.apartment.dto.asset.UpdateAssetRequest;
import software.project.apartment.entity.Asset;
import software.project.apartment.entity.Room;
import software.project.apartment.exception.DataNotFound;
import software.project.apartment.exception.InvalidRequest;
import software.project.apartment.repository.AssetRepository;
import software.project.apartment.repository.RoomRepository;

@Service
@RequiredArgsConstructor
public class AssetService {
    private final AssetRepository assetRepository;
    private final RoomRepository roomRepository;

    public List<AssetDTO> getAllAssets() {
        return assetRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AssetDTO> getAssetsByRoomId(Integer roomId) {
        if (roomId == null) {
            throw new InvalidRequest("Room id is required");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new DataNotFound("Room not found with id: " + roomId));

        return assetRepository.findByRoom_Id(room.getId()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AssetDTO getAssetById(String assetCode) {
        Asset asset = assetRepository.findById(assetCode)
                .orElseThrow(() -> new DataNotFound("Asset not found with code: " + assetCode));
        return convertToDTO(asset);
    }

    @Transactional
    public AssetDTO createAsset(CreateAssetRequest request) {
        // Kiểm tra trùng mã tài sản
        if (assetRepository.existsById(request.getAssetCode())) {
            throw new InvalidRequest(
                    "Mã tài sản \"" + request.getAssetCode() + "\" đã tồn tại. Vui lòng nhập mã khác.");
        }

        // Determine if asset is common (no room assigned)
        boolean isCommonAsset = request.getRoomId() == null;

        Asset asset = Asset.builder()
                .assetCode(request.getAssetCode()) // Dùng mã tài sản người dùng nhập
                .assetName(request.getAssetName())
                .assetType(request.getAssetType())
                .commissioningDate(request.getCommissioningDate())
                .lastMaintenanceDate(request.getLastMaintenanceDate())
                .status(request.getStatus())
                .isCommonAsset(isCommonAsset)
                .build();

        if (request.getRoomId() != null) {
            Room room = roomRepository.findById(request.getRoomId())
                    .orElseThrow(() -> new DataNotFound("Room not found with id: " + request.getRoomId()));
            asset.setRoom(room);
        }

        Asset savedAsset = assetRepository.save(asset);
        return convertToDTO(savedAsset);
    }

    @Transactional
    public AssetDTO updateAsset(String assetCode, UpdateAssetRequest request) {
        Asset asset = assetRepository.findById(assetCode)
                .orElseThrow(() -> new DataNotFound("Asset not found with code: " + assetCode));

        if (request.getAssetName() != null) {
            asset.setAssetName(request.getAssetName());
        }
        if (request.getAssetType() != null) {
            asset.setAssetType(request.getAssetType());
        }
        if (request.getCommissioningDate() != null) {
            asset.setCommissioningDate(request.getCommissioningDate());
        }
        if (request.getLastMaintenanceDate() != null) {
            asset.setLastMaintenanceDate(request.getLastMaintenanceDate());
        }
        if (request.getStatus() != null) {
            asset.setStatus(request.getStatus());
        }
        if (request.getRoomId() != null) {
            Room room = roomRepository.findById(request.getRoomId())
                    .orElseThrow(() -> new DataNotFound("Room not found with id: " + request.getRoomId()));
            asset.setRoom(room);
            asset.setIsCommonAsset(false);
        } else {
            asset.setRoom(null);
            asset.setIsCommonAsset(true);
        }

        Asset updatedAsset = assetRepository.save(asset);
        return convertToDTO(updatedAsset);
    }

    @Transactional
    public void deleteAsset(String assetCode) {
        Asset asset = assetRepository.findById(assetCode)
                .orElseThrow(() -> new DataNotFound("Asset not found with code: " + assetCode));

        // BA không yêu cầu check room, cho phép xóa tài sản dù có gắn phòng
        assetRepository.delete(asset);
    }

    private AssetDTO convertToDTO(Asset asset) {
        return AssetDTO.builder()
                .assetCode(asset.getAssetCode())
                .assetName(asset.getAssetName())
                .assetType(asset.getAssetType())
                .commissioningDate(asset.getCommissioningDate())
                .lastMaintenanceDate(asset.getLastMaintenanceDate())
                .status(asset.getStatus())
                .roomId(asset.getRoom() != null ? asset.getRoom().getId() : null)
                .build();
    }
}
