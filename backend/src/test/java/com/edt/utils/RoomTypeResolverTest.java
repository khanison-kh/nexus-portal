package com.edt.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.edt.model.entity.Room.RoomType;

class RoomTypeResolverTest {

    @Test
    @DisplayName("Should return OTHER when room name is null")
    void shouldReturnOtherWhenRoomNameIsNull() {
        assertEquals(RoomType.OTHER, RoomTypeResolver.resolveRoomType(null));
    }

    @Test
    @DisplayName("Should return OTHER when room name is blank or empty")
    void shouldReturnOtherWhenRoomNameIsBlankOrEmpty() {
        assertEquals(RoomType.OTHER, RoomTypeResolver.resolveRoomType(""));
        assertEquals(RoomType.OTHER, RoomTypeResolver.resolveRoomType("   "));
    }

    @Test
    @DisplayName("Should return COMPUTER for computer room codes")
    void shouldReturnComputerForComputerRoomCodes() {
        assertEquals(RoomType.COMPUTER, RoomTypeResolver.resolveRoomType("S01"));
        assertEquals(RoomType.COMPUTER, RoomTypeResolver.resolveRoomType("S14"));
    }

    @Test
    @DisplayName("Should return STANDARD for standard room codes")
    void shouldReturnStandardForStandardRoomCodes() {
        assertEquals(RoomType.STANDARD, RoomTypeResolver.resolveRoomType("040"));
        assertEquals(RoomType.STANDARD, RoomTypeResolver.resolveRoomType("S10"));
    }

    @Test
    @DisplayName("Should return OTHER for special room codes")
    void shouldReturnOtherForSpecialRoomCodes() {
        assertEquals(RoomType.OTHER, RoomTypeResolver.resolveRoomType("Amphi1"));
        assertEquals(RoomType.OTHER, RoomTypeResolver.resolveRoomType("Amphi2"));
        assertEquals(RoomType.OTHER, RoomTypeResolver.resolveRoomType("Bibliothèque"));
    }

    @Test
    @DisplayName("Should handle case insensitivity and trimming")
    void shouldHandleCaseInsensitivityAndTrimming() {
        assertEquals(RoomType.COMPUTER, RoomTypeResolver.resolveRoomType("s01"));
        assertEquals(RoomType.COMPUTER, RoomTypeResolver.resolveRoomType("  S16  "));
        assertEquals(RoomType.STANDARD, RoomTypeResolver.resolveRoomType("s10"));
    }

    @Test
    @DisplayName("Should extract first 3 characters from longer room names")
    void shouldExtractFirstThreeCharacters() {
        assertEquals(RoomType.COMPUTER, RoomTypeResolver.resolveRoomType("S18 - TP Réseau"));
        assertEquals(RoomType.OTHER, RoomTypeResolver.resolveRoomType("S04 - Petite salle de réunion"));
    }

    @Test
    @DisplayName("Should return null for unknown room codes")
    void shouldReturnNullForUnknownRoomCodes() {
        assertNull(RoomTypeResolver.resolveRoomType("XYZ"));
        assertNull(RoomTypeResolver.resolveRoomType("999"));
    }
}
