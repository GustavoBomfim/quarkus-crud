package org.acme.controllers;

import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.controllers.dto.request.CreateUserRequestDTO;
import org.acme.controllers.dto.request.UpdateUserEmailRequestDTO;
import org.acme.controllers.dto.response.UserResponseDTO;
import org.acme.entities.UserEntity;
import org.acme.service.UserService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestResponse;

import java.util.UUID;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Usuários", description = "Operações relacionadas ao gerenciamento de usuários")
public class UserController {

    private final UserService userService;

    public UserController(org.acme.service.UserService userService) {
        this.userService = userService;
    }


    @POST
    @Operation(
            summary = "Cria um novo usuário",
            description = "Recebe os dados do usuário, valida o formato do e-mail e registra na base de dados."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "201",
                    description = "Usuário criado com sucesso",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = UserResponseDTO.class))
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Erro de validação (ex: e-mail inválido ou campos obrigatórios ausentes)"
            ),
            @APIResponse(
                    responseCode = "409",
                    description = "Conflito: Já existe um usuário cadastrado com este e-mail"
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Erro interno no servidor"
            )
    })
    public RestResponse<UserResponseDTO> createUser(@Valid CreateUserRequestDTO createUserRequestDTO) {
        UserEntity user = userService.createUser(createUserRequestDTO);

        UserResponseDTO userResponseDTO = new UserResponseDTO(
                user.getId(),
                user.getNome(),
                user.getEmail()
        );

        return RestResponse.status(Response.Status.CREATED, userResponseDTO);
    }

    @GET
    @Path("/{id}")
    @Operation(
            summary = "Busca um usuário pelo ID",
            description = "Retorna os detalhes de um usuário específico com base no seu identificador único (UUID)."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "Usuário encontrado com sucesso",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = UserResponseDTO.class))
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado"
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Erro interno no servidor"
            )
    })
    public RestResponse<UserResponseDTO> findById(@RestPath UUID id) {
        UserEntity user = userService.findById(id);

        if (user == null) {
            return RestResponse.status(Response.Status.NOT_FOUND);
        }

        UserResponseDTO userResponseDTO = new UserResponseDTO(user.getId(), user.getNome(), user.getEmail());

        return RestResponse.ok(userResponseDTO);
    }

    @DELETE
    @Path("/{id}")
    @Operation(
            summary = "Deleta um usuário pelo ID",
            description = "Remove um usuário da base de dados com base no seu identificador único (UUID)."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "204",
                    description = "Usuário deletado com sucesso"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado"
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Erro interno no servidor"
            )
    })
    public RestResponse<Void> deleteUser(@RestPath UUID id) {
        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            return RestResponse.noContent(); // 204 No Content
        } else {
            return RestResponse.status(Response.Status.NOT_FOUND); // 404 Not Found
        }
    }

    @PATCH
    @Path("/{id}/email")
    @Operation(
            summary = "Atualiza o e-mail de um usuário",
            description = "Recebe um novo e-mail e atualiza o registro do usuário especificado pelo ID."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "E-mail atualizado com sucesso",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = UserResponseDTO.class))
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Erro de validação no corpo da requisição"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado"
            ),
            @APIResponse(
                    responseCode = "409",
                    description = "Conflito: Já existe outro usuário com o e-mail informado"
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Erro interno no servidor"
            )
    })
    public RestResponse<UserResponseDTO> updateEmail(@RestPath UUID id, @Valid UpdateUserEmailRequestDTO updateRequest) {
        UserEntity updatedUser = userService.updateEmail(id, updateRequest);

        if (updatedUser == null) {
            return RestResponse.status(Response.Status.NOT_FOUND);
        }

        UserResponseDTO userResponseDTO = new UserResponseDTO(
                updatedUser.getId(),
                updatedUser.getNome(),
                updatedUser.getEmail()
        );

        return RestResponse.ok(userResponseDTO);
    }


}
