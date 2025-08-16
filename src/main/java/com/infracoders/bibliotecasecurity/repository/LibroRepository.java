package com.infracoders.bibliotecasecurity.repository;

import com.infracoders.bibliotecasecurity.entity.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

}
