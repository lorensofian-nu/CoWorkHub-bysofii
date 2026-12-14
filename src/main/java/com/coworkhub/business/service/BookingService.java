package com.coworkhub.business.service;

import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.presentation.dto.AddServiceRequest;
import com.coworkhub.presentation.dto.BookingRequest;
import com.coworkhub.presentation.dto.BookingResponse;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {
    BookingResponse crear(BookingRequest request);
    BookingResponse obtenerPorId(Long id);
    List<BookingResponse> listar(Long miembroId, Long salaId, LocalDate fecha, BookingStatus estado);
    BookingResponse agregarServicio(Long id, AddServiceRequest request);
    BookingResponse quitarServicio(Long id, Long servicioId);
    BookingResponse confirmar(Long id);
    BookingResponse cancelar(Long id);
    BookingResponse completar(Long id);
}
