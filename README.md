# AgendaClínica — API

API do agendamento de consultas. O fluxo coberto é:

**busca de profissional → escolha de horário → confirmação → acompanhamento, remarcação ou cancelamento**

O catálogo piloto cobre profissionais e unidades de Petrolina. A arquitetura em camadas mantém rotas, regras de negócio, acesso a dados e segurança em pacotes separados para facilitar a evolução.

## Stack e estrutura

- Java 21 / Spring Boot 4.2 (Spring Web, Spring Data JPA e Validation)
- PostgreSQL com Hibernate (`ddl-auto=update`; sem migrações versionadas por enquanto)
- Sessão por token Bearer e hash de senha PBKDF2
- Rotas em `/api`

```text
src/main/java/com/agendaclinica/agenda_clinica_api/
  config/        CORS, carga do catálogo e dos horários, renovação da agenda e migração de dados
  controller/    endpoints por recurso
  dto/           contratos de entrada e saída
  exception/     tratamento padronizado de erros
  model/         pacientes, profissionais, unidades, convênios, horários e consultas
  repository/    acesso a dados (Spring Data JPA)
  security/      hash de senha, proteção de dados pessoais, CPF e limite de tentativas
  service/       regras de negócio
src/main/resources/application.properties
```

## Ambiente local (Windows PowerShell)

**Pré-requisitos:** Java 21 e Docker Desktop com Docker Compose. Instale e inicie o Docker Desktop antes de continuar; não é necessário instalar o Maven (o projeto usa o `mvnw`) nem o PostgreSQL diretamente no Windows.

1. Na raiz do projeto, inicie o banco e aguarde o contêiner ficar de pé:

```powershell
docker compose up -d
docker compose ps
```

O Compose cria o banco `agendaclinica` (usuário e senha `agenda`, somente para desenvolvimento local) e o expõe apenas em `127.0.0.1`, na porta **5433**, para não conflitar com um PostgreSQL já instalado na 5432. Se essa porta estiver ocupada, altere a porta no `docker-compose.yml` **e** a porta de `SPRING_DATASOURCE_URL`, depois execute `docker compose up -d` novamente. Os dados ficam no volume Docker `pgdata` e persistem entre reinicializações e recriações do contêiner.

2. Inicie a API:

```powershell
.\mvnw spring-boot:run
```

Na primeira inicialização a API cria as tabelas, os convênios e as especialidades, o catálogo piloto (24 profissionais e 7 unidades de Petrolina) e os horários dos próximos 30 dias. Verificação de saúde: `http://localhost:8080/api/health`.

### Variáveis de ambiente

Todas têm valor padrão para desenvolvimento local. Em produção, defina pelo menos o banco, o CORS e o `APP_DATA_SECRET`.

| Variável | Padrão | Uso |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5433/agendaclinica` | URL do banco no formato **JDBC** (o `postgres://...` que alguns provedores mostram precisa ser convertido) |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | `agenda` / `agenda` | credenciais do banco |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:3000,http://127.0.0.1:3000` | origens do front-end, separadas por vírgula; sem barra final e sem curinga |
| `APP_DATA_SECRET` | chave de desenvolvimento | protege os dados pessoais; use um texto longo e aleatório e **guarde uma cópia** |
| `APP_SESSION_TTL_HOURS` | `168` | validade da sessão em horas |
| `APP_SEED_DEMO_CATALOG` | `true` | cria o catálogo de profissionais; `false` para um banco sem médicos |
| `APP_SEED_DEMO_PATIENT` | `false` | cria uma paciente fictícia com consultas de exemplo |
| `APP_SLOTS_AUTO_RENEW` | `true` | renova os horários automaticamente |
| `APP_SLOTS_HORIZON_DAYS` | `30` | quantos dias à frente a agenda é mantida |
| `DDL_AUTO` | `update` | modo de atualização do esquema do Hibernate |
| `PORT` | `8080` | porta da API |

### Gerenciar o banco

```powershell
docker compose logs -f db  # acompanhar logs; Ctrl+C interrompe apenas a visualização
docker compose stop        # parar o banco, mantendo o contêiner e os dados
docker compose up -d       # iniciar novamente
docker compose down        # remover o contêiner e a rede, mantendo o volume de dados
```

Não use `docker compose down -v` se quiser preservar os dados: essa opção remove também o volume do banco. As variáveis `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD` do Compose inicializam apenas um volume vazio; alterá-las depois não modifica um banco já existente.

## Recursos

| Recurso | Rotas principais | Acesso |
|---|---|---|
| Saúde | `GET /api/health` | público |
| Conta do paciente | `POST /api/patients` (cadastro), `POST /api/patients/login`, `POST /api/patients/logout`, `GET /api/patients/me` | cadastro e login públicos; demais com sessão |
| Catálogos | `GET /api/health-insurances`, `GET /api/specialties`, `GET /api/clinic-units` | público |
| Profissionais e horários | `GET /api/doctors/available`, `GET /api/doctors/{id}`, `GET /api/doctors/{id}/slots?date=`, `GET /api/doctors/{id}/available-dates?limit=` | público |
| Consultas | `GET /api/appointments`, `POST /api/appointments`, `PATCH /api/appointments/{id}/reschedule`, `PATCH /api/appointments/{id}/cancel` | paciente autenticado, somente as próprias consultas |

Endpoints protegidos usam `Authorization: Bearer <token>`. O token é devolvido no cadastro e no login e expira conforme `APP_SESSION_TTL_HOURS`.

### Busca de disponibilidade

