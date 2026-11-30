package com.biblioteca.bibliotecaapi.service;

import com.biblioteca.bibliotecaapi.dto.LibroRequest;
import com.biblioteca.bibliotecaapi.model.Libro;
import com.biblioteca.bibliotecaapi.repository.LibroRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listarTodos() {
        return libroRepository.findAll();
    }

    public Libro buscarPorId(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Libro no encontrado con ID: " + id));
    }

    public Libro crear(LibroRequest request) {
        Libro libro = new Libro();
        libro.setIsbn(request.getIsbn());
        libro.setTitulo(request.getTitulo());
        libro.setAutor(request.getAutor());
        libro.setStockDisponible(request.getStockDisponible());
        return libroRepository.save(libro);
    }

    public Libro actualizar(Long id, LibroRequest request) {
        Libro libro = buscarPorId(id);
        libro.setIsbn(request.getIsbn());
        libro.setTitulo(request.getTitulo());
        libro.setAutor(request.getAutor());
        libro.setStockDisponible(request.getStockDisponible());
        return libroRepository.save(libro);
    }

    public void eliminar(Long id) {
        Libro libro = buscarPorId(id);
        libroRepository.delete(libro);
    }
}
