package com.edt.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.edt.dto.RoomDto;
import com.edt.repository.RoomRepository;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public List<RoomDto> getAllRooms() {
        return roomRepository.findAll().stream()
            .map(room -> new RoomDto(room.getId(), room.getName(), room.getType() != null ? room.getType().name() : "OTHER"))
            .toList();
    }
}
