package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * =====================================================================
 *  PONTO DE PARTIDA DA APLICAÇÃO
 * =====================================================================
 *  É aqui que tudo começa quando você dá "Run" ou roda "mvnw spring-boot:run".
 *
 *  O CAMINHO DE UMA REQUISIÇÃO (decore esta ordem!):
 *
 *     Postman/Navegador
 *          │  (JSON)
 *          ▼
 *     security/SecurityConfig ......... "porteiro": tem login? tem permissão?
 *          ▼
 *     controller/AlunoController ...... "garçom": recebe o pedido HTTP
 *          ▼
 *     service/AlunoService ............ "cozinheiro": aplica as regras
 *          ▼
 *     repository/AlunoRepository ...... "estoquista": fala com o banco
 *          ▼
 *     PostgreSQL (tabela aluno)
 *
 *  A resposta volta pelo mesmo caminho, ao contrário.
 *  Se der erro em qualquer ponto, a exceção "sobe" até o
 *  exception/GlobalExceptionHandler, que devolve um JSON de erro padrão.
 * =====================================================================
 */

// @SpringBootApplication junta 3 coisas:
//  1) @Configuration       -> esta classe pode ter configurações
//  2) @EnableAutoConfiguration -> o Spring configura sozinho banco, web, segurança... olhando as dependências do pom.xml
//  3) @ComponentScan       -> o Spring procura, neste pacote e nos subpacotes, todas as classes com
//                             @RestController, @Service, @Component, @Configuration... e cria os objetos delas.
//                             (Por isso todas as classes ficam dentro de com.example.demo)
@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		// Liga o servidor (Tomcat embutido, porta 8080), conecta no banco,
		// roda as migrations do Flyway e deixa a API pronta para receber requisições.
		SpringApplication.run(DemoApplication.class, args);
	}

}
