package com.biblioteca.bibliotecaapi.repository;

import com.biblioteca.bibliotecaapi.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
}
