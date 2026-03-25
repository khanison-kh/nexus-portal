package com.edt.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.edt.dto.RoomDto;
import com.edt.model.entity.Room.Room;
import com.edt.model.entity.Room.RoomType;
import com.edt.repository.RoomRepository;

class RoomServiceTest {

    private final RoomRepository roomRepository = mock(RoomRepository.class);

    private final RoomService service = new RoomService(roomRepository);

    @Test
    @DisplayName("Should return used timetable rooms sorted by name")
    void shouldReturnUsedTimetableRoomsSortedByName() {
        Room roomB = new Room();
        roomB.setId(2L);
        roomB.setName("B201");
        roomB.setType(RoomType.STANDARD);

        Room roomA = new Room();
        roomA.setId(1L);
        roomA.setName("A101");
        roomA.setType(RoomType.COMPUTER);

        when(roomRepository.findAll()).thenReturn(List.of(roomB, roomA));

        List<RoomDto> rooms = service.getRoomsUsedInTimetable();

        assertEquals(2, rooms.size());
        assertEquals("A101", rooms.get(0).name());
        assertEquals("COMPUTER", rooms.get(0).type());
        assertEquals("B201", rooms.get(1).name());
    }
}
