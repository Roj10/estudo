package com.example.demo.repository;

import com.example.demo.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/*
 * =====================================================================
 *  REPOSITORY DE USUARIO
 * =====================================================================
 *  Além dos métodos prontos do JpaRepository (save, findAll, findById...),
 *  aqui criamos métodos NOVOS só escrevendo o NOME certo.
 *  O Spring Data lê o nome e gera o SQL sozinho ("query methods"):
 *
 *   findByEmail(email)   -> SELECT * FROM usuario WHERE email = ?
 *   existsByEmail(email) -> SELECT COUNT(*) > 0 FROM usuario WHERE email = ?
 *
 *  Regra do nome: findBy / existsBy / countBy + NomeDoAtributo (igual na entidade).
 *  Ex.: se quisesse buscar por perfil -> List<Usuario> findByPerfil(Perfil perfil);
 *
 *  Quem chama: UsuarioService, UsuarioDetailsService (login) e AdminInicial.
 * =====================================================================
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Optional = "pode vir um usuário OU vir vazio". Obriga quem chama a tratar o "não achou".
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
