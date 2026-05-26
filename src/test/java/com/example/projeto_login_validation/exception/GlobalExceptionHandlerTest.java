package com.example.projeto_login_validation.exception;

import com.example.projeto_login_validation.controller.UsuarioController;
import com.example.projeto_login_validation.dto.LoginRequestDTO;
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
import org.springframework.transaction.CannotCreateTransactionException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UsuarioService usuarioService;

    private static final String LOGIN_URL = "/api/usuario/login";
    private static final String CADASTRO_URL = "/api/usuario/cadastro";

    @Test
    @DisplayName("Deve retornar 400 com mapa de erros ao violar Bean Validation")
    void deveRetornar400ComMapaDeErrosDeValidacao() throws Exception {
        String jsonInvalido = "{}";

        mockMvc.perform(post(CADASTRO_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isMap());
    }

    @Test
    @DisplayName("Deve retornar 400 ao lançar IllegalArgumentException")
    void deveRetornar400ParaIllegalArgumentException() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "senha123");

        when(usuarioService.login(any())).thenThrow(new IllegalArgumentException("Argumento inválido."));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Argumento inválido."));
    }

    @Test
    @DisplayName("Deve retornar 404 ao lançar UsuarioNaoEncontradoException")
    void deveRetornar404ParaUsuarioNaoEncontradoException() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "senha123");

        when(usuarioService.login(any()))
                .thenThrow(new UsuarioNaoEncontradoException("Usuário não encontrado com o e-mail informado."));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Usuário não encontrado com o e-mail informado."));
    }

    @Test
    @DisplayName("Deve retornar 401 ao lançar SenhaInvalidaException")
    void deveRetornar401ParaSenhaInvalidaException() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "senhaErrada");

        when(usuarioService.login(any()))
                .thenThrow(new SenhaInvalidaException("Senha inválida. Tentativa 1 de 3."));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Senha inválida. Tentativa 1 de 3."));
    }

    @Test
    @DisplayName("Deve retornar 403 ao lançar ContaBloqueadaException")
    void deveRetornar403ParaContaBloqueadaException() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "qualquerSenha");

        when(usuarioService.login(any()))
                .thenThrow(new ContaBloqueadaException("Sua conta está bloqueada por excesso de tentativas. Procure o administrador."));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("Sua conta está bloqueada por excesso de tentativas. Procure o administrador."));
    }

    @Test
    @DisplayName("Deve retornar 500 com mensagem amigável ao lançar CannotCreateTransactionException")
    void deveRetornar500ParaCannotCreateTransactionException() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "senha123");

        when(usuarioService.login(any()))
                .thenThrow(new CannotCreateTransactionException("Conexão recusada"));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.erro")
                        .value("Não foi possível estabelecer conexão com o banco de dados. Tente novamente mais tarde."));
    }

    @Test
    @DisplayName("Deve retornar 500 com mensagem genérica ao lançar Exception inesperada")
    void deveRetornar500ParaExceptionGenerica() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "senha123");

        when(usuarioService.login(any()))
                .thenThrow(new RuntimeException("Erro inesperado no servidor"));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.erro").value("Ocorreu um erro interno inesperado no servidor."));
    }

    @Test
    @DisplayName("Deve responder em JSON para todos os erros tratados")
    void deveResponderEmJsonParaTodosOsErros() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO("joao@email.com", "senhaErrada");

        when(usuarioService.login(any()))
                .thenThrow(new SenhaInvalidaException("Senha inválida. Tentativa 2 de 3."));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}