package com.biblioteca.bibliotecaapi.service;

import com.biblioteca.bibliotecaapi.dto.DetallePrestamoRequest;
import com.biblioteca.bibliotecaapi.dto.DetallePrestamoResponse;
import com.biblioteca.bibliotecaapi.dto.PrestamoRequest;
import com.biblioteca.bibliotecaapi.dto.PrestamoResponse;
import com.biblioteca.bibliotecaapi.model.DetallePrestamo;
import com.biblioteca.bibliotecaapi.model.Libro;
import com.biblioteca.bibliotecaapi.model.Prestamo;
import com.biblioteca.bibliotecaapi.repository.LibroRepository;
import com.biblioteca.bibliotecaapi.repository.PrestamoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;

    public PrestamoService(PrestamoRepository prestamoRepository, LibroRepository libroRepository) {
        this.prestamoRepository = prestamoRepository;
        this.libroRepository = libroRepository;
    }

    @Transactional(readOnly = true)
    public List<PrestamoResponse> listarTodos() {
        List<PrestamoResponse> respuesta = new ArrayList<>();
        for (Prestamo prestamo : prestamoRepository.findAll()) {
            respuesta.add(convertirAResponse(prestamo));
        }
        return respuesta;
    }

    @Transactional(readOnly = true)
    public PrestamoResponse buscarPorId(Long id) {
        return convertirAResponse(buscarPrestamo(id));
    }

    @Transactional
    public PrestamoResponse crear(PrestamoRequest request) {
        Prestamo prestamo = new Prestamo();
        prestamo.setNombreLector(request.getNombreLector());
        prestamo.setFechaDevolucion(request.getFechaDevolucion());
        agregarDetalles(prestamo, request.getDetalles());

        Prestamo guardado = prestamoRepository.save(prestamo);
        return convertirAResponse(guardado);
    }

    @Transactional
    public PrestamoResponse actualizar(Long id, PrestamoRequest request) {
        Prestamo prestamo = buscarPrestamo(id);
        prestamo.setNombreLector(request.getNombreLector());
        prestamo.setFechaDevolucion(request.getFechaDevolucion());
        prestamo.getDetalles().clear();
        agregarDetalles(prestamo, request.getDetalles());

        // Genera los ID de los nuevos detalles antes de construir la respuesta.
        Prestamo actualizado = prestamoRepository.saveAndFlush(prestamo);
        return convertirAResponse(actualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        Prestamo prestamo = buscarPrestamo(id);
        prestamoRepository.delete(prestamo);
    }

    private Prestamo buscarPrestamo(Long id) {
        return prestamoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Préstamo no encontrado con ID: " + id));
    }

    private void agregarDetalles(Prestamo prestamo, List<DetallePrestamoRequest> detalles) {
        for (DetallePrestamoRequest item : detalles) {
            Long libroId = item.getLibroId();
            Libro libro = libroRepository.findById(libroId)
                    .orElseThrow(() -> new EntityNotFoundException("Libro no encontrado con ID: " + libroId));

            DetallePrestamo detalle = new DetallePrestamo();
            detalle.setPrestamo(prestamo);
            detalle.setLibro(libro);
            detalle.setCantidad(item.getCantidad());
            prestamo.getDetalles().add(detalle);
        }
    }

    private PrestamoResponse convertirAResponse(Prestamo prestamo) {
        PrestamoResponse respuesta = new PrestamoResponse();
        respuesta.setId(prestamo.getId());
        respuesta.setNombreLector(prestamo.getNombreLector());
        respuesta.setFechaPrestamo(prestamo.getFechaPrestamo());
        respuesta.setFechaDevolucion(prestamo.getFechaDevolucion());
        respuesta.setEstado(prestamo.getEstado());

        List<DetallePrestamoResponse> detalles = new ArrayList<>();
        for (DetallePrestamo detalle : prestamo.getDetalles()) {
            DetallePrestamoResponse detalleRespuesta = new DetallePrestamoResponse();
            detalleRespuesta.setId(detalle.getId());
            detalleRespuesta.setLibroId(detalle.getLibro().getId());
            detalleRespuesta.setTituloLibro(detalle.getLibro().getTitulo());
            detalleRespuesta.setCantidad(detalle.getCantidad());
            detalles.add(detalleRespuesta);
        }
        respuesta.setDetalles(detalles);
        return respuesta;
    }
}
