package com.example.produtos.repository;

import com.example.produtos.entity.Produto;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/*
 * =====================================================================
 *  REPOSITORY (persistência)  ->  guarda e busca os produtos
 * =====================================================================
 *  SEM BANCO DE DADOS: os produtos ficam num Map na MEMÓRIA.
 *    chave = id do produto, valor = o produto
 *  Quando a aplicação para, os dados SOMEM (comportamento esperado).
 *
 *  Repare que os métodos têm os MESMOS NOMES de um JpaRepository
 *  (save, findAll, findById, delete). Assim, se um dia trocar por banco
 *  de verdade, o Service não precisa mudar: só esta camada muda.
 *  -> esse é o benefício da arquitetura em camadas.
 *
 *  Quem chama: SOMENTE o ProdutoService.
 * =====================================================================
 */
@Repository // o Spring cria UM objeto desta classe e entrega para quem pedir
public class ProdutoRepository {

    // ConcurrentHashMap: um Map seguro quando várias requisições chegam ao mesmo tempo
    private final Map<Long, Produto> dados = new ConcurrentHashMap<>();

    // Contador que gera os ids (faz o papel do BIGSERIAL/IDENTITY do banco)
    private final AtomicLong sequencia = new AtomicLong(0);

    // Salvar: se não tem id é NOVO (gera id) - "INSERT"; se já tem id, substitui - "UPDATE"
    public Produto save(Produto produto) {
        if (produto.getId() == null) {
            produto.setId(sequencia.incrementAndGet()); // 1, 2, 3...
        }
        dados.put(produto.getId(), produto);
        return produto;
    }

    // Listar todos, ordenados por id - "SELECT * FROM produto"
    public List<Produto> findAll() {
        List<Produto> lista = new ArrayList<>(dados.values());
        lista.sort(Comparator.comparing(Produto::getId));
        return lista;
    }

    // Buscar por id - Optional = "pode vir um produto ou vir vazio"
    public Optional<Produto> findById(Long id) {
        return Optional.ofNullable(dados.get(id));
    }

    // Excluir - "DELETE FROM produto WHERE id = ?"
    public void delete(Produto produto) {
        dados.remove(produto.getId());
    }

    // Já existe produto com este nome? (ignora maiúsculas/minúsculas)
    public boolean existsByNomeIgnoreCase(String nome) {
        return dados.values().stream().anyMatch(p -> p.getNome().equalsIgnoreCase(nome));
    }

    // Já existe OUTRO produto (id diferente) com este nome? (usado no PUT)
    public boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id) {
        return dados.values().stream()
                .anyMatch(p -> p.getNome().equalsIgnoreCase(nome) && !p.getId().equals(id));
    }
}
