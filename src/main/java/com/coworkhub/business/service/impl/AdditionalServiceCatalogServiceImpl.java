package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.ConflictException;
import com.coworkhub.business.exception.NotFoundException;
import com.coworkhub.business.service.AdditionalServiceCatalogService;
import com.coworkhub.persistence.entity.AdditionalService;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingItemRepository;
import com.coworkhub.presentation.dto.AdditionalServiceRequest;
import com.coworkhub.presentation.dto.AdditionalServiceResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdditionalServiceCatalogServiceImpl implements AdditionalServiceCatalogService {

    private final AdditionalServiceRepository serviceRepository;
    private final BookingItemRepository bookingItemRepository;

    public AdditionalServiceCatalogServiceImpl(AdditionalServiceRepository serviceRepository,
                                               BookingItemRepository bookingItemRepository) {
        this.serviceRepository = serviceRepository;
        this.bookingItemRepository = bookingItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdditionalServiceResponse> listar() {
        return serviceRepository.findAllByOrderByNameAsc().stream().map(AdditionalServiceResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AdditionalServiceResponse obtenerPorId(Long id) {
        return AdditionalServiceResponse.from(buscar(id));
    }

    @Override
    @Transactional
    public AdditionalServiceResponse crear(AdditionalServiceRequest request) {
        String nombre = request.name().trim();
        if (serviceRepository.existsByNameIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe un servicio adicional con ese nombre", "RN-11");
        }
        AdditionalService service = new AdditionalService();
        service.setName(nombre);
        service.setUnitPrice(request.unitPrice());
        return AdditionalServiceResponse.from(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public AdditionalServiceResponse actualizar(Long id, AdditionalServiceRequest request) {
        AdditionalService service = buscar(id);
        String nombre = request.name().trim();
        if (serviceRepository.existsByNameIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictException("Ya existe un servicio adicional con ese nombre", "RN-11");
        }
        service.setName(nombre);
        service.setUnitPrice(request.unitPrice());
        return AdditionalServiceResponse.from(service);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        if (bookingItemRepository.existsByServiceId(id)) {
            throw new ConflictException("No se puede eliminar un servicio usado en reservas", "RN-12");
        }
        serviceRepository.deleteById(id);
    }

    private AdditionalService buscar(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("El servicio adicional no existe"));
    }
}
