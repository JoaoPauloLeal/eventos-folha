package dev.joaoleal.folha;

import java.util.List;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DespachoTest {
    @Test void falhaNoBrokerMantemEventoPendente() {
        var db=mock(JdbcTemplate.class);
        var fila=mock(RabbitTemplate.class);
        when(db.queryForList(anyString(),eq(String.class))).thenReturn(List.of("lote-1"));
        doThrow(new IllegalStateException("offline")).when(fila)
            .convertAndSend(eq(""),eq(Filas.NOME),eq("lote-1"),any(CorrelationData.class));
        assertThrows(IllegalStateException.class,()->new Despacho(db,fila).enviar());
        verify(db,never()).update(anyString(),any(String.class));
    }
}
