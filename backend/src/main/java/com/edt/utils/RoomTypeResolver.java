package com.edt.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.edt.model.entity.Room.RoomType;

public final class RoomTypeResolver {

        private static final Set<String> COMPUTER_ROOM = Set.of("S01", "S03", "S13", "S14", "S16", "S17", "S18", "S22", "S23", "S24", "S26", "S27");
        private static final Set<String> STANDARD_ROOM = Set.of("040", "S10", "S11", "S12", "S15", "S21", "028", "026");

        // AMP = AMPHI, BIB = BIBLIOTHEQUE
        private static final Set<String> OTHER_ROOM = Set.of("AMP", "S04", "S25", "H20", "H21", "037", "BIB");

        private static final java.util.Map<String, RoomType> ROOM_TYPES;

        static {
            Map<String, RoomType> roomTypeMap = new HashMap<>();

            COMPUTER_ROOM.forEach(code -> roomTypeMap.put(code, RoomType.COMPUTER));
            STANDARD_ROOM.forEach(code -> roomTypeMap.put(code, RoomType.STANDARD));
            OTHER_ROOM.forEach(code -> roomTypeMap.put(code, RoomType.OTHER));

            ROOM_TYPES = Map.copyOf(roomTypeMap);
        }

        private RoomTypeResolver() {
            // Utility class, prevent instantiation
        }

        public static RoomType resolveRoomType(String roomName) {

            if (roomName == null || roomName.isBlank()) {
                return RoomType.OTHER;
            }

            String roomCode = roomName.trim().toUpperCase().substring(0, 3);

            RoomType type = ROOM_TYPES.get(roomCode);

            return type;

        }
}
