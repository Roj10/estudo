package com.example.demo.service;

import com.example.demo.dto.UsuarioRequestDTO;
import com.example.demo.dto.UsuarioResponseDTO;
import com.example.demo.entity.Perfil;
import com.example.demo.entity.Usuario;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.exception.RegraNegocioException;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/*
 * =====================================================================
 *  SERVICE DE USUÁRIO  ->  regras de cadastro e perfis
 * =====================================================================
 *  REGRAS DE NEGÓCIO DAQUI:
 *   1) Não pode haver dois usuários com o mesmo e-mail (-> 409 Conflict)
 *   2) E-mail é guardado sempre em minúsculo e sem espaços
 *      ("Maria@Escola.com " vira "maria@escola.com")
 *   3) A senha NUNCA é salva pura: vira hash BCrypt
 *   4) Cadastro público sempre cria perfil USER
 *
 *  QUEM CHAMA:
 *   - UsuarioController (registro, /me, listar, trocar perfil)
 *   - security/AdminInicial (cria o primeiro ADMIN ao iniciar)
 * =====================================================================
 */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    // PasswordEncoder = quem transforma senha em hash. O objeto (BCrypt) é
    // criado no SecurityConfig (método passwordEncoder) e injetado aqui.
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------------------------------------------------------------
    // CADASTRO PÚBLICO (POST /usuarios/registro)
    // Recebe o DTO e cria SEMPRE com perfil USER.
    // ---------------------------------------------------------------
    @Transactional
    public UsuarioResponseDTO registrar(UsuarioRequestDTO dto) {
        Usuario criado = criar(dto.getNome(), dto.getEmail(), dto.getSenha(), Perfil.USER);
        return UsuarioResponseDTO.de(criado); // devolve sem a senha
    }

    // ---------------------------------------------------------------
    // CRIAR USUÁRIO (usado pelo registro e pelo AdminInicial)
    // ---------------------------------------------------------------
    @Transactional
    public Usuario criar(String nome, String email, String senha, Perfil perfil) {
        String emailNormalizado = normalizarEmail(email);

        // REGRA: e-mail não pode repetir. Se já existe, lança exceção -> 409.
        if (repository.existsByEmail(emailNormalizado)) {
            throw new RegraNegocioException("Já existe um usuário com o e-mail " + emailNormalizado);
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome.trim());
        usuario.setEmail(emailNormalizado);
        // encode("senha123") -> "$2a$10$..."  (hash; cada vez gera um diferente, por causa do "sal")
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setPerfil(perfil);
        return repository.save(usuario); // INSERT INTO usuario ...
    }

    // ---------------------------------------------------------------
    // BUSCAR PELO E-MAIL (usado no GET /usuarios/me)
    // O e-mail vem do LOGIN de quem fez a requisição (não do JSON).
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorEmail(String email) {
        Usuario usuario = repository.findByEmail(normalizarEmail(email))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
        return UsuarioResponseDTO.de(usuario);
    }

    // LISTAR TODOS (GET /usuarios, só ADMIN)
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listar() {
        return repository.findAll().stream().map(UsuarioResponseDTO::de).toList();
    }

    // ---------------------------------------------------------------
    // TROCAR PERFIL (PATCH /usuarios/{id}/perfil, só ADMIN)
    // Ex.: promover a Maria de USER para ADMIN.
    // ---------------------------------------------------------------
    @Transactional
    public UsuarioResponseDTO alterarPerfil(Long id, Perfil perfil) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário com id " + id + " não encontrado"));
        usuario.setPerfil(perfil);
        return UsuarioResponseDTO.de(repository.save(usuario)); // UPDATE
    }

    // static = pode ser chamado sem objeto: UsuarioService.normalizarEmail(...)
    // (o UsuarioDetailsService e o AdminInicial também usam, para o login bater)
    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
