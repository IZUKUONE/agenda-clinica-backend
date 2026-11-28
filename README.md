# AgendaClínica — API (Spring Boot 4 · Java 21 · PostgreSQL)

## Rodando
```bash
docker compose up -d        # Postgres em localhost:5433
./mvnw spring-boot:run      # API em http://localhost:8080
```
Na primeira subida, os `DataLoader`s criam convênios, especialidades, clínicas, médicos e horários (30 dias úteis).
Não há usuário padrão: cada paciente cria a própria conta no site.

CORS liberado para `http://localhost:3000` (mude em `app.cors.allowed-origins`).

## Autenticação
O cadastro e o login devolvem um token. As rotas `/api/appointments/**` e `/api/patients/me` exigem o header
`Authorization: Bearer <token>` e cada paciente só vê as próprias consultas. Senhas são guardadas com PBKDF2.
A busca de médicos e horários é pública.

## Endpoints
| Método | Rota | Uso |
|---|---|---|
| GET | `/api/specialties` · `/api/health-insurances` · `/api/clinic-units` | filtros e cards da home |
| GET | `/api/doctors/available?type=IN_PERSON\|TELEHEALTH&specialty=&healthInsurance=&unit=&neighborhood=&city=` | busca com próximos horários |
| GET | `/api/doctors/{id}` | dados do profissional (tela de revisão) |
| GET | `/api/doctors/{id}/available-dates?limit=3` | dias livres (remarcar) |
| GET | `/api/doctors/{id}/slots?date=2026-12-01` | horários livres do dia |
| POST | `/api/patients` | cadastro `{name, cpf, email, phone, birthDate, password}` → `{token, patient}` |
| POST | `/api/patients/login` | entrar `{email, password}` → `{token, patient}` |
| POST | `/api/patients/logout` | encerra a sessão |
| GET | `/api/patients/me` | dados do paciente logado |
| GET | `/api/appointments` | Minha agenda (calendário e lista) |
| POST | `/api/appointments` | confirmar consulta `{doctorId, date, time, type, healthInsurance}` |
| PATCH | `/api/appointments/{id}/reschedule` | remarcar `{date, time}` (uma transação; mantém a atual se o novo estiver ocupado) |
| PATCH | `/api/appointments/{id}/cancel` | cancelar (libera o horário e mantém no histórico) |

Status: `SCHEDULED` (agendada, usada em teleconsulta), `CONFIRMED`, `COMPLETED`, `CANCELLED`.
Consulta ativa cuja data já passou é devolvida como `COMPLETED`.

Erros vêm como `{ "status": 409, "message": "Esse horário acabou de ser ocupado. Escolha outro horário." }`.
Reserva simultânea do mesmo horário é protegida pelo `@Version` de `TimeSlot` (vira 409).

## Pendências conhecidas
- Autenticação simples (token por sessão, um por paciente: entrar em outro aparelho encerra o anterior). Não há recuperação de senha nem verificação de e-mail.
- Os horários são gerados só no primeiro start; depois de ~30 dias úteis será preciso gerar novos.
