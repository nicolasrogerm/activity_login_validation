package com.example.projeto_login_validation.service;

import com.example.projeto_login_validation.dto.CadastroRequestDTO;
import com.example.projeto_login_validation.dto.LoginRequestDTO;
import com.example.projeto_login_validation.dto.LoginResponseDTO;
import com.example.projeto_login_validation.exception.SenhaInvalidaException;
import com.example.projeto_login_validation.model.UsuarioModel;
import com.example.projeto_login_validation.model.UsuarioRole;
import com.example.projeto_login_validation.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private UsuarioModel usuarioMock;

    @BeforeEach
    void setUp() {
        usuarioMock = new UsuarioModel();
        // Correção 1: Usando UUID em vez de 1L
        usuarioMock.setId(UUID.randomUUID());
        usuarioMock.setNome("João Silva");
        usuarioMock.setEmail("joao@email.com");
        usuarioMock.setSenha("senhaCriptografada");
        usuarioMock.setRole(UsuarioRole.CLIENTE);
        usuarioMock.setTentativasDeLoginFalhas(0);
        usuarioMock.setContaBloqueada(false);
    }

    @Test
    void deveCadastrarUsuarioComSucesso() {
        // Correção 2: Instanciando o Record diretamente pelo construtor
        CadastroRequestDTO dto = new CadastroRequestDTO(
                "João Silva",
                "joao@email.com",
                "Senha123@!",
                UsuarioRole.CLIENTE
        );

        // Correção 3: Lendo valores do Record (dto.email() e dto.senha())
        when(usuarioRepository.findByEmail(dto.email())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(dto.senha())).thenReturn("senhaCriptografada");

        // Act
        usuarioService.cadastrar(dto);

        // Assert
        verify(usuarioRepository, times(1)).save(any(UsuarioModel.class));
    }

    @Test
    void deveLancarExcecaoAoCadastrarEmailExistente() {
        // Arrange
        CadastroRequestDTO dto = new CadastroRequestDTO(
                "João Silva",
                "joao@email.com",
                "Senha123@!",
                UsuarioRole.CLIENTE
        );

        when(usuarioRepository.findByEmail(dto.email())).thenReturn(Optional.of(usuarioMock));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> usuarioService.cadastrar(dto));
        verify(usuarioRepository, never()).save(any(UsuarioModel.class));
    }

    @Test
    void deveFazerLoginComSucesso() {
        // Arrange
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "Senha123@!");

        when(usuarioRepository.findByEmail(dto.email())).thenReturn(Optional.of(usuarioMock));
        when(passwordEncoder.matches(dto.senha(), usuarioMock.getSenha())).thenReturn(true);

        // Act
        LoginResponseDTO response = usuarioService.login(dto);

        // Assert
        assertNotNull(response);
        assertEquals("João Silva", response.nome());
        assertEquals(UsuarioRole.CLIENTE, response.role());
        assertEquals(0, usuarioMock.getTentativasDeLoginFalhas());
        verify(usuarioRepository, times(1)).save(usuarioMock);
    }

    @Test
    void deveLancarExcecaoEIncrementarTentativasAoErrarSenha() {
        // Arrange
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "SenhaErrada");

        when(usuarioRepository.findByEmail(dto.email())).thenReturn(Optional.of(usuarioMock));
        when(passwordEncoder.matches(dto.senha(), usuarioMock.getSenha())).thenReturn(false);

        // Act & Assert
        assertThrows(SenhaInvalidaException.class, () -> usuarioService.login(dto));
        assertEquals(1, usuarioMock.getTentativasDeLoginFalhas());
        verify(usuarioRepository, times(1)).save(usuarioMock);
    }
}