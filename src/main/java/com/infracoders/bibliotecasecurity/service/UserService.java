package com.infracoders.bibliotecasecurity.service;

import com.infracoders.bibliotecasecurity.entity.Users;
import java.util.List;

public interface UserService {
    List<Users> findAll();
    Users findById(Long id);
    void disableUser(Long id);
    Long countUsers();
    Long countActiveUsers();
    Users saveUser(Users user);
}