package com.edt.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.edt.dto.RoomDto;
import com.edt.repository.RoomRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    public List<RoomDto> getAllRooms() {
        return roomRepository.findAll().stream()
            .map(this::toDto)
            .toList();
    }

    public List<RoomDto> getRoomsUsedInTimetable() {
        return roomRepository.findAll().stream()
            .sorted(Comparator.comparing(
                room -> room.getName() != null ? room.getName() : "",
                String.CASE_INSENSITIVE_ORDER
            ))
            .map(this::toDto)
            .toList();
    }

    private RoomDto toDto(com.edt.model.entity.Room.Room room) {
        return new RoomDto(
            room.getId(),
            room.getName(),
            room.getType() != null ? room.getType().name() : "OTHER"
        );
    }
}
