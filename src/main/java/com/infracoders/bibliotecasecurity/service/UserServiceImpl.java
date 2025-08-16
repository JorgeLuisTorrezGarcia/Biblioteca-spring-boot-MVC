package com.infracoders.bibliotecasecurity.service;

import com.infracoders.bibliotecasecurity.entity.Users;
import com.infracoders.bibliotecasecurity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public List<Users> findAll() {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }
    
    @Override
    public Users findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> 
                new RuntimeException("Usuario no encontrado con ID: " + id));
    }
    
    @Override
    @Transactional
    public void disableUser(Long id) {
        Users user = findById(id);
        user.setEnabled(false);
        userRepository.save(user);
    }
    
    @Override
    public Long countUsers() {
        return userRepository.count();
    }
    
    @Override
    public Long countActiveUsers() {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .filter(Users::isEnabled)
                .count();
    }
    
    @Override
    @Transactional
    public Users saveUser(Users user) {
        return userRepository.save(user);
    }
}