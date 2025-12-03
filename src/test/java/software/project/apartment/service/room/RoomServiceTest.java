package software.project.apartment.service.room;

import java.lang.reflect.Method;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import static org.mockito.ArgumentMatchers.anyInt;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import software.project.apartment.dto.room.RoomFilterParam;
import software.project.apartment.dto.room.RoomWithRenterDTO;
import software.project.apartment.entity.Contract;
import software.project.apartment.entity.Floor;
import software.project.apartment.entity.Room;
import software.project.apartment.entity.User;
import software.project.apartment.enums.RoomStatus;
import software.project.apartment.enums.RoomType;
import software.project.apartment.exception.DataNotFound;
import software.project.apartment.exception.InvalidRequest;
import software.project.apartment.repository.ContractRepository;
import software.project.apartment.repository.FloorRepository;
import software.project.apartment.repository.RoomRepository;

@ExtendWith(MockitoExtension.class)
public class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ContractRepository contractRepository;

    @Mock
    private FloorRepository floorRepository;

    @InjectMocks
    private RoomService roomService;

    private Room mockRoom;
    private Contract mockContract;
    private Floor mockFloor;

    @BeforeEach
    void setUp() {
        mockFloor = Floor.builder()
                .id(1)
                .floorName("Tầng 1")
                .build();

        mockContract = Contract.builder()
                .endDate(LocalDate.now().plusDays(1))
                .user(null)  // Assume no renter for this test
                .build();

        mockRoom = Room.builder()
                .id(101)
                .floor(mockFloor)
                .area(25)
                .status(RoomStatus.AVAILABLE)
                .type(RoomType.STANDARD)
                .price(1000)
                .build();

        mockRoom.getContracts().add(mockContract);
        mockContract.setRoom(mockRoom);
    }

    @DisplayName("Get rooms with filter - status filter")
    @Test
    void getRoomsWithFilter_statusFilter_shouldReturnFilteredRooms() {
        RoomFilterParam filter = RoomFilterParam.builder()
                .status(RoomStatus.AVAILABLE)
                .build();

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(Collections.singletonList(mockRoom));

        List<RoomWithRenterDTO> result = roomService.getRoomsWithFilter(filter);

        assertEquals(1, result.size());
        assertEquals(RoomStatus.AVAILABLE, result.getFirst().getStatus());
        verify(roomRepository, times(1)).findAll(ArgumentMatchers.<Specification<Room>>any());
    }

    @DisplayName("Get rooms with filter - price range filter")
    @Test
    void getRoomsWithFilter_priceRangeFilter_shouldReturnFilteredRooms() {
        RoomFilterParam filter = RoomFilterParam.builder()
                .minPrice(500)
                .maxPrice(1500)
                .build();

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(Collections.singletonList(mockRoom));

        List<RoomWithRenterDTO> result = roomService.getRoomsWithFilter(filter);

        assertEquals(1, result.size());
        assertTrue(result.getFirst().getPrice() >= 500 && result.getFirst().getPrice() <= 1500);
        verify(roomRepository, times(1)).findAll(ArgumentMatchers.<Specification<Room>>any());
    }

    @DisplayName("Get rooms with filter - no matching rooms")
    @Test
    void getRoomsWithFilter_noMatchingRooms_shouldReturnEmptyList() {
        RoomFilterParam filter = RoomFilterParam.builder()
                .status(RoomStatus.OCCUPIED)
                .build();

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(List.of());

        List<RoomWithRenterDTO> result = roomService.getRoomsWithFilter(filter);

        assertEquals(0, result.size());
        verify(roomRepository, times(1)).findAll(ArgumentMatchers.<Specification<Room>>any());
    }

    @DisplayName("Get rooms with filter - contract endDate in range")
    @Test
    void getRoomsWithFilter_contractEndDateInRange_shouldReturnMatchingRooms() {
        LocalDate contractEndDate = LocalDate.now();
        Instant fromDate = contractEndDate.minusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toDate = contractEndDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        Floor testFloor = Floor.builder()
                .id(2)
                .floorName("Tầng 2")
                .build();

        Contract testContract = Contract.builder()
                .endDate(contractEndDate)
                .user(User.builder()
                        .firstName("John")
                        .lastName("Doe")
                        .build())
                .build();

        Room testRoom = Room.builder()
                .id(1)
                .floor(testFloor)
                .area(30)
                .status(RoomStatus.OCCUPIED)
                .type(RoomType.STANDARD)
                .price(1000)
                .build();

        testRoom.getContracts().add(testContract);
        testContract.setRoom(testRoom);

        RoomFilterParam filter = RoomFilterParam.builder()
                .fromDate(fromDate)
                .toDate(toDate)
                .build();

        when(contractRepository.findActiveOrPendingContractByRoomId(testRoom.getId()))
                .thenReturn(Optional.of(testContract));

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(Collections.singletonList(testRoom));

        List<RoomWithRenterDTO> result = roomService.getRoomsWithFilter(filter);

        assertEquals(1, result.size());
        assertNotNull(result.getFirst().getDateExp());
        LocalDate resultDate = result.getFirst().getDateExp();
        LocalDate fromDateLocal = LocalDate.ofInstant(fromDate, ZoneOffset.UTC);
        LocalDate toDateLocal = LocalDate.ofInstant(toDate, ZoneOffset.UTC);
        assertTrue(resultDate.isAfter(fromDateLocal));
        assertTrue(resultDate.isBefore(toDateLocal));

        verify(roomRepository, times(1)).findAll(ArgumentMatchers.<Specification<Room>>any());
    }


    @DisplayName("Map room to RoomWithRenterDTO")
    @Test
    void mapToRoomWithRenterDTO_shouldReturnCorrectDTO() throws Exception {
        Method method = RoomService.class.getDeclaredMethod("mapToRoomWithRenterDTO", Room.class);
        method.setAccessible(true);

        RoomWithRenterDTO dto = (RoomWithRenterDTO) method.invoke(roomService, mockRoom);

        assertNotNull(dto);
        assertEquals(mockRoom.getId(), dto.getId());
        assertEquals(mockRoom.getPrice(), dto.getPrice());
        assertNull(dto.getRenterFullName());  // No renter in the contract
    }

    @DisplayName("Get rooms with filter - multiple filters")
    @Test
    void getRoomsWithFilter_multipleFilters_shouldReturnFilteredRooms() {
        RoomFilterParam filter = RoomFilterParam.builder()
                .status(RoomStatus.AVAILABLE)
                .minArea(20)
                .maxArea(1500)
                .build();

        Floor floor3 = Floor.builder()
                .id(3)
                .floorName("Tầng 3")
                .build();

        Room mockRoom2 = Room.builder()
                .id(202)
                .floor(floor3)
                .area(30)
                .status(RoomStatus.AVAILABLE)
                .type(RoomType.DELUXE)
                .price(1200)
                .build();

        mockRoom2.getContracts().add(mockContract);

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(List.of(mockRoom, mockRoom2));

        List<RoomWithRenterDTO> result = roomService.getRoomsWithFilter(filter);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(room -> room.getArea() >= 20.0 && room.getPrice() <= 1500.0));
    }

    @DisplayName("Delete room success when room exists, status AVAILABLE and no contract")
    @Test
    void deleteRoom_success() {
        Integer roomId = 1;
        Room room = Room.builder()
                .id(roomId)
                .status(RoomStatus.AVAILABLE)
                .build();

        when(roomRepository.findById(roomId)).thenReturn(Optional.of(room));
        when(contractRepository.existsByRoom_Id(roomId)).thenReturn(false);
        doNothing().when(roomRepository).deleteById(roomId);

        Room deletedRoom = roomService.deleteRoom(roomId);

        assertNotNull(deletedRoom);
        assertEquals(roomId, deletedRoom.getId());
        verify(roomRepository).deleteById(roomId);
    }

    @DisplayName("Delete room throws DataNotFound if room not found")
    @Test
    void deleteRoom_roomNotFound_throwsDataNotFound() {
        Integer roomId = 2;

        when(roomRepository.findById(roomId)).thenReturn(Optional.empty());

        DataNotFound ex = assertThrows(DataNotFound.class, () -> roomService.deleteRoom(roomId));
        assertEquals("room not found with roomId: " + roomId, ex.getMessage());

        verify(roomRepository, never()).deleteById(anyInt());
    }

    @DisplayName("Delete room throws InvalidRequest if room status is not AVAILABLE")
    @Test
    void deleteRoom_statusNotAvailable_throwsInvalidRequest() {
        Integer roomId = 3;
        Room room = Room.builder()
                .id(roomId)
                .status(RoomStatus.OCCUPIED)  // Not AVAILABLE
                .build();

        when(roomRepository.findById(roomId)).thenReturn(Optional.of(room));

        InvalidRequest ex = assertThrows(InvalidRequest.class, () -> roomService.deleteRoom(roomId));
        assertEquals("room is not ready for delete", ex.getMessage());

        verify(roomRepository, never()).deleteById(anyInt());
    }

    @DisplayName("Delete room throws InvalidRequest if contract exists for the room")
    @Test
    void deleteRoom_contractExists_throwsInvalidRequest() {
        Integer roomId = 4;
        Room room = Room.builder()
                .id(roomId)
                .status(RoomStatus.AVAILABLE)
                .build();

        when(roomRepository.findById(roomId)).thenReturn(Optional.of(room));
        when(contractRepository.existsByRoom_Id(roomId)).thenReturn(true);

        InvalidRequest ex = assertThrows(InvalidRequest.class, () -> roomService.deleteRoom(roomId));
        assertEquals("room is not ready for delete", ex.getMessage());

        verify(roomRepository, never()).deleteById(anyInt());
    }
}
