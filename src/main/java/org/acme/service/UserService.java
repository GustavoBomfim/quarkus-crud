package org.acme.service;

import org.acme.controllers.dto.request.CreateUserRequestDTO;
import org.acme.controllers.dto.request.UpdateUserEmailRequestDTO;
import org.acme.entities.UserEntity;

import java.util.UUID;

public interface UserService {
    UserEntity createUser(CreateUserRequestDTO createUserRequestDTO);

    UserEntity findById(UUID id);

    boolean deleteUser(UUID id);

    UserEntity updateEmail(UUID id, UpdateUserEmailRequestDTO updateUserEmailRequestDTO);
}
