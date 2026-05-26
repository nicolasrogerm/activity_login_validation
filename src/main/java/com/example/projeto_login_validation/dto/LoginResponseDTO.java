package com.example.projeto_login_validation.dto;

import com.example.projeto_login_validation.model.UsuarioRole;

public record LoginResponseDTO(
        String nome,
        UsuarioRole role,
        String mensagemBoasVindas
) {}
