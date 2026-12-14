package com.coworkhub.business.service;

import com.coworkhub.presentation.dto.RoomResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AvailabilityService {
    List<RoomResponse> buscarSalasLibres(Long sedeId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                                         Integer capacidadMinima, List<Long> equipamientoIds);
}
