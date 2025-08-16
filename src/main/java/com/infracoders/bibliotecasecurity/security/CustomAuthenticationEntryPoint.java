package com.infracoders.bibliotecasecurity.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

// handler para casos donde la autenticación falla o no existe
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationEntryPoint.class);

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        logger.error("Usuario no autorizado intenta acceder: {}", request.getRequestURI());

        // Determinar si es una petición AJAX/API o petición web tradicional
        String requestURI = request.getRequestURI();
        String acceptHeader = request.getHeader("Accept");
        String xRequestedWith = request.getHeader("X-Requested-With");

        // Si es una petición a la API o AJAX, devolver JSON
        if (requestURI.startsWith("/api/") ||
                (acceptHeader != null && acceptHeader.contains("application/json")) ||
                "XMLHttpRequest".equals(xRequestedWith)) {

            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            // Crear respuesta JSON con información del error
            String jsonResponse = String.format(
                    "{\"error\": \"Unauthorized\", \"message\": \"%s\", \"status\": 401, \"path\": \"%s\"}",
                    authException.getMessage(), request.getRequestURI()
            );

            response.getWriter().write(jsonResponse);
        } else {
            // Para peticiones web tradicionales, redirigir a login
            String loginUrl = "/login";

            // Agregar parámetro para mostrar mensaje de error
            if (authException instanceof InsufficientAuthenticationException) {
                loginUrl += "?error=access_denied";
            } else {
                loginUrl += "?error=authentication_required";
            }

            response.sendRedirect(loginUrl);
        }
    }
}