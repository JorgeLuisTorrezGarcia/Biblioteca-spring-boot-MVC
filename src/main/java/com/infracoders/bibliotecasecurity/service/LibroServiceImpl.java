package com.infracoders.bibliotecasecurity.service;

import com.infracoders.bibliotecasecurity.entity.Libro;
import com.infracoders.bibliotecasecurity.repository.LibroRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LibroServiceImpl implements LibroService{

    // Inyectamos dependencia
    @Autowired
    private LibroRepository libroRepository;

    @Override
    public List<Libro> findAll() {
        return libroRepository.findAll();
    }

    @Override
    public Libro findById(Long id) {
        return libroRepository.findById(id).orElseThrow(()-> new RuntimeException("Libro no encontrado"));
    }

    @Override
    @Transactional
    public Libro saveLibro(Libro libro) {
        System.out.println("Guardando libro: " + libro.getId());
        return libroRepository.save(libro);
    }

    @Override
    @Transactional
    public void deleteLibro(Long id) {
        libroRepository.deleteById(id);
    }

    @Override
    public Long countLibros() {
        return libroRepository.count();
    }
}
