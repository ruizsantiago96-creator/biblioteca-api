package com.biblioteca.bibliotecaapi.repository;

import com.biblioteca.bibliotecaapi.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    boolean existsByIsbn(String isbn);
}
