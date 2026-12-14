package dev.joaoleal.folha;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class Filas {
    static final String NOME = "folha.creditos";
    @Bean Queue creditos() {
        return QueueBuilder.durable(NOME).deadLetterExchange("")
            .deadLetterRoutingKey(NOME+".falhas").build();
    }
    @Bean Queue falhas() { return QueueBuilder.durable(NOME+".falhas").build(); }
}
