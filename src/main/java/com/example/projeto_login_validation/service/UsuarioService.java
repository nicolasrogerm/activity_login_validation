package com.example.projeto_login_validation.service;

import com.example.projeto_login_validation.dto.CadastroRequestDTO;
import com.example.projeto_login_validation.dto.LoginRequestDTO;
import com.example.projeto_login_validation.dto.LoginResponseDTO;
import com.example.projeto_login_validation.exception.ContaBloqueadaException;
import com.example.projeto_login_validation.exception.SenhaInvalidaException;
import com.example.projeto_login_validation.exception.UsuarioNaoEncontradoException;
import com.example.projeto_login_validation.model.UsuarioModel;
import com.example.projeto_login_validation.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void cadastrar(CadastroRequestDTO dto) {
        if (usuarioRepository.findByEmail(dto.email()).isPresent()) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        }

        UsuarioModel usuario = new UsuarioModel();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuario.setRole(dto.role());

        usuario.setTentativasDeLoginFalhas(0);
        usuario.setContaBloqueada(false);

        usuarioRepository.save(usuario);
    }

    public LoginResponseDTO login(LoginRequestDTO dto) {
        UsuarioModel usuario = usuarioRepository.findByEmail(dto.email())
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado com o e-mail informado."));

        if (usuario.isContaBloqueada()) {
            throw new ContaBloqueadaException("Sua conta está bloqueada por excesso de tentativas. Procure o administrador.");
        }

        if (passwordEncoder.matches(dto.senha(), usuario.getSenha())) {
            usuario.setTentativasDeLoginFalhas(0);
            usuarioRepository.save(usuario);

            return new LoginResponseDTO(
                    usuario.getNome(),
                    usuario.getRole(),
                    "Login realizado com sucesso!"
            );
        } else {
            int tentativas = usuario.getTentativasDeLoginFalhas() + 1;
            usuario.setTentativasDeLoginFalhas(tentativas);

            if (tentativas >= 3) {
                usuario.setContaBloqueada(true);
                usuarioRepository.save(usuario);
                throw new ContaBloqueadaException("Conta bloqueada após 3 tentativas inválidas de login.");
            }

            usuarioRepository.save(usuario);
            throw new SenhaInvalidaException("Senha inválida. Tentativa " + tentativas + " de 3.");
        }
    }
}
