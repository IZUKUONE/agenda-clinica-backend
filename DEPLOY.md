# Como publicar o AgendaClínica

## Antes de tudo
- Defina a senha do banco e o endereço do front (CORS). Nunca suba `.env`/`.env.local` para o Git.
- Tudo em produção precisa de **HTTPS** (a API recebe CPF, senha e token). Se o front estiver em `https` e a API em `http`, o navegador bloqueia as chamadas.

## Opção A: front na Vercel + API/Postgres em Railway, Render ou Fly.io
**API (Dockerfile na raiz do back)** — variáveis de ambiente no painel:

| Variável | Valor |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://HOST:5432/BANCO` (formato **JDBC**; o `postgres://...` que o provedor mostra precisa ser convertido) |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | usuário e senha do Postgres |
| `APP_CORS_ALLOWED_ORIGINS` | `https://seu-front.vercel.app` (e seu domínio próprio, se houver) |
| `APP_DATA_SECRET` | texto longo e aleatório (32+ caracteres). Protege os dados pessoais. **Guarde uma cópia**: se for perdido ou trocado, os dados já gravados não podem mais ser lidos |
| `APP_SEED_DEMO_CATALOG` | `true` para manter os médicos de demonstração; `false` para banco só com dados reais |

- Health check: `/api/health`.
- A porta vem da variável `PORT` (já tratada).

**Front (Vercel)** — importe a pasta `agenda-clinica-front` e defina:
`NEXT_PUBLIC_API_URL=https://SUA-API/api`
> Essa variável é gravada **no build**. Se mudar a URL da API, faça um novo deploy do front.

## Opção B: VPS com Docker (back + banco)
```bash
cp .env.example .env        # edite os valores
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
```
A API fica em `127.0.0.1:8080`; coloque um proxy com HTTPS na frente (por exemplo Caddy, que emite certificado sozinho):
```
api.seudominio.com {
    reverse_proxy 127.0.0.1:8080
}
```
Para o front em contêiner, use o `Dockerfile` da pasta do front:
```bash
docker build --build-arg NEXT_PUBLIC_API_URL=https://api.seudominio.com/api -t agenda-front .
docker run -d --restart unless-stopped -p 127.0.0.1:3000:3000 agenda-front
```

## O que mudou no código para produção
- Configuração por variáveis de ambiente (banco, CORS, porta, validade da sessão, seeds).
- Sessão expira (padrão 7 dias, `APP_SESSION_TTL_HOURS`). Quem já estava logado precisa entrar de novo uma vez.
- Login: 5 erros em 15 min bloqueiam aquele IP+e-mail (429). Cadastro: 10 por hora por IP. O contador fica em memória (zera ao reiniciar e é por instância).
- Senhas novas usam PBKDF2 com 600 mil iterações; as antigas continuam funcionando.
- Paciente fictícia "Marlene" desligada por padrão (`APP_SEED_DEMO_PATIENT=true` para ligar).
- Agenda renovada automaticamente (diariamente e ao iniciar) até 30 dias à frente (`APP_SLOTS_AUTO_RENEW`, `APP_SLOTS_HORIZON_DAYS`).
- `docker-compose.yml` local agora tem volume: os dados sobrevivem a `docker compose down` (só `down -v` apaga).
- Rota `/api/health`.
- Dados pessoais protegidos no banco: CPF só como hash (HMAC-SHA256, não dá para recuperar); nome, e-mail, telefone e nascimento criptografados (AES-256-GCM); e-mail também com hash para o login; token de sessão guardado como hash. Dados já existentes são convertidos sozinhos na primeira inicialização. Quem estava logado precisa entrar de novo.
- CPF aceita qualquer número com 11 dígitos (não confere os dígitos verificadores).
- Catálogo de demonstração com 24 profissionais nas 12 especialidades, com agendas variadas. Dermatologia fica sem nenhum horário, de propósito, como exemplo de busca sem resultado. Quem já tinha o banco recebe os novos médicos na próxima inicialização, sem apagar nada.

## Ainda não resolvido (decida antes de abrir para o público)
- Não existe tela/rota de administração para cadastrar médicos e horários reais. Com `APP_SEED_DEMO_CATALOG=false` o banco começa sem médicos.
- Backups do Postgres (use o backup do provedor ou `pg_dump` agendado).
- Migrações versionadas (Flyway) em vez de `ddl-auto=update`.
- LGPD: o app guarda CPF, telefone e consultas. Tenha política de privacidade e consentimento.
