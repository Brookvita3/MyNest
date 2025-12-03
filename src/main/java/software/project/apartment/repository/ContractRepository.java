package software.project.apartment.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import software.project.apartment.entity.Contract;
import software.project.apartment.enums.ContractStatus;

@Repository
public interface ContractRepository extends JpaRepository<Contract, UUID> {
    boolean existsByRoom_Id(@NonNull Integer id);

    @Query("SELECT c FROM Contract c WHERE c.room.id IN :roomIds AND c.endDate > CURRENT_TIMESTAMP")
    List<Contract> findActiveContractsByRoomIds(List<Integer> roomIds);

    @Query("SELECT c FROM Contract c WHERE c.user.id = :userId AND c.endDate > CURRENT_TIMESTAMP")
    List<Contract> findActiveContractsByUserId(UUID userId);

    List<Contract> findByStatus(ContractStatus status);

    List<Contract> findByLesseeCitizenId(String citizenId);

    // Lấy hợp đồng ACTIVE theo roomId
    @Query("SELECT c FROM Contract c WHERE c.room.id = :roomId AND c.status = 'ACTIVE'")
    java.util.Optional<Contract> findActiveContractByRoomId(Integer roomId);

    // Lấy hợp đồng PENDING theo roomId (cho phòng đang chờ duyệt)
    @Query("SELECT c FROM Contract c WHERE c.room.id = :roomId AND c.status = 'PENDING'")
    java.util.Optional<Contract> findPendingContractByRoomId(Integer roomId);

    // Lấy hợp đồng ACTIVE hoặc PENDING theo roomId
    @Query("SELECT c FROM Contract c WHERE c.room.id = :roomId AND c.status IN ('ACTIVE', 'PENDING')")
    java.util.Optional<Contract> findActiveOrPendingContractByRoomId(Integer roomId);
}
