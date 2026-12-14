# Eventos de folha • Java 21

Como impedir um crédito em duplicidade se a conexão cair logo depois do envio? Este laboratório usa dados fictícios para explorar essa falha. A aplicação trata a chave da operação como parte do contrato e registra valores em centavos.

```mermaid
flowchart LR
  Angular -->|POST| API
  API -->|evento pendente| PG[(PostgreSQL)]
  PG --> Despacho -->|chave| RabbitMQ
  RabbitMQ --> Worker -->|transação| PG
  RabbitMQ -->|tentativas esgotadas| Falhas
```

## Teste em três minutos após o build

Com Docker Compose, use uma senha temporária local. No PowerShell, execute `$env:DEMO_PASS=[guid]::NewGuid().ToString()` ou, no Bash, `export DEMO_PASS=$(openssl rand -hex 18)`. Execute `docker compose up --build`. A API e o consumidor usam a mesma imagem, com perfis independentes.

1. Acesse [o painel](http://localhost:8080) e selecione **Novo crédito**. Aguarde o estado PROCESSADO.
2. Use **Reenviar último**. A lista deve continuar com uma linha.
3. Pare o consumidor com `docker compose stop worker`. Crie outra entrada e observe ENVIADO. Execute `docker compose start worker` e confira a recuperação.
4. Explore o [OpenAPI](http://localhost:8080/docs). Encerre o ambiente descartável com `docker compose down -v`.

```json
{"chave":"lote-001","matricula":"X42","competencia":"2026-10","centavos":12590}
```

Envie esse JSON a `POST /api/eventos`. Na primeira execução a resposta é 202. Ao repetir os mesmos dados, 200. Alterar o valor sem trocar a chave resulta em 409. Mês inválido ou valor negativo retorna 400.

## Decisões e limites

A própria linha PENDENTE funciona como caixa de saída. Uma interrupção entre a confirmação do broker e a atualização do estado pode produzir entregas repetidas. O consumidor serializa o lançamento com bloqueio de linha e chave primária única. O lançamento e a mudança de estado estão na mesma transação. A atualização do publicador preserva o estado se o consumidor já concluiu.

A fila de falhas recebe mensagens após três tentativas. A análise e o reprocessamento dessa fila são manuais. A chave precisa ser reutilizada pelo cliente. Duas chaves distintas representam dois créditos. Uma implantação real exigiria autenticação, auditoria de acesso, retenção, monitoramento da fila e particionamento da busca de pendências entre réplicas.

## Verificação

`mvn verify` executa testes HTTP e de persistência com H2, além da simulação de falha do broker com Mockito. Com Docker ativo, Testcontainers exercita PostgreSQL e RabbitMQ. Em `web/`, execute `npm ci` e `npm run build` com Node 24 para compilar o painel Angular.

[Portfólio de João Paulo Leal](https://joaopauloleal.github.io/) · Projeto demonstrativo desenvolvido com assistência de IA. Sem código de empregadores.
