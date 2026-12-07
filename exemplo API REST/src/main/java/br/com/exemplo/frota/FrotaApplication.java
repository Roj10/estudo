// "package" diz em qual pasta/pacote esta classe está.
// Todas as outras pastas (controller, service...) ficam DENTRO deste pacote,
// senão o Spring não as encontra.
package br.com.exemplo.frota;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication = "esta é a classe principal".
// Ela liga tudo: procura os controllers, services, repositories e configurações
// que estão neste pacote e nos subpacotes, conecta no banco e roda o Flyway.
@SpringBootApplication
public class FrotaApplication {

    // Ponto de partida do programa: é este método que você manda rodar na IDE.
    public static void main(String[] args) {
        // Sobe o servidor (Tomcat) na porta 8080 e deixa a API no ar.
        SpringApplication.run(FrotaApplication.class, args);
    }
}
