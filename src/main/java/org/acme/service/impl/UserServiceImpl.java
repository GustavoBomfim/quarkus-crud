package org.acme.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.acme.controllers.dto.request.CreateUserRequestDTO;
import org.acme.controllers.dto.request.UpdateUserEmailRequestDTO;
import org.acme.entities.UserEntity;
import org.acme.repository.UserRepository;
import org.acme.service.UserService;

import java.util.UUID;

@ApplicationScoped
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserEntity createUser(CreateUserRequestDTO createUserRequestDTO){
        UserEntity user = new UserEntity(createUserRequestDTO.nome(), createUserRequestDTO.email());
        userRepository.persist(user);
        return user;
    }


    @Override
    public UserEntity findById(UUID id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional
    public boolean deleteUser(UUID id) {
        return userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public UserEntity updateEmail(UUID id, UpdateUserEmailRequestDTO updateUserEmailRequestDTO) {
        UserEntity user = userRepository.findById(id);
        if (user != null) {
            user.setEmail(updateUserEmailRequestDTO.email());
        }
        return user;
    }
}
