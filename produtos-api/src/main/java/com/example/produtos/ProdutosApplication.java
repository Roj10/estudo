package com.example.produtos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * PONTO DE PARTIDA DA APLICAÇÃO
 *
 * O CAMINHO DE UMA REQUISIÇÃO (as camadas):
 *
 *   Postman (JSON)
 *       ▼
 *   controller/ProdutoController ... recebe o HTTP e devolve a resposta
 *       ▼
 *   service/ProdutoService ......... regras de negócio
 *       ▼
 *   repository/ProdutoRepository ... guarda e busca os dados (aqui: na MEMÓRIA)
 *
 * A resposta volta pelo mesmo caminho, ao contrário.
 * Erros sobem até o exception/GlobalExceptionHandler, que devolve um JSON padrão.
 */
@SpringBootApplication
public class ProdutosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProdutosApplication.class, args);
    }
}
