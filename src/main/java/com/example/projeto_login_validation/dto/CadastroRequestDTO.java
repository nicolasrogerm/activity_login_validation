package com.example.projeto_login_validation.dto;

import com.example.projeto_login_validation.model.UsuarioRole;
import jakarta.validation.constraints.*;

public record CadastroRequestDTO(
        @Size(min = 3, max = 50, message = "O nome deve possuir no mínimo 3 e no máximo 50 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Por favor, insira um e-mail válido.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 10, max = 12, message = "A senha deve possuir no mínimo 10 e no máximo 12 caracteres.")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).+$",
                message = "A senha deve conter letras maiúsculas e minúsculas, números e caracteres especiais."
        )
        String senha,

        @NotNull(message = "Por favor, selecione uma role.")
        UsuarioRole role
) {}
