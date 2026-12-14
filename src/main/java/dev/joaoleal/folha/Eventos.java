package dev.joaoleal.folha;

import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/eventos")
@Profile("api")
class Eventos {
    private final JdbcTemplate db;
    Eventos(JdbcTemplate db) { this.db = db; }

    @PostMapping
    ResponseEntity<Map<String,String>> registrar(@Valid @RequestBody Entrada e) {
        try {
            // A linha pendente também é a caixa de saída. Uma gravação basta.
            db.update("insert into evento (chave,competencia,matricula,centavos) values (?,?,?,?)",
                e.chave(), e.competencia(), e.matricula(), e.centavos());
            return ResponseEntity.accepted().body(Map.of("resultado","RECEBIDO"));
        } catch (DuplicateKeyException repetida) {
            Entrada original = db.queryForObject("select * from evento where chave=?",
                (r,i) -> new Entrada(r.getString("chave"),r.getString("competencia"),
                    r.getString("matricula"),r.getLong("centavos")), e.chave());
            return e.equals(original)
                ? ResponseEntity.ok(Map.of("resultado","JA_RECEBIDO"))
                : ResponseEntity.status(409).body(Map.of("resultado","CHAVE_EM_CONFLITO"));
        }
    }

    record Item(String chave, String competencia, String matricula, long centavos, String estado) {}
    @GetMapping
    List<Item> recentes() {
        return db.query("select * from evento order by criado desc, chave limit 50",
            (r,i) -> new Item(r.getString("chave"),r.getString("competencia"),
                r.getString("matricula"),r.getLong("centavos"),r.getString("estado")));
    }
}
