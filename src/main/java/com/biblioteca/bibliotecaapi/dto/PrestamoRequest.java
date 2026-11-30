package com.biblioteca.bibliotecaapi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class PrestamoRequest {

    @NotBlank(message = "El nombre del lector es obligatorio")
    private String nombreLector;

    @NotNull(message = "La fecha de devolución es obligatoria")
    private LocalDate fechaDevolucion;

    @NotEmpty(message = "Debe incluir al menos un libro en el préstamo")
    private List<@Valid @NotNull(message = "El detalle del préstamo es obligatorio") DetallePrestamoRequest> detalles;

    public String getNombreLector() {
        return nombreLector;
    }

    public void setNombreLector(String nombreLector) {
        this.nombreLector = nombreLector;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public List<DetallePrestamoRequest> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetallePrestamoRequest> detalles) {
        this.detalles = detalles;
    }
}
