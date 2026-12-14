package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.entity.RoomType;

import java.math.BigDecimal;
import java.util.List;

public record RoomResponse(Long id, String name, RoomType type, Integer capacity, BigDecimal hourlyRate,
                           boolean active, Long locationId, List<Long> equipmentIds, List<String> equipmentNames) {

    public static RoomResponse from(Room room) {
        List<Long> ids = room.getEquipment().stream().map(e -> e.getId()).toList();
        List<String> names = room.getEquipment().stream().map(e -> e.getName()).toList();
        return new RoomResponse(room.getId(), room.getName(), room.getType(), room.getCapacity(),
                room.getHourlyRate(), room.isActive(), room.getLocation().getId(), ids, names);
    }
}
