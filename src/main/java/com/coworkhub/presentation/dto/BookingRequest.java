package com.coworkhub.presentation.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.List;

public record BookingRequest(
        @NotNull(message = "El miembro es obligatorio")
        @JsonAlias("miembroId") Long memberId,
        @NotNull(message = "La sala es obligatoria")
        @JsonAlias("salaId") Long roomId,
        @NotNull(message = "La fecha/hora de inicio es obligatoria")
        @JsonAlias({"fechaHoraInicio", "horaInicio"}) LocalDateTime startTime,
        @NotNull(message = "La fecha/hora de fin es obligatoria")
        @JsonAlias({"fechaHoraFin", "horaFin"}) LocalDateTime endTime,
        @NotNull(message = "Los asistentes son obligatorios")
        @Positive(message = "Los asistentes deben ser al menos 1") Integer attendees,
        @Valid @JsonAlias({"servicios", "serviciosAdicionales"}) List<BookingItemRequest> services
) {
}
