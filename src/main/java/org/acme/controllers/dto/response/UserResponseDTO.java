package org.acme.controllers.dto.response;

import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String nome,
        String email
) {
}
