create table if not exists evento (
  chave varchar(64) primary key,
  competencia varchar(7) not null,
  matricula varchar(24) not null,
  centavos bigint not null check(centavos > 0),
  criado timestamp with time zone default current_timestamp not null,
  estado varchar(16) not null default 'PENDENTE'
    check(estado in ('PENDENTE','ENVIADO','PROCESSADO','RECUSADO'))
);
create index if not exists idx_pendentes on evento(estado, criado);
create table if not exists lancamento (
  evento varchar(64) primary key references evento(chave),
  centavos bigint not null,
  registrado timestamp with time zone default current_timestamp not null
);
