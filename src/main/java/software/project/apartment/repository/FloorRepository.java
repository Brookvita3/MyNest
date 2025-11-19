package software.project.apartment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import software.project.apartment.entity.Floor;

@Repository
public interface FloorRepository extends JpaRepository<Floor, Integer> {
}
