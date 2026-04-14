package org.acme.controllers.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record CreateUserRequestDTO(

        @Schema(description = "Nome completo do usuário", example = "Gustavo")
        @NotBlank(message = "O nome é obrigatório e não pode estar em branco")
        String nome,

        @Schema(description = "Endereço de e-mail corporativo", example = "gustavo@email.com")
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O formato do e-mail é inválido")
        String email
) {
}
