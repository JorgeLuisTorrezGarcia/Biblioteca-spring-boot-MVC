package com.infracoders.bibliotecasecurity.controller;

import com.infracoders.bibliotecasecurity.entity.Libro;
import com.infracoders.bibliotecasecurity.service.LibroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/libros")
public class LibroController {

    @Autowired
    private LibroService libroService;

    @GetMapping()
    public String libros(Model model) {
        model.addAttribute("libros", libroService.findAll());
        return "libros";
    }

    @GetMapping("/nuevo")
    public String saveLibro(Model model){
        model.addAttribute("libro", new LibroDTO());
        return "saveLibro";
    }

    @PostMapping("/guardar")
    public String guardarLibro(@ModelAttribute("libro") LibroDTO libroDTO, RedirectAttributes redirectAttributes){
        Libro libroEntity = new Libro();

        if(libroDTO.getId() != null){
         libroEntity.setId(libroDTO.getId());
         libroEntity.setAutor(libroDTO.getAutor());
         libroEntity.setTitulo(libroDTO.getTitulo());
         libroEntity.setGeneros(libroDTO.getGeneros());
         libroService.saveLibro(libroEntity);
        }else {
            libroEntity.setAutor(libroDTO.getAutor());
            libroEntity.setTitulo(libroDTO.getTitulo());
            libroEntity.setGeneros(libroDTO.getGeneros());
            libroService.saveLibro(libroEntity);
        }
        redirectAttributes.addFlashAttribute("success", "Libro guardado exitosamente");
        return "redirect:/libros";
    }

    @GetMapping("/editar/{id}")
    public String editarLibro(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            // 1. Buscar el libro en la base de datos por su ID
            Libro libro = libroService.findById(id);

            // 2. Mapear la entidad Libro a un DTO
            LibroDTO libroDTO = new LibroDTO();
            libroDTO.setId(libro.getId());
            libroDTO.setTitulo(libro.getTitulo());
            libroDTO.setAutor(libro.getAutor());
            libroDTO.setGeneros(libro.getGeneros());

            // 3. Añadir el DTO al modelo para precargar el formulario
            model.addAttribute("libro", libroDTO);
            return "saveLibro";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Libro no encontrado.");
            return "redirect:/libros";
        }
    }


    @PostMapping("/eliminar/{id}")
    public String eliminarLibro(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            libroService.deleteLibro(id);
            redirectAttributes.addFlashAttribute("success", "Libro eliminado exitosamente!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el libro.");
        }
        return "redirect:/libros";
    }
}
