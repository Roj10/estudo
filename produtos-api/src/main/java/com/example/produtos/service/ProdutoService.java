package com.example.produtos.service;

import com.example.produtos.dto.ProdutoRequestDTO;
import com.example.produtos.dto.ProdutoResponseDTO;
import com.example.produtos.entity.Produto;
import com.example.produtos.exception.RecursoNaoEncontradoException;
import com.example.produtos.exception.RegraNegocioException;
import com.example.produtos.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/*
 * =====================================================================
 *  SERVICE (regras de negócio)
 * =====================================================================
 *  DE ONDE VÊM OS DADOS: do ProdutoController (DTO já validado + id da URL).
 *
 *  O QUE FAZ:
 *   1) Converte DTO -> Entidade
 *   2) Aplica as REGRAS:
 *        - não pode ter dois produtos com o mesmo nome      -> 409
 *        - produto tem que existir para buscar/editar/excluir -> 404
 *   3) Chama o Repository
 *   4) Converte Entidade -> ResponseDTO
 *
 *  NÃO sabe nada de HTTP: quando algo dá errado, só LANÇA uma exceção
 *  e o GlobalExceptionHandler decide o status.
 * =====================================================================
 */
@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    // Injeção de dependência: o Spring entrega o Repository pronto (não usamos "new")
    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    // CREATE - POST /produtos
    public ProdutoResponseDTO salvar(ProdutoRequestDTO dto) {
        String nome = dto.getNome().trim();
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioException("Já existe um produto com o nome " + nome);
        }
        Produto produto = new Produto();
        preencher(produto, dto);
        return ProdutoResponseDTO.de(repository.save(produto));
    }

    // READ (todos) - GET /produtos
    public List<ProdutoResponseDTO> listar() {
        return repository.findAll().stream()
                .map(ProdutoResponseDTO::de)   // cada Produto vira um DTO
                .toList();
    }

    // READ (um) - GET /produtos/{id}
    public ProdutoResponseDTO buscarPorId(Long id) {
        return ProdutoResponseDTO.de(buscarEntidade(id));
    }

    // UPDATE - PUT /produtos/{id}
    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {
        Produto produto = buscarEntidade(id);                         // 404 se não existir
        String nome = dto.getNome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {    // outro produto com o mesmo nome?
            throw new RegraNegocioException("Já existe um produto com o nome " + nome);
        }
        preencher(produto, dto);
        return ProdutoResponseDTO.de(repository.save(produto));
    }

    // DELETE - DELETE /produtos/{id}
    public void excluir(Long id) {
        Produto produto = buscarEntidade(id);                         // 404 se não existir
        repository.delete(produto);
    }

    // Auxiliar: busca ou lança 404 (orElseThrow = "se não achar, lança esta exceção")
    private Produto buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto com id " + id + " não encontrado"));
    }

    // Auxiliar: copia os dados do DTO para a entidade (usado no POST e no PUT)
    private void preencher(Produto produto, ProdutoRequestDTO dto) {
        produto.setNome(dto.getNome().trim());
        produto.setPreco(dto.getPreco());
        produto.setQuantidade(dto.getQuantidade());
    }
}
