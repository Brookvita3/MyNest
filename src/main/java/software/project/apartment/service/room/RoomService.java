package software.project.apartment.service.room;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.room.RoomDetailsDTO;
import software.project.apartment.dto.room.RoomFilterParam;
import software.project.apartment.dto.room.RoomWithRenterDTO;
import software.project.apartment.entity.Contract;
import software.project.apartment.entity.Floor;
import software.project.apartment.entity.Room;
import software.project.apartment.enums.RoomStatus;
import software.project.apartment.exception.DataNotFound;
import software.project.apartment.exception.InvalidRequest;
import software.project.apartment.repository.ContractRepository;
import software.project.apartment.repository.FloorRepository;
import software.project.apartment.repository.RoomRepository;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository roomRepository;
    private final ContractRepository contractRepository;
    private final FloorRepository floorRepository;

    public List<RoomWithRenterDTO> getRoomsWithFilter(RoomFilterParam filter) {
        Specification<Room> spec = Specification.unrestricted();

        if (filter.getRoomId() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("id"), filter.getRoomId()));
        }

        if (filter.getStatus() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), filter.getStatus()));
        }

        if (filter.getMinArea() != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("area"), filter.getMinArea()));
        }

        if (filter.getMaxArea() != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("area"), filter.getMaxArea()));
        }

        if (filter.getType() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("type"), filter.getType()));
        }

        if (filter.getMinPrice() != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
        }

        if (filter.getMaxPrice() != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
        }

        if (filter.getFromDate() != null || filter.getToDate() != null) {
            spec = spec.and((root, query, cb) -> {
                query.distinct(true);
                Join<Room, Contract> contract = root.join("contracts", JoinType.LEFT);
                List<Predicate> predicates = new ArrayList<>();

                if (filter.getFromDate() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(contract.get("endDate"), filter.getFromDate()));
                }

                if (filter.getToDate() != null) {
                    predicates.add(cb.lessThanOrEqualTo(contract.get("endDate"), filter.getToDate()));
                }

                return cb.and(predicates.toArray(new Predicate[0]));
            });
        }

        List<Room> rooms = roomRepository.findAll(spec);

        return rooms.stream()
                .map(this::mapToRoomWithRenterDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public RoomDetailsDTO deleteRoom(Integer roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new DataNotFound("room not found with roomId: " + roomId));

        if (room.getStatus() != RoomStatus.AVAILABLE || contractRepository.existsByRoom_Id(roomId)) {
            throw new InvalidRequest("room is not ready for delete");
        }

        // Map to DTO before deleting to avoid LazyInitializationException
        RoomDetailsDTO deletedRoom = RoomDetailsDTO.builder()
                .id(room.getId())
                .floorId(room.getFloor() != null ? room.getFloor().getId() : null)
                .area(room.getArea())
                .status(room.getStatus())
                .type(room.getType())
                .price(room.getPrice())
                .build();

        roomRepository.deleteById(roomId);

        return deletedRoom;
    }


    private RoomWithRenterDTO mapToRoomWithRenterDTO(Room room) {
        var contract = getRepresentativeContract(room);
        String renterFullName = null;
        LocalDate dateExp = null;
        if (contract != null) {
            var user = contract.getUser();
            if (user != null) {
                renterFullName = user.getFirstName() + " " + user.getLastName();
            }
            dateExp = contract.getEndDate();
        }

        return RoomWithRenterDTO.builder()
                .id(room.getId())
                .floorId(room.getFloor() != null ? room.getFloor().getId() : null)
                .area(room.getArea())
                .status(room.getStatus())
                .type(room.getType())
                .price(room.getPrice())
                .dateExp(dateExp)
                .renterFullName(renterFullName)
                .build();
    }

    public RoomDetailsDTO getRoomDetailById(Integer id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new DataNotFound("Room not found with id: " + id));

        Contract contract = getRepresentativeContract(room);

        return RoomDetailsDTO.builder()
                        .id(room.getId())
                        .floorId(room.getFloor() != null ? room.getFloor().getId() : null)
                        .area(room.getArea())
                        .status(room.getStatus())
                        .type(room.getType())
                        .price(room.getPrice())
                        .contractId(contract != null ? contract.getId().toString() : null)
                        .build();
    }

    public RoomDetailsDTO createNewRoom(RoomDetailsDTO roomDetailsDTO) {
        // Validate if the room with the same ID already exists
        if (roomDetailsDTO.getId() != null && roomRepository.existsById(roomDetailsDTO.getId())) {
            throw new InvalidRequest("Room with ID " + roomDetailsDTO.getId() + " already exists.");
        }

        // validate price
        if (roomDetailsDTO.getPrice() <= 0) {
            throw new InvalidRequest("Price must be a positive value.");
        }

        // validate area
        if (roomDetailsDTO.getArea() <= 0) {
            throw new InvalidRequest("Area must be a positive value.");
        }

        // Fetch Floor entity by floorId
        Floor floor = null;
        if (roomDetailsDTO.getFloorId() != null) {
            floor = floorRepository.findById(roomDetailsDTO.getFloorId())
                    .orElseThrow(() -> new DataNotFound("Floor not found with id: " + roomDetailsDTO.getFloorId()));
        }

        Room room = Room.builder()
                .id(roomDetailsDTO.getId())
                .floor(floor)
                .area(roomDetailsDTO.getArea())
                .status(roomDetailsDTO.getStatus())
                .type(roomDetailsDTO.getType())
                .price(roomDetailsDTO.getPrice())
                .images(roomDetailsDTO.getImages())
                .description(roomDetailsDTO.getDescription())
                .build();

        Room savedRoom = roomRepository.save(room);

        return RoomDetailsDTO.builder()
                .id(savedRoom.getId())
                .floorId(savedRoom.getFloor() != null ? savedRoom.getFloor().getId() : null)
                .area(savedRoom.getArea())
                .status(savedRoom.getStatus())
                .type(savedRoom.getType())
                .price(savedRoom.getPrice())
                .build();
    }

    public RoomDetailsDTO editRoom(Integer id, RoomDetailsDTO roomDetailsDTO) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new DataNotFound("Room not found with id: " + id));

        // Fetch Floor entity by floorId if provided
        if (roomDetailsDTO.getFloorId() != null) {
            Floor floor = floorRepository.findById(roomDetailsDTO.getFloorId())
                    .orElseThrow(() -> new DataNotFound("Floor not found with id: " + roomDetailsDTO.getFloorId()));
            room.setFloor(floor);
        }

        room.setArea(roomDetailsDTO.getArea());
        room.setStatus(roomDetailsDTO.getStatus());
        room.setType(roomDetailsDTO.getType());
        room.setPrice(roomDetailsDTO.getPrice());
        room.setImages(roomDetailsDTO.getImages());
        room.setDescription(roomDetailsDTO.getDescription());

        Room updatedRoom = roomRepository.save(room);

        return RoomDetailsDTO.builder()
                .id(updatedRoom.getId())
                .floorId(updatedRoom.getFloor() != null ? updatedRoom.getFloor().getId() : null)
                .area(updatedRoom.getArea())
                .status(updatedRoom.getStatus())
                .type(updatedRoom.getType())
                .price(updatedRoom.getPrice())
                .images(updatedRoom.getImages())
                .description(updatedRoom.getDescription())
                .build();
    }

    private Contract getRepresentativeContract(Room room) {
        var contractOptional = contractRepository.findActiveOrPendingContractByRoomId(room.getId());
        return contractOptional != null ? contractOptional.orElse(null) : null;
    }
}

