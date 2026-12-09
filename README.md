# Clínica Odontológica Xavier

Sistema em evolução para gestão de uma clínica odontológica. A API REST oferece cadastro de pacientes e endereços, profissionais, serviços odontológicos e agendamentos, com persistência PostgreSQL via SQL explícito e autenticação JWT. O site público apresenta a clínica, os serviços e a equipe e permite solicitar uma consulta; a equipe gerencia a agenda na área administrativa.

## Stack atual

- Java 21, Maven e Spring Boot 3.5.x.
- PostgreSQL, Spring JDBC/JdbcTemplate e SQL explícito; sem JPA/Hibernate.
- Flyway para migrações versionadas em `src/main/resources/db/migration`.
- Spring Security OAuth2 Resource Server para validar JWT HS256, com assinatura, expiração, emissor e audiência.
- BCrypt para armazenar hashes de senha.
- H2 em memória somente no perfil de testes.

## Executar localmente

Requisitos: Java 21, Maven 3.9+ e Docker Compose.

1. Copie `.env.example` para `.env`.
2. Troque **todos** os valores de exemplo: `POSTGRES_PASSWORD`, `SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL` e `ADMIN_PASSWORD`. A senha administrativa deve ter ao menos 12 caracteres; o segredo JWT deve ter pelo menos 32 bytes.
3. Suba o banco: `docker compose up -d postgres`.
4. Execute a API na raiz: `mvn spring-boot:run`.
5. Abra `http://localhost:8080/` e entre com `ADMIN_EMAIL` e `ADMIN_PASSWORD`.

O arquivo `.env` é carregado pela aplicação localmente e também fornece variáveis ao Docker Compose. Não versione esse arquivo nem reutilize as credenciais de exemplo. Se o banco já tiver uma conta com o e-mail configurado, o bootstrap não redefine sua senha. Sem `ADMIN_EMAIL` e `ADMIN_PASSWORD`, nenhum usuário inicial será criado automaticamente.

## Autenticação e segurança

- `POST /api/auth/login` é o endpoint público para obter um access token.
- Todos os endpoints administrativos `/api/**` exigem `Authorization: Bearer <token>`. O login e as rotas de catálogo e solicitação em `/api/publico/**` são públicas.
- Os tokens expiram após 30 minutos e validam assinatura HS256, emissor e audiência.
- Senhas são armazenadas com BCrypt; o login retorna uma mensagem genérica para credenciais inválidas.
- A sessão do frontend mantém o token em `sessionStorage`, que é limpo ao sair ou quando a API retorna 401. Isso é uma solução inicial; a revisão contra XSS e a decisão de armazenamento devem preceder uso em produção.
- Guarde `JWT_SECRET` em um gestor de segredos em ambientes hospedados.
- Todos os usuários atuais têm acesso igual aos endpoints protegidos; perfis e permissões granulares ainda não foram implementados.

### Endpoints principais

| Método | Rota | Ação |
| --- | --- | --- |
| POST | `/api/auth/login` | Valida e-mail/senha e retorna JWT |
| GET | `/api/clientes` | Lista pacientes (JWT obrigatório) |
| POST | `/api/clientes` | Cadastra paciente com endereço (JWT obrigatório) |
| GET | `/api/clientes/{id}` | Consulta paciente (JWT obrigatório) |
| PUT | `/api/clientes/{id}` | Atualiza paciente (JWT obrigatório) |
| DELETE | `/api/clientes/{id}` | Exclui paciente (JWT obrigatório) |

A API também mantém operações de consulta, atualização e exclusão de endereços.
| Método | Rota | Ação |
| --- | --- | --- |
| GET | `/api/publico/profissionais` | Lista profissionais ativos (público) |
| GET | `/api/publico/servicos` | Lista serviços ativos (público) |
| POST | `/api/publico/agendamentos` | Solicita horário sujeito à confirmação (público) |
| GET | `/api/publico/horarios` | Busca horários livres por profissional, serviço e período (público) |
| GET | `/api/agendamentos` | Consulta a agenda (JWT obrigatório) |
| POST | `/api/agendamentos` | Cria consulta confirmada vinculada a paciente existente (JWT obrigatório) |
| PATCH | `/api/agendamentos/{id}` | Atualiza status de consulta (JWT obrigatório) |
| GET/POST/DELETE | `/api/profissionais/{id}/disponibilidades` | Consulta, cadastra ou remove disponibilidade semanal (JWT obrigatório) |
| GET/POST/DELETE | `/api/profissionais/{id}/bloqueios` | Consulta, cadastra ou remove bloqueios da agenda (JWT obrigatório) |
| POST | `/api/profissionais` | Cadastra profissional (JWT obrigatório) |
| POST | `/api/servicos` | Cadastra serviço (JWT obrigatório) |

