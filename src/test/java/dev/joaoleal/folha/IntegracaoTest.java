package dev.joaoleal.folha;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;
import org.testcontainers.containers.*;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.junit.jupiter.Container;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@ActiveProfiles({"api","worker"})
class IntegracaoTest {
    @Container static PostgreSQLContainer<?> sql=new PostgreSQLContainer<>("postgres:16-alpine");
    @Container static RabbitMQContainer amqp=new RabbitMQContainer("rabbitmq:4-alpine");
    @DynamicPropertySource static void configurar(DynamicPropertyRegistry props) {
        props.add("spring.datasource.url",sql::getJdbcUrl);
        props.add("spring.datasource.username",sql::getUsername);
        props.add("spring.datasource.password",sql::getPassword);
        props.add("spring.rabbitmq.host",amqp::getHost);
        props.add("spring.rabbitmq.port",amqp::getAmqpPort);
        props.add("spring.rabbitmq.username",amqp::getAdminUsername);
        props.add("spring.rabbitmq.password",amqp::getAdminPassword);
    }
    @Autowired Eventos eventos;
    @Autowired JdbcTemplate db;
    @Test void daEntradaAoLancamento() {
        var e = new Entrada("test-42","2026-01","M1",3020);
        eventos.registrar(e); eventos.registrar(e);
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
            assertEquals(3020L,db.queryForObject("select sum(centavos) from lancamento",Long.class)));
    }
}
