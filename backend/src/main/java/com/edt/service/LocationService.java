package com.edt.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.edt.dto.RoomDto;
import com.edt.repository.RoomRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final RoomRepository roomRepository;

    public List<RoomDto> getAllLocations() {
        return roomRepository.findAll().stream()
            .map(room -> new RoomDto(room.getId(), room.getName(), room.getType() != null ? room.getType().name() : "OTHER"))
            .toList();
    }
}
