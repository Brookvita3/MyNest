package software.project.apartment.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import software.project.apartment.dto.room.RoomWithRenterDTO;
import software.project.apartment.entity.Contract;
import software.project.apartment.entity.Room;
import software.project.apartment.enums.RoomStatus;
import software.project.apartment.enums.RoomType;
import software.project.apartment.exception.DataNotFound;
import software.project.apartment.exception.InvalidRequest;
import software.project.apartment.repository.ContractRepository;
import software.project.apartment.repository.RoomRepository;
import software.project.apartment.service.landlord.LandlordService;
import software.project.apartment.service.landlord.RoomFilter;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LandLordServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ContractRepository contractRepository;

    @InjectMocks
    private LandlordService landlordService;

    private Room mockRoom;
    private Contract mockContract;

    @BeforeEach
    void setUp() {
        mockContract = Contract.builder()
                .endDate(Instant.now().plusMillis(1000))
                .user(null)  // Assume no renter for this test
                .build();

        mockRoom = Room.builder()
                .id(101)
                .floor(1)
                .area(25)
                .status(RoomStatus.AVAILABLE)
                .type(RoomType.STANDARD)
                .price(1000)
                .contract(mockContract)
                .build();
    }

    @DisplayName("Get rooms with filter - status filter")
    @Test
    void getRoomsWithFilter_statusFilter_shouldReturnFilteredRooms() {
        RoomFilter filter = RoomFilter.builder()
                .status(RoomStatus.AVAILABLE)
                .build();

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(Collections.singletonList(mockRoom));

        List<RoomWithRenterDTO> result = landlordService.getRoomsWithFilter(filter);

        assertEquals(1, result.size());
        assertEquals(RoomStatus.AVAILABLE, result.getFirst().getStatus());
        verify(roomRepository, times(1)).findAll(ArgumentMatchers.<Specification<Room>>any());
    }

    @DisplayName("Get rooms with filter - price range filter")
    @Test
    void getRoomsWithFilter_priceRangeFilter_shouldReturnFilteredRooms() {
        RoomFilter filter = RoomFilter.builder()
                .minPrice(500)
                .maxPrice(1500)
                .build();

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(Collections.singletonList(mockRoom));

        List<RoomWithRenterDTO> result = landlordService.getRoomsWithFilter(filter);

        assertEquals(1, result.size());
        assertTrue(result.getFirst().getPrice() >= 500 && result.getFirst().getPrice() <= 1500);
        verify(roomRepository, times(1)).findAll(ArgumentMatchers.<Specification<Room>>any());
    }

    @DisplayName("Get rooms with filter - no matching rooms")
    @Test
    void getRoomsWithFilter_noMatchingRooms_shouldReturnEmptyList() {
        RoomFilter filter = RoomFilter.builder()
                .status(RoomStatus.OCCUPIED)
                .build();

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(List.of());

        List<RoomWithRenterDTO> result = landlordService.getRoomsWithFilter(filter);

        assertEquals(0, result.size());
        verify(roomRepository, times(1)).findAll(ArgumentMatchers.<Specification<Room>>any());
    }

    @DisplayName("Get rooms with filter - dateExp filter")
    @Test
    void getRoomsWithFilter_dateExpFilter_shouldReturnRoomsWithFutureContractEndDate() {
        RoomFilter filter = RoomFilter.builder()
                .dateExp(Instant.now())
                .build();
        filter.setDateExp(Instant.now());

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(Collections.singletonList(mockRoom));

        List<RoomWithRenterDTO> result = landlordService.getRoomsWithFilter(filter);

        assertEquals(1, result.size());
        assertTrue(result.getFirst().getDateExp().isAfter(Instant.now()));
        verify(roomRepository, times(1)).findAll(ArgumentMatchers.<Specification<Room>>any());
    }

    @DisplayName("Map room to RoomWithRenterDTO")
    @Test
    void mapToRoomWithRenterDTO_shouldReturnCorrectDTO() throws Exception {
        Method method = LandlordService.class.getDeclaredMethod("mapToRoomWithRenterDTO", Room.class);
        method.setAccessible(true);

        RoomWithRenterDTO dto = (RoomWithRenterDTO) method.invoke(landlordService, mockRoom);

        assertNotNull(dto);
        assertEquals(mockRoom.getId(), dto.getId());
        assertEquals(mockRoom.getPrice(), dto.getPrice());
        assertNull(dto.getRenterFullName());  // No renter in the contract
    }

    @DisplayName("Get rooms with filter - multiple filters")
    @Test
    void getRoomsWithFilter_multipleFilters_shouldReturnFilteredRooms() {
        RoomFilter filter = RoomFilter.builder()
                .status(RoomStatus.AVAILABLE)
                .minArea(20)
                .maxArea(1500)
                .build();

        Room mockRoom2 = Room.builder()
                .id(202)
                .floor(3)
                .area(30)
                .status(RoomStatus.AVAILABLE)
                .type(RoomType.DELUXE)
                .price(1200)
                .contract(mockContract)
                .build();

        when(roomRepository.findAll(ArgumentMatchers.<Specification<Room>>any()))
                .thenReturn(List.of(mockRoom, mockRoom2));

        List<RoomWithRenterDTO> result = landlordService.getRoomsWithFilter(filter);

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

        Room deletedRoom = landlordService.deleteRoom(roomId);

        assertNotNull(deletedRoom);
        assertEquals(roomId, deletedRoom.getId());
        verify(roomRepository).deleteById(roomId);
    }

    @DisplayName("Delete room throws DataNotFound if room not found")
    @Test
    void deleteRoom_roomNotFound_throwsDataNotFound() {
        Integer roomId = 2;

        when(roomRepository.findById(roomId)).thenReturn(Optional.empty());

        DataNotFound ex = assertThrows(DataNotFound.class, () -> landlordService.deleteRoom(roomId));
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

        InvalidRequest ex = assertThrows(InvalidRequest.class, () -> landlordService.deleteRoom(roomId));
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

        InvalidRequest ex = assertThrows(InvalidRequest.class, () -> landlordService.deleteRoom(roomId));
        assertEquals("room is not ready for delete", ex.getMessage());

        verify(roomRepository, never()).deleteById(anyInt());
    }
}
