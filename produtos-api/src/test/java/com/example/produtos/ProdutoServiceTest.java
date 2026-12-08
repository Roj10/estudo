package com.example.produtos;

import com.example.produtos.dto.ProdutoRequestDTO;
import com.example.produtos.dto.ProdutoResponseDTO;
import com.example.produtos.exception.RecursoNaoEncontradoException;
import com.example.produtos.exception.RegraNegocioException;
import com.example.produtos.repository.ProdutoRepository;
import com.example.produtos.service.ProdutoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Testa as regras do Service usando o Repository de verdade
 * (como ele guarda tudo na memória, não precisa de banco nem de mock).
 * Padrão: preparar -> agir -> conferir.
 */
class ProdutoServiceTest {

    private ProdutoService service;

    @BeforeEach // roda antes de CADA teste: começa sempre com a "memória" vazia
    void preparar() {
        service = new ProdutoService(new ProdutoRepository());
    }

    private ProdutoRequestDTO dto(String nome, String preco, int quantidade) {
        ProdutoRequestDTO dto = new ProdutoRequestDTO();
        dto.setNome(nome);
        dto.setPreco(new BigDecimal(preco));
        dto.setQuantidade(quantidade);
        return dto;
    }

    @Test
    void salvarDeveGerarId() {
        ProdutoResponseDTO criado = service.salvar(dto("Teclado", "150.90", 10));

        assertEquals(1L, criado.getId());
        assertEquals("Teclado", criado.getNome());
    }

    @Test
    void naoDeveSalvarNomeRepetido() {
        service.salvar(dto("Teclado", "150.90", 10));

        assertThrows(RegraNegocioException.class, () -> service.salvar(dto("teclado", "99.00", 1)));
    }

    @Test
    void buscarInexistenteDeveLancar404() {
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void excluirDeveRemover() {
        ProdutoResponseDTO criado = service.salvar(dto("Mouse", "50.00", 5));

        service.excluir(criado.getId());

        assertTrue(service.listar().isEmpty());
    }
}
