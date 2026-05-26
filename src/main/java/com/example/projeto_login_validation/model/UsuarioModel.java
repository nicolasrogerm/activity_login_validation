package com.example.projeto_login_validation.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
public class UsuarioModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UsuarioRole role;

    @Column(nullable = false)
    private int tentativasDeLoginFalhas = 0;

    @Column(nullable = false)
    private boolean contaBloqueada = false;

    public UsuarioModel(UUID id, String nome, String email, String senha, UsuarioRole role, int tentativasDeLoginFalhas, boolean contaBloqueada) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.role = role;
        this.tentativasDeLoginFalhas = tentativasDeLoginFalhas;
        this.contaBloqueada = contaBloqueada;
    }

    public UsuarioModel() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public UsuarioRole getRole() {
        return role;
    }

    public void setRole(UsuarioRole role) {
        this.role = role;
    }

    public int getTentativasDeLoginFalhas() {
        return tentativasDeLoginFalhas;
    }

    public void setTentativasDeLoginFalhas(int tentativasDeLoginFalhas) {
        this.tentativasDeLoginFalhas = tentativasDeLoginFalhas;
    }

    public boolean isContaBloqueada() {
        return contaBloqueada;
    }

    public void setContaBloqueada(boolean contaBloqueada) {
        this.contaBloqueada = contaBloqueada;
    }
}
