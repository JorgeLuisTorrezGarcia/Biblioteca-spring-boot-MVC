package com.infracoders.bibliotecasecurity.security;

/*
Handler para Acceso Denegado
También necesitamos manejar casos donde el usuario está autenticado pero no tiene permisos suficientes:
 */

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomAccessDeniedHandler.class);

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = (authentication != null) ? authentication.getName() : "anonymous";

        logger.warn("Usuario '{}' intentó acceder a recurso restringido: {}",
                username, request.getRequestURI());

        String requestURI = request.getRequestURI();
        String acceptHeader = request.getHeader("Accept");

        // Si es una petición a la API, devolver JSON
        if (requestURI.startsWith("/api/") ||
                (acceptHeader != null && acceptHeader.contains("application/json"))) {

            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);

            String jsonResponse = String.format(
                    "{\"error\": \"Access Denied\", \"message\": \"No tienes permisos para acceder a este recurso\", \"status\": 403, \"path\": \"%s\"}",
                    request.getRequestURI()
            );

            response.getWriter().write(jsonResponse);
        } else {
            // Para peticiones web, redirigir a página de error 403
            response.sendRedirect("/error/403");
        }
    }
}
