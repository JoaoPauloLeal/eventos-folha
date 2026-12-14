package dev.joaoleal.folha;

import java.util.concurrent.TimeUnit;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("api & !teste")
class Despacho {
    private final JdbcTemplate db;
    private final RabbitTemplate fila;
    Despacho(JdbcTemplate db, RabbitTemplate fila) { this.db=db; this.fila=fila; }

    @Scheduled(fixedDelay = 1500)
    void enviar() throws Exception {
        var pendentes = db.queryForList(
            "select chave from evento where estado='PENDENTE' order by criado limit 30", String.class);
        for (String chave : pendentes) {
            var recibo = new CorrelationData();
            fila.convertAndSend("", Filas.NOME, chave, recibo);
            if (recibo.getFuture().get(4, TimeUnit.SECONDS).isAck() && recibo.getReturned()==null) {
                // Um consumidor rápido já pode ter finalizado o crédito.
                db.update("update evento set estado='ENVIADO' where chave=? and estado='PENDENTE'", chave);
            }
        }
    }
}
