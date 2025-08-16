package com.infracoders.bibliotecasecurity.controller;

import com.infracoders.bibliotecasecurity.entity.Role;
import com.infracoders.bibliotecasecurity.entity.Users;
import com.infracoders.bibliotecasecurity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;

@Controller
public class RegistrationController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public String registerUserAccount(
            @ModelAttribute("user") @Valid UserRegistrationDto userDto,
            BindingResult result, // contiene el resultado de las validaciones(errores)
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            Users user = new Users();
            user.setUsername(userDto.getUsername());
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
            user.setEmail(userDto.getEmail());
            user.setEnabled(true);

            // Por defecto, asignar rol READER
            HashSet<Role> roles = new HashSet<>();
            roles.add(Role.READER);
            user.setRoles(roles);

            userService.saveUser(user);

            redirectAttributes.addFlashAttribute("success", "Registro exitoso. Ya puedes iniciar sesión.");
            return "redirect:/login";

        } catch (Exception e) {
            model.addAttribute("error", "Error al registrar usuario: " + e.getMessage());
            return "register";
        }
    }
}