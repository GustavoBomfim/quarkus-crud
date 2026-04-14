package org.acme.controllers;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.acme.controllers.dto.request.CreateUserRequestDTO;
import org.acme.entities.UserEntity;
import org.acme.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
class UserControllerTest {


    @InjectMock
    UserService userService;

    @Test
    void shouldCreateUserAndReturn201Created() {
        // Arrange
        CreateUserRequestDTO requestDTO = new CreateUserRequestDTO("Gustavo", "gustavo@email.com");

        // Criamos uma entidade simulando o que o Service retornaria (já com ID gerado)
        UUID expectedId = UUID.randomUUID();
        UserEntity mockedEntity = new UserEntity(expectedId, "Gustavo", "gustavo@email.com");

        // Ensinamos o mock a retornar nossa entidade quando o serviço for chamado
        Mockito.when(userService.createUser(Mockito.any(CreateUserRequestDTO.class)))
                .thenReturn(mockedEntity);

        // Act & Assert (usando REST Assured no padrão BDD: Given, When, Then)
        given()
                .contentType(ContentType.JSON)
                .body(requestDTO) // O RestAssured serializa o DTO para JSON automaticamente
                .when()
                .post("/users")
                .then()
                .statusCode(201) // Valida o Status HTTP (CREATED)
                .body("id", equalTo(expectedId.toString())) // Valida o conteúdo do JSON de resposta
                .body("nome", equalTo("Gustavo"))
                .body("email", equalTo("gustavo@email.com"));

        // (Opcional) Verifica se o Controller realmente chamou o Service
        Mockito.verify(userService, Mockito.times(1)).createUser(Mockito.any(CreateUserRequestDTO.class));
    }

    @Test
    void shouldFindUserByIdAndReturn200Ok() {
        // Arrange
        UUID id = UUID.randomUUID();
        UserEntity mockedEntity = new UserEntity(id, "Gustavo", "gustavo@email.com");

        Mockito.when(userService.findById(id)).thenReturn(mockedEntity);

        // Act & Assert
        given()
                .when()
                .get("/users/{id}", id)
                .then()
                .statusCode(200)
                .body("id", equalTo(id.toString()))
                .body("nome", equalTo("Gustavo"))
                .body("email", equalTo("gustavo@email.com"));

        Mockito.verify(userService, Mockito.times(1)).findById(id);
    }

    @Test
    void shouldReturn404WhenUserNotFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        Mockito.when(userService.findById(id)).thenReturn(null);

        // Act & Assert
        given()
                .when()
                .get("/users/{id}", id)
                .then()
                .statusCode(404);
    }
}
