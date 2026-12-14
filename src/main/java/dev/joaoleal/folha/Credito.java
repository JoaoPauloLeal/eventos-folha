package dev.joaoleal.folha;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("worker")
class Credito {
    private final JdbcTemplate db;
    Credito(JdbcTemplate db) { this.db=db; }

    @RabbitListener(queues=Filas.NOME)
    @Transactional
    public void processar(String chave) {
        var estado = db.queryForObject("select estado from evento where chave=? for update",
            String.class, chave);
        if ("PROCESSADO".equals(estado)) return;
        db.update("insert into lancamento (evento,centavos) select chave,centavos from evento where chave=?",chave);
        db.update("update evento set estado='PROCESSADO' where chave=?",chave);
    }
}
