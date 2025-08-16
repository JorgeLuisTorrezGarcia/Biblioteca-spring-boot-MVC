package com.infracoders.bibliotecasecurity.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String email;

    private boolean enabled = true;

    @Enumerated(EnumType.STRING) // Le decimos a jpa que vamos a guardar el eneun en la BD en formata de STRING
    @ElementCollection(fetch = FetchType.EAGER) // Le decimos a JPA que esta colleccion de elemen va ser cargado con junto a users
    @CollectionTable(name = "user_role", joinColumns =@JoinColumn(name = "user_id"))
    @Column(name = "role")
    private Set<Role> roles = new HashSet<>();

    public Users() {
    }

    public Long getId() {
        return id;
    }

    public Users(String username, String password, String email){
        this.username = username;
        this.password = password;
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public String getPrincipalRole() {
        if (roles.contains(Role.ADMIN)) {
            return "ADMIN";
        }
        if (roles.contains(Role.LIBRARIAN)) {
            return "LIBRARIAN";
        }
        return "READER";
    }
}
