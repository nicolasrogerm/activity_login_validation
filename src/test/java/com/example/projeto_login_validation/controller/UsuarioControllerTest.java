package com.example.projeto_login_validation.controller;

import com.example.projeto_login_validation.dto.CadastroRequestDTO;
import com.example.projeto_login_validation.dto.LoginRequestDTO;
import com.example.projeto_login_validation.dto.LoginResponseDTO;
import com.example.projeto_login_validation.exception.ContaBloqueadaException;
import com.example.projeto_login_validation.exception.GlobalExceptionHandler;
import com.example.projeto_login_validation.exception.SenhaInvalidaException;
import com.example.projeto_login_validation.exception.UsuarioNaoEncontradoException;
import com.example.projeto_login_validation.model.UsuarioRole;
import com.example.projeto_login_validation.service.UsuarioService;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@Import(GlobalExceptionHandler.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UsuarioService usuarioService;

    // =========================================================
    // TESTES: POST /api/usuario/cadastro
    // =========================================================

    @Test
    @DisplayName("Deve retornar 201 ao cadastrar usuário com dados válidos")
    void deveRetornar201AoCadastrarUsuario() throws Exception {
        CadastroRequestDTO dto = new CadastroRequestDTO("João Silva", "joao@email.com", "Senha123@!", UsuarioRole.ADMIN);

        doNothing().when(usuarioService).cadastrar(any(CadastroRequestDTO.class));

        mockMvc.perform(post("/api/usuario/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensagem").value("Usuário cadastrado com sucesso!"));
    }

    @Test
    @DisplayName("Deve retornar 400 ao cadastrar com e-mail já existente")
    void deveRetornar400AoCadastrarEmailDuplicado() throws Exception {
        CadastroRequestDTO dto = new CadastroRequestDTO("João Silva", "joao@email.com", "Senha123@!", UsuarioRole.CLIENTE);

        doThrow(new IllegalArgumentException("Este e-mail já está cadastrado."))
                .when(usuarioService).cadastrar(any(CadastroRequestDTO.class));

        mockMvc.perform(post("/api/usuario/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Este e-mail já está cadastrado."));
    }

    @Test
    @DisplayName("Deve retornar 400 ao cadastrar com campos obrigatórios ausentes")
    void deveRetornar400QuandoCamposObrigatoriosEstaoAusentes() throws Exception {
        String jsonInvalido = "{}";

        mockMvc.perform(post("/api/usuario/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).cadastrar(any());
    }

    @Test
    @DisplayName("Deve retornar 400 ao cadastrar com e-mail inválido")
    void deveRetornar400QuandoEmailForInvalido() throws Exception {
        String jsonComEmailInvalido = """
                {
                    "nome": "João Silva",
                    "email": "email-invalido",
                    "senha": "senha123",
                    "role": "CLIENTE"
                }
                """;

        mockMvc.perform(post("/api/usuario/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComEmailInvalido))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).cadastrar(any());
    }

    // =========================================================
    // TESTES: POST /api/usuario/login
    // =========================================================

    @Test
    @DisplayName("Deve retornar 200 e LoginResponseDTO ao realizar login com sucesso")
    void deveRetornar200AoRealizarLoginComSucesso() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "senha123");
        LoginResponseDTO response = new LoginResponseDTO("João Silva", UsuarioRole.CLIENTE, "Login realizado com sucesso!");

        when(usuarioService.login(any(LoginRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/usuario/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.role").value("CLIENTE"))
                .andExpect(jsonPath("$.mensagemBoasVindas").value("Login realizado com sucesso!"));
    }

    @Test
    @DisplayName("Deve retornar 404 ao tentar login com e-mail não cadastrado")
    void deveRetornar404QuandoUsuarioNaoEncontrado() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("naoexiste@email.com", "senha123");

        when(usuarioService.login(any(LoginRequestDTO.class)))
                .thenThrow(new UsuarioNaoEncontradoException("Usuário não encontrado com o e-mail informado."));

        mockMvc.perform(post("/api/usuario/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Usuário não encontrado com o e-mail informado."));
    }

    @Test
    @DisplayName("Deve retornar 401 ao tentar login com senha inválida")
    void deveRetornar401QuandoSenhaInvalida() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "senhaErrada");

        when(usuarioService.login(any(LoginRequestDTO.class)))
                .thenThrow(new SenhaInvalidaException("Senha inválida. Tentativa 1 de 3."));

        mockMvc.perform(post("/api/usuario/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Senha inválida. Tentativa 1 de 3."));
    }

    @Test
    @DisplayName("Deve retornar 403 ao tentar login com conta bloqueada")
    void deveRetornar403QuandoContaBloqueada() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "qualquerSenha");

        when(usuarioService.login(any(LoginRequestDTO.class)))
                .thenThrow(new ContaBloqueadaException("Sua conta está bloqueada por excesso de tentativas. Procure o administrador."));

        mockMvc.perform(post("/api/usuario/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("Sua conta está bloqueada por excesso de tentativas. Procure o administrador."));
    }

    @Test
    @DisplayName("Deve retornar 403 ao logar e atingir o limite de 3 tentativas inválidas")
    void deveRetornar403AoBloqueiarNaTerceiraTentativa() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "senhaErrada");

        when(usuarioService.login(any(LoginRequestDTO.class)))
                .thenThrow(new ContaBloqueadaException("Conta bloqueada após 3 tentativas inválidas de login."));

        mockMvc.perform(post("/api/usuario/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("Conta bloqueada após 3 tentativas inválidas de login."));
    }

    @Test
    @DisplayName("Deve retornar 400 ao tentar login sem body")
    void deveRetornar400AoFazerLoginSemBody() throws Exception {
        mockMvc.perform(post("/api/usuario/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).login(any());
    }
}