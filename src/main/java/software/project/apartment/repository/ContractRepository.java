package software.project.apartment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import software.project.apartment.entity.Contract;

import java.util.UUID;

@Repository
public interface ContractRepository extends JpaRepository<Contract, UUID> {
    boolean existsByRoom_Id(@NonNull Integer id);
}
