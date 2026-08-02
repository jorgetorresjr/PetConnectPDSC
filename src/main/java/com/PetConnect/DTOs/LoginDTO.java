package com.PetConnect.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
        @Email (message = "Informe um email válido")
        @NotBlank (message = "Preencha o campo email")
        String email,

        @NotBlank (message = "Preencha o campo senha")
        String senha
) {
}