package com.infracoders.bibliotecasecurity.controller;

import com.infracoders.bibliotecasecurity.entity.Users;
import com.infracoders.bibliotecasecurity.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')") // Seguridad a nivel de clase
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/{id}/disable")
    public String disableUser(@PathVariable Long id, RedirectAttributes redirectAttributes, Authentication authentication) {
        String currentUsername = authentication.getName();
        Users userToDisable = userService.findById(id);

        if (userToDisable != null && userToDisable.getUsername().equals(currentUsername)) {
            redirectAttributes.addFlashAttribute("error", "No puede deshabilitarse a sí mismo.");
            return "redirect:/admin/users";
        }

        try {
            userService.disableUser(id);
            redirectAttributes.addFlashAttribute("success", "Usuario deshabilitado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al deshabilitar usuario");
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/system-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public String systemStats(Model model) {
        model.addAttribute("totalUsers", userService.countUsers());
        model.addAttribute("activeUsers", userService.countActiveUsers());
        return "admin/stats";
    }
}