## Testes

Execute `mvn verify`. Os testes de integração usam H2 em memória com perfil `test`; eles validam o fluxo de autenticação e regras básicas do cadastro, mas não substituem uma execução de validação contra PostgreSQL real.

## Projeto Integrador — Estruturas de Dados

As estruturas estão implementadas em Java no pacote `br.com.clinica.odontologica.estruturas`.

- **Fila de atendimento (FIFO):** `FilaAtendimento<T>` é uma fila encadeada com referências para início e fim. Inserção e remoção são O(1). A agenda persiste a ordem de chegada em `fila_ordem`; a equipe pode consultar `/api/agendamentos/fila` e atender o próximo em `/api/agendamentos/atender-proximo`.
- **Pilha de ações (LIFO):** `PilhaAcoes<T>` é uma pilha encadeada com referência para o topo. Empilhar e desempilhar são O(1). A interface também usa uma pilha em memória para desfazer alterações de cadastro enquanto a edição permanece aberta.
- **Ordenação de pacientes:** `MergeSortClientes` implementa Merge Sort manual e estável, com tempo O(n log n) e espaço auxiliar O(n). A listagem busca registros sem `ORDER BY` e os ordena na aplicação, sem método nativo de ordenação.

### Executar a demonstração no terminal do IntelliJ

Com o PostgreSQL ativo e as variáveis locais configuradas, execute na raiz do projeto:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--app.demo-estruturas.enabled=true"
```

No PowerShell do IntelliJ, se `mvn` não estiver no `PATH`, use o Maven incluído na instalação do IntelliJ:

```powershell
& 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd' spring-boot:run '-Dspring-boot.run.arguments=--app.demo-estruturas.enabled=true'
```

A demonstração imprime exemplos fictícios no terminal para mostrar FIFO, LIFO e a saída do Merge Sort, sem ler ou alterar dados reais de pacientes. Para executar os testes unitários das estruturas:

```bash
mvn -Dtest=EstruturasLinearesTest test
```

## Interface

A interface ativa fica em `src/main/resources/static/` e é servida pela API em `http://localhost:8080/`. A página pública de solicitação de horários fica em `/agendar.html`; a equipe acessa agenda e cadastros em `/equipe.html`.

Os profissionais iniciais e as descrições recebidas são fictícios e foram incluídos pela migração `V3__agenda_profissionais_servicos.sql`. Solicitações públicas ficam com status `SOLICITADO`; a confirmação é feita manualmente pela equipe. Envio automático de e-mail/SMS ainda depende da configuração de um provedor de notificações.

### Imagens do site

As imagens das páginas públicas são fotografias ilustrativas de bancos de imagens e não representam as instalações nem os profissionais da Clínica Xavier. Os arquivos são mantidos localmente em `src/main/resources/static/images/`, sem carregamento remoto em tempo de execução.

Os horários de trabalho não são presumidos: a equipe precisa cadastrar a disponibilidade semanal de cada profissional em `/equipe.html`. A busca pública e interna mostra apenas horários futuros que respeitam o serviço, bloqueios e consultas existentes. O PostgreSQL também rejeita sobreposições concorrentes para o mesmo profissional.

## Pendências antes de produção

- Validar a aplicação e as migrações em PostgreSQL real e planejar importação de dados legados H2, se houver.
- Implementar perfis/permissões granulares e gestão administrativa de usuários.
- Rever o armazenamento do token e adicionar proteções contra XSS, rate limiting e controles operacionais para login.
- Revisar o tratamento de observações clínicas e separar/limitar o acesso a dados de saúde.
- Configurar TLS, logs sem dados pessoais, backups, monitoramento e gestão de segredos.
- Não utilizar dados reais de pacientes antes de concluir a revisão de segurança e privacidade.

Consulte `docs/architecture/roadmap.md` para o roadmap completo.
