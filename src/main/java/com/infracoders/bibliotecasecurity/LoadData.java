package com.infracoders.bibliotecasecurity;

import com.infracoders.bibliotecasecurity.entity.Role;
import com.infracoders.bibliotecasecurity.entity.Users;
import com.infracoders.bibliotecasecurity.repository.UserRepository;
import com.infracoders.bibliotecasecurity.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Componente para cargar datos iniciales de prueba en la aplicación.
 * Se ejecuta automáticamente al iniciar la aplicación gracias a la implementación
 * de CommandLineRunner.
 */
@Component
public class LoadData implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Verificar si ya existen usuarios en la base de datos
        if (userService.countUsers() == 0) {
            loadUsers();
            System.out.println("Datos de prueba cargados correctamente");
        } else {
            System.out.println("La base de datos ya contiene usuarios, omitiendo carga de datos de prueba");
        }
    }

    /**
     * Carga usuarios de prueba con diferentes roles
     */
    private void loadUsers() {
        // Crear usuario administrador
        Users admin = new Users(
                "admin",
                passwordEncoder.encode("admin123"),
                "admin@biblioteca.com"
        );
        Set<Role> adminRoles = new HashSet<>();
        adminRoles.add(Role.ADMIN);
        admin.setRoles(adminRoles);
        userService.saveUser(admin);

        // Crear usuario bibliotecario
        Users librarian = new Users(
                "bibliotecario",
                passwordEncoder.encode("biblio123"),
                "bibliotecario@biblioteca.com"
        );
        Set<Role> librarianRoles = new HashSet<>();
        librarianRoles.add(Role.LIBRARIAN);
        librarian.setRoles(librarianRoles);
        userService.saveUser(librarian);

        // Crear usuario lector
        Users reader = new Users(
                "lector",
                passwordEncoder.encode("lector123"),
                "lector@example.com"
        );
        Set<Role> readerRoles = new HashSet<>();
        readerRoles.add(Role.READER);
        reader.setRoles(readerRoles);
        userService.saveUser(reader);

        // Crear usuario con múltiples roles
        Users multiRole = new Users(
                "supervisor",
                passwordEncoder.encode("super123"),
                "supervisor@biblioteca.com"
        );
        Set<Role> multiRoles = new HashSet<>();
        multiRoles.add(Role.LIBRARIAN);
        multiRoles.add(Role.ADMIN);
        multiRole.setRoles(multiRoles);
        userService.saveUser(multiRole);

        // Crear usuario deshabilitado
        Users disabledUser = new Users(
                "inactivo",
                passwordEncoder.encode("inactivo123"),
                "inactivo@example.com"
        );
        disabledUser.setEnabled(false);
        disabledUser.setRoles(Collections.singleton(Role.READER));
        userService.saveUser(disabledUser);
    }
}