`GET /api/doctors/available` aceita os filtros opcionais `type` (`IN_PERSON`, o padrão, ou `TELEHEALTH`), `specialty`, `healthInsurance`, `unit`, `neighborhood` e `city`. Os filtros de local só valem para atendimento presencial.

A resposta lista apenas profissionais com pelo menos um horário livre a partir de amanhã, ordenados pela data mais próxima, cada um com os primeiros horários dessa data. Sem resultados, a API devolve `[]`, que o front-end exibe como "Nenhum horário encontrado".

### Consultas, estados e conflitos

Criar uma consulta:

```json
{
  "doctorId": 1,
  "date": "2026-12-01",
  "time": "09:00",
  "type": "IN_PERSON",
  "healthInsurance": "Unimed"
}
```

Remarcar usa apenas a nova data e o novo horário: `{ "date": "2026-12-02", "time": "10:30" }`.

- Estados: `SCHEDULED`, `CONFIRMED`, `COMPLETED` e `CANCELLED`. Consulta presencial nasce `CONFIRMED` e teleconsulta nasce `SCHEDULED`. Uma consulta ativa cujo horário já passou é exibida como `COMPLETED`.
- A API valida que o profissional atende no tipo escolhido e pelo convênio informado; caso contrário responde 400.
- Horário ocupado, inexistente ou que já passou responde 409. A reserva usa controle de concorrência (`@Version` e restrição de unicidade por profissional, data e hora), então duas pessoas não reservam o mesmo horário.
- Remarcar mantém o profissional, reserva o novo horário e libera o antigo na mesma transação; o horário atual só é liberado se a troca der certo. Não é possível "remarcar" para o mesmo horário.
- Cancelar libera o horário (ele volta a aparecer na busca) e mantém a consulta no histórico. Consulta já cancelada ou já realizada não pode ser alterada (409).
- O paciente só enxerga as próprias consultas; as de outras pessoas respondem 404.

### Agenda de horários e catálogo piloto

Os horários são gerados por profissional. Uma rotina executada ao iniciar a API e todos os dias às 03h30 mantém a agenda até `APP_SLOTS_HORIZON_DAYS` dias à frente, repetindo o padrão semanal de cada profissional (por exemplo, só terças e quintas, ou só sábados). Profissionais sem nenhum horário não são renovados.

O catálogo piloto tem 24 profissionais nas 12 especialidades, em 7 unidades de Petrolina (bairros Centro, Jardim Petrópolis, São Gonçalo, João de Deus, Maria Auxiliadora, Jatobá e Antônio Cassimiro). As agendas são variadas de propósito, com atendimento de manhã, à noite e aos sábados, início de agenda mais distante e semana inicial lotada. **Dermatologia fica sem nenhum horário** para servir de exemplo de busca sem resultado. As ruas e os números das unidades são fictícios.

Ao iniciar, a API também ajusta um banco já existente (unidades, cidade e registros profissionais) sem apagar dados nem duplicar profissionais.

### Segurança e dados pessoais

- **Senha:** hash PBKDF2 com 600 mil iterações e sal individual.
- **CPF:** aceita qualquer número com 11 dígitos (os dígitos verificadores não são conferidos) e é guardado somente como hash HMAC-SHA256, que não pode ser revertido. O hash impede duas contas com o mesmo CPF.
- **Nome, e-mail, telefone e data de nascimento:** criptografados com AES-256-GCM. O e-mail também tem um hash, usado para localizar a conta no login.
- **Token de sessão:** guardado como hash.
- **Limite de tentativas:** 5 erros de login em 15 minutos bloqueiam aquele IP e e-mail (429); o cadastro é limitado a 10 por hora por IP. O contador fica em memória, zera ao reiniciar e vale por instância.
- **Erros:** as respostas não expõem mensagens internas nem rastros da pilha.

O `APP_DATA_SECRET` é a chave que protege os dados pessoais. Sem ele definido, a API usa uma chave de desenvolvimento que está no código e registra um aviso no log, o que não protege nada em produção. Se o valor for perdido ou trocado, os dados já gravados não podem mais ser lidos. Dados anteriores à proteção são convertidos automaticamente na primeira inicialização.

## Testes

O projeto tem o teste de carregamento do contexto (`AgendaClinicaApiApplicationTests`). Como ele sobe a aplicação inteira, precisa do banco no ar:

```powershell
docker compose up -d
.\mvnw test
```

## Configuração do front-end

No projeto `agenda-clinica-front`, defina `NEXT_PUBLIC_API_URL=http://localhost:8080/api` (ou a URL implantada) em `.env.local`. Configure a origem correspondente em `APP_CORS_ALLOWED_ORIGINS` no back-end, exatamente como aparece no navegador.

## Publicar

A API tem `Dockerfile` na raiz e pode ser publicada em Render, Railway ou Fly.io, ou em uma VPS com `docker-compose.prod.yml`. Defina as variáveis da tabela acima, use a URL do banco no formato JDBC e mantenha HTTPS no endereço público, porque a API recebe CPF, senha e token. O health check é `/api/health`. Em planos gratuitos, a primeira requisição depois de um período sem uso pode levar cerca de 50 segundos. O passo a passo completo está no `DEPLOY.md`.

## Escopo não incluído

Tela ou rota de administração para cadastrar profissionais e horários reais, migrações versionadas (Flyway), backups automáticos do banco, recuperação de senha, envio de lembretes por e-mail ou WhatsApp, pagamentos e limite de tentativas compartilhado entre várias instâncias. A carga automática do catálogo cobre o piloto até que o cadastro real de profissionais seja definido.
