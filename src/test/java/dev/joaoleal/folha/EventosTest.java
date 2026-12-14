package dev.joaoleal.folha;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.rabbitmq.listener.simple.auto-startup=false","spring.datasource.url=jdbc:h2:mem:folha;MODE=PostgreSQL"})
@ActiveProfiles({"api","worker","teste"})
@AutoConfigureMockMvc
class EventosTest {
    @Autowired MockMvc api;
    @Autowired Credito worker;
    @Autowired JdbcTemplate db;
    static final String VALIDO = """
        {"chave":"lote-001","matricula":"X42","competencia":"2026-10","centavos":12590}
        """;
    @BeforeEach void limpar() {
        db.update("delete from lancamento");
        db.update("delete from evento");
    }

    void postar(String corpo, int codigo) throws Exception {
        api.perform(post("/api/eventos").contentType("application/json").content(corpo))
           .andExpect(status().is(codigo));
    }
    @Test void mesmaChaveMesmosDados() throws Exception {
        postar(VALIDO, 202); postar(VALIDO, 200);
        assertEquals(1,db.queryForObject("select count(*) from evento",Integer.class));
    }
    @Test void conflito() throws Exception {
        postar(VALIDO,202); postar(VALIDO.replace("12590","12600"),409);
    }
    @Test void dadosInvalidos() throws Exception {
        postar(VALIDO.replace("12590","-1"),400);
        postar(VALIDO.replace("2026-10","2026-13"),400);
        postar(VALIDO.replace("lote-001",""),400);
    }
    @Test void reentregaNaoDuplicaCredito() throws Exception {
        postar(VALIDO,202);
        worker.processar("lote-001"); worker.processar("lote-001");
        assertEquals(12590, db.queryForObject("select sum(centavos) from lancamento",Long.class));
        api.perform(get("/api/eventos")).andExpect(jsonPath("$[0].estado").value("PROCESSADO"));
    }
    @Test void semEventoNaoHaCredito() {
        assertThrows(org.springframework.dao.EmptyResultDataAccessException.class,()-> worker.processar("inexistente"));
        assertEquals(0,db.queryForObject("select count(*) from lancamento",Integer.class));
    }
}
