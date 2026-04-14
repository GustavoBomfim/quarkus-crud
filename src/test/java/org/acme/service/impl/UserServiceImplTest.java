package org.acme.service.impl;

import org.acme.controllers.dto.request.CreateUserRequestDTO;
import org.acme.entities.UserEntity;
import org.acme.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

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

    @Test
    void shouldFindUserByIdSuccessfully() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UserEntity expectedUser = new UserEntity(userId, "Gustavo", "gustavo@email.com");
        
        // Simula que o repositório vai encontrar o usuário
        Mockito.when(userRepository.findById(userId)).thenReturn(expectedUser);

        // Act
        UserEntity foundUser = userService.findById(userId);

        // Assert
        assertNotNull(foundUser);
        assertEquals(userId, foundUser.getId());
        assertEquals("Gustavo", foundUser.getNome());
        assertEquals("gustavo@email.com", foundUser.getEmail());
        
        // Verifica se chamou o método findById do repositório exatamente 1 vez com o ID correto
        Mockito.verify(userRepository, Mockito.times(1)).findById(userId);
    }

    @Test
    void shouldReturnNullWhenUserNotFoundById() {
        // Arrange
        UUID userId = UUID.randomUUID();
        
        // Simula que o repositório não vai encontrar o usuário (retorna null)
        Mockito.when(userRepository.findById(userId)).thenReturn(null);

        // Act
        UserEntity foundUser = userService.findById(userId);

        // Assert
        assertNull(foundUser);
        
        // Verifica se chamou o método findById do repositório exatamente 1 vez com o ID correto
        Mockito.verify(userRepository, Mockito.times(1)).findById(userId);
    }

    @Test
    void shouldDeleteUserSuccessfullyWhenUserExists() {
        // Arrange
        UUID userId = UUID.randomUUID();
        
        // Simula que o repositório conseguiu deletar (retornou true)
        Mockito.when(userRepository.deleteById(userId)).thenReturn(true);

        // Act
        boolean isDeleted = userService.deleteUser(userId);

        // Assert
        assertTrue(isDeleted);
        
        // Verifica se chamou o método deleteById do repositório exatamente 1 vez
        Mockito.verify(userRepository, Mockito.times(1)).deleteById(userId);
    }

    @Test
    void shouldReturnFalseWhenDeletingNonExistentUser() {
        // Arrange
        UUID userId = UUID.randomUUID();
        
        // Simula que o repositório não encontrou o usuário para deletar (retornou false)
        Mockito.when(userRepository.deleteById(userId)).thenReturn(false);

        // Act
        boolean isDeleted = userService.deleteUser(userId);

        // Assert
        assertFalse(isDeleted);
        
        // Verifica se chamou o método deleteById do repositório exatamente 1 vez
        Mockito.verify(userRepository, Mockito.times(1)).deleteById(userId);
    }
}
