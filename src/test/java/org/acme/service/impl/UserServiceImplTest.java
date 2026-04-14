package org.acme.service.impl;

import org.acme.controllers.dto.request.CreateUserRequestDTO;
import org.acme.entities.UserEntity;
import org.acme.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class) // Inicializa os mocks sem subir o Quarkus
class UserServiceImplTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks // Injeta o mock do repository automaticamente via construtor
    UserServiceImpl userService;

    @Captor
    ArgumentCaptor<UserEntity> userEntityCaptor;

    @Test
    void shouldCreateUserSuccessfully() {
        // Arrange
        CreateUserRequestDTO requestDTO = new CreateUserRequestDTO("Gustavo", "gustavo@email.com");
        Mockito.doNothing().when(userRepository).persist(Mockito.any(UserEntity.class));

        // Act
        UserEntity createdUser = userService.createUser(requestDTO);

        // Assert: Validação do retorno do método
        assertNotNull(createdUser);

        // Assert: Verificando o que realmente foi enviado para o banco
        Mockito.verify(userRepository, Mockito.times(1)).persist(userEntityCaptor.capture());
        UserEntity capturedEntity = userEntityCaptor.getValue();

        assertEquals("Gustavo", capturedEntity.getNome());
        assertEquals("gustavo@email.com", capturedEntity.getEmail());
    }

    @Test
    void shouldThrowExceptionWhenDatabaseFails() {
        // Arrange
        CreateUserRequestDTO requestDTO = new CreateUserRequestDTO("Gustavo", "gustavo@email.com");

        // Simulando um erro do banco
        Mockito.doThrow(new RuntimeException("Database error"))
                .when(userRepository).persist(Mockito.any(UserEntity.class));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> userService.createUser(requestDTO));
    }
}
