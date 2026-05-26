package com.example.projeto_login_validation.model;

public enum UsuarioRole {
    ADMIN("ROLE_ADMIN"),
    GERENTE("ROLE_GERENTE"),
    CLIENTE("ROLE_CLIENTE");

    private String role;

    UsuarioRole(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}
