package com.biblioteca.bibliotecaapi.repository;

import com.biblioteca.bibliotecaapi.model.DetallePrestamo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePrestamoRepository extends JpaRepository<DetallePrestamo, Long> {
}
