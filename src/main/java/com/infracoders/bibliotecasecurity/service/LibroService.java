package com.infracoders.bibliotecasecurity.service;

import com.infracoders.bibliotecasecurity.entity.Libro;

import java.util.List;

public interface LibroService {

    List<Libro> findAll();
    Libro findById(Long id);
    Libro saveLibro(Libro libro);
    void deleteLibro(Long id);
    Long countLibros();

}
