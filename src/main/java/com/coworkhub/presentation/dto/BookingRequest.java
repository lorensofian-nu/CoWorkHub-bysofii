package com.coworkhub.presentation.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Datos de una reserva (RF-04)",
        example = "{\"memberId\":1,\"roomId\":1,\"startTime\":\"2026-12-20T10:00:00\","
                + "\"endTime\":\"2026-12-20T12:00:00\",\"attendees\":4,"
                + "\"services\":[{\"serviceId\":1,\"quantity\":2}]}")
public record BookingRequest(
        // Sin @NotNull: un MEMBER puede omitirlo y el servicio usa su propio miembroId del token.
        @Schema(example = "1") @JsonAlias("miembroId") Long memberId,
        @Schema(example = "1") @NotNull(message = "La sala es obligatoria")
        @JsonAlias("salaId") Long roomId,
        @Schema(example = "2026-12-20T10:00:00") @NotNull(message = "La fecha/hora de inicio es obligatoria")
        @JsonAlias({"fechaHoraInicio", "fechaInicio", "horaInicio", "inicio"}) LocalDateTime startTime,
        @Schema(example = "2026-12-20T12:00:00") @NotNull(message = "La fecha/hora de fin es obligatoria")
        @JsonAlias({"fechaHoraFin", "fechaFin", "horaFin", "fin"}) LocalDateTime endTime,
        @Schema(example = "4") @NotNull(message = "Los asistentes son obligatorios")
        @Positive(message = "Los asistentes deben ser al menos 1") Integer attendees,
        @Valid @JsonAlias({"servicios", "serviciosAdicionales"}) List<BookingItemRequest> services
) {
}
