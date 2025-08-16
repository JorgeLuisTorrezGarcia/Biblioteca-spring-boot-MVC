package com.infracoders.bibliotecasecurity.controller;

import com.infracoders.bibliotecasecurity.entity.Users;
import com.infracoders.bibliotecasecurity.security.CustomUserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class MainController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new com.infracoders.bibliotecasecurity.controller.UserRegistrationDto());
        return "register";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        Users user = principal.getUser();

        model.addAttribute("user", user);
        model.addAttribute("roles", user.getRoles());

        return "dashboard";
    }
}