package com.example.projeto_login_validation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO(
        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Por favor, insira um e-mail válido.")
        String email,

        @Size(min = 6, max = 15, message = "A senha deve possuir no mínimo 6 e no máximo 15 caracteres.")
        String senha
) { }
