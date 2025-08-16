package com.infracoders.bibliotecasecurity.controller;

import com.infracoders.bibliotecasecurity.entity.Genero;

import java.util.Set;

public class LibroDTO {

    private Long id;
    private String titulo;
    private String autor;
    private Set<Genero> generos;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public Set<Genero> getGeneros() {
        return generos;
    }

    public void setGeneros(Set<Genero> generos) {
        this.generos = generos;
    }
}
