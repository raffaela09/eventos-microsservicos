# Sistema de Gerenciamento de Eventos — Microsserviços

Projeto Final da disciplina **APIs e Microsserviços** (CST em Análise e Desenvolvimento de Sistemas — IFMS Campus Três Lagoas, Prof. Fernando Cesar Balbino).

---

## 1. Domínio Escolhido

O domínio escolhido é o **Gerenciamento de Eventos**, abrangendo o cadastro de eventos com controle de capacidade, realização de inscrições de participantes e registro de notificações de confirmação e cancelamento.

Esse domínio foi escolhido por possuir fronteiras claras entre responsabilidades, permitindo separar naturalmente o sistema em microsserviços independentes que se comunicam tanto de forma **síncrona** quanto **assíncrona**.

---

## 2. Propósito da Aplicação

Atender à necessidade de gerenciar eventos com número limitado de vagas de forma organizada e desacoplada:
- Permitir que organizadores criem, atualizem, consultem e cancelem eventos com controle automático de vagas disponíveis e status (`ATIVO`, `ESGOTADO`, `CANCELADO`);
- Validar em tempo real se um evento existe, está ativo e possui vagas antes de efetivar uma inscrição, evitando duplicidade de inscrição ativa para o mesmo e-mail;
- Registrar notificações de forma assíncrona após operações de inscrição e cancelamento, sem bloquear a resposta da operação principal e mantendo histórico verificável em banco de dados próprio.

---

## 3. Arquitetura

A solução segue o padrão de **arquitetura baseada em microsserviços**, com **banco de dados isolado por serviço** (*Database per Service*, utilizando H2 em memória) e comunicação híbrida:
- **Síncrona (`RestClient` / HTTP):** usada quando há necessidade de validação e resposta imediata (consultar evento e reservar/liberar vaga).
- **Assíncrona (`RabbitMQ` / AMQP):** usada para desacoplar o envio e o registro de notificações através da fila `fila.notificacoes`, garantindo resiliência via mensageria.

```mermaid
flowchart LR
    C[Cliente / Postman] -->|HTTP REST| E["eventos-service :8081"]
    C -->|HTTP REST| I["inscricoes-service :8082"]
    C -->|HTTP REST| N["notificacoes-service :8083"]

    I -->|"RestClient (Síncrono HTTP)"| E
    I -->|"Publica JSON na fila.notificacoes (Assíncrono)"| R[(RabbitMQ :5672)]
    R -->|"Consome JSON da fila.notificacoes (Assíncrono)"| N

    E --- DBE[(H2: eventosdb)]
    I --- DBI[(H2: inscricoesdb)]
    N --- DBN[(H2: notificacoesdb)]
```

---

## 4. Descrição dos Microsserviços

| Serviço | Porta | Banco H2 | Responsabilidade |
| :--- | :--- | :--- | :--- |
| `eventos-service` | `8081` | `eventosdb` | Cadastro, atualização, cancelamento de eventos e controle de vagas (`reservar-vaga` / `liberar-vaga`). |
| `inscricoes-service` | `8082` | `inscricoesdb` | Gestão de inscrições, consulta/reserva/devolução de vagas no `eventos-service` via `RestClient` e publicação de mensagens na fila `fila.notificacoes` do RabbitMQ. |
| `notificacoes-service` | `8083` | `notificacoesdb` | Consumo de mensagens da fila `fila.notificacoes` do RabbitMQ, persistência do histórico de notificações no banco próprio e consulta via API REST. |

### Endpoints disponíveis

#### `eventos-service` (`/api/eventos`) — Porta `8081`
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/eventos` | Cadastra um novo evento (`201 Created`) |
| `GET` | `/api/eventos` | Lista todos os eventos cadastrados |
| `GET` | `/api/eventos/{id}` | Busca os detalhes de um evento pelo ID |
| `PUT` | `/api/eventos/{id}` | Atualiza dados e capacidade de um evento ativo/esgotado |
| `PATCH` | `/api/eventos/{id}/cancelar` | Cancela um evento |
| `POST` | `/api/eventos/{id}/reservar-vaga` | Decrementa 1 vaga disponível (alterando para `ESGOTADO` se zerar) |
| `POST` | `/api/eventos/{id}/liberar-vaga` | Devolve 1 vaga disponível (reativando o evento se estava `ESGOTADO`) |

#### `inscricoes-service` (`/api/inscricoes`) — Porta `8082`
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/inscricoes` | Realiza uma inscrição validando o evento e reservando vaga (`201 Created`) |
| `GET` | `/api/inscricoes` | Lista todas as inscrições |
| `GET` | `/api/inscricoes/{id}` | Busca uma inscrição pelo ID |
| `PATCH` | `/api/inscricoes/{id}/cancelar` | Cancela uma inscrição, devolve a vaga e publica notificação de cancelamento |

#### `notificacoes-service` (`/api/notificacoes`) — Porta `8083`
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/notificacoes` | Lista todas as notificações persistidas a partir da fila RabbitMQ |
| `GET` | `/api/notificacoes/{id}` | Busca uma notificação pelo ID |

---

## 5. Fluxo de Dados

### Fluxo de Nova Inscrição (Síncrono + Assíncrono)
1. O cliente envia uma requisição `POST /api/inscricoes` para o **`inscricoes-service`** informando `eventoId`, `nomeParticipante` e `emailParticipante`.
2. O `inscricoes-service` valida os dados e verifica se o mesmo e-mail já possui inscrição `CONFIRMADA` para aquele evento.
3. **Comunicação Síncrona (`RestClient`):** o `inscricoes-service` consulta o **`eventos-service`** (`GET /api/eventos/{id}`) para validar se o evento existe, está `ATIVO` e possui vagas disponíveis, e em seguida chama `POST /api/eventos/{id}/reservar-vaga` para reservar a vaga.
4. Com a vaga reservada, o `inscricoes-service` salva a inscrição com status `CONFIRMADA` no banco `inscricoesdb`.
5. **Comunicação Assíncrona (`RabbitMQ`):** o `inscricoes-service` serializa a mensagem em JSON e publica na fila `fila.notificacoes` com o tipo `CONFIRMACAO`.
6. O **`notificacoes-service`** consome a mensagem da fila (`@RabbitListener`) e persiste um registro de notificação no banco `notificacoesdb` (efeito verificável via `GET /api/notificacoes` ou pelo H2 Console).

### Fluxo de Cancelamento de Inscrição
1. O cliente envia `PATCH /api/inscricoes/{id}/cancelar` ao **`inscricoes-service`**.
2. O serviço atualiza o status da inscrição para `CANCELADA` no `inscricoesdb`.
3. **Comunicação Síncrona (`RestClient`):** chama `POST /api/eventos/{id}/liberar-vaga` no **`eventos-service`** para devolver a vaga ao evento.
4. **Comunicação Assíncrona (`RabbitMQ`):** publica na fila `fila.notificacoes` com o tipo `CANCELAMENTO`, e o **`notificacoes-service`** grava o registro de cancelamento no `notificacoesdb`.

---

## 6. Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 4.2.0** (Spring Web MVC, Spring Data JPA, Spring for RabbitMQ)
- **H2 Database** (banco em memória isolado por serviço + H2 Console)
- **RabbitMQ** (`rabbitmq:3-management` via Docker Compose)
- **Maven Wrapper (`mvnw` / `mvnw.cmd`)**

---

## 7. Pré-requisitos, Configuração e Execução

### Pré-requisitos
- **Java JDK 21** instalado
- **Docker** e **Docker Compose** (com WSL 2 no Windows) para executar o RabbitMQ

### Passo 1 — Subir o RabbitMQ
Na pasta raiz do projeto (`eventos-microsservicos`), execute:

```powershell
docker compose up -d
```

- **Broker AMQP:** `localhost:5672`
- **Painel Web (Management):** [http://localhost:15672](http://localhost:15672) (usuário: `guest` / senha: `guest`)

*(Para parar o container depois: `docker compose down`.)*

### Passo 2 — Executar os 3 microsserviços
Abra **um terminal separado para cada serviço** (em Linux/macOS, use `./mvnw spring-boot:run`):

1. **Terminal 1 — `eventos-service` (porta `8081`):**
   ```powershell
   cd eventos-service
   .\mvnw.cmd spring-boot:run
   ```
2. **Terminal 2 — `inscricoes-service` (porta `8082`):**
   ```powershell
   cd inscricoes-service
   .\mvnw.cmd spring-boot:run
   ```
3. **Terminal 3 — `notificacoes-service` (porta `8083`):**
   ```powershell
   cd notificacoes-service
   .\mvnw.cmd spring-boot:run
   ```

### Bancos H2 (Console Web)
| Serviço | URL do H2 Console | JDBC URL | Usuário / Senha |
| :--- | :--- | :--- | :--- |
| `eventos-service` | `http://localhost:8081/h2-console` | `jdbc:h2:mem:eventosdb` | `sa` / *(vazio)* |
| `inscricoes-service` | `http://localhost:8082/h2-console` | `jdbc:h2:mem:inscricoesdb` | `sa` / *(vazio)* |
| `notificacoes-service` | `http://localhost:8083/h2-console` | `jdbc:h2:mem:notificacoesdb` | `sa` / *(vazio)* |

---

## 8. Roteiro de Teste End-to-End (Fluxo Completo)

Com o RabbitMQ e os 3 microsserviços rodando:

1. **Criar um evento** (`POST http://localhost:8081/api/eventos`):
   ```json
   {
     "titulo": "Semana de Tecnologia IFMS",
     "descricao": "Palestras e oficinas sobre microsserviços",
     "local": "Auditório Principal",
     "dataHora": "2026-12-10T19:00:00",
     "capacidadeMaxima": 50
   }
   ```
2. **Realizar uma inscrição** (`POST http://localhost:8082/api/inscricoes`):
   ```json
   {
     "eventoId": 1,
     "nomeParticipante": "Rafaela Franco",
     "emailParticipante": "rafaela@exemplo.com"
   }
   ```
3. **Verificar efeitos nos 3 serviços:**
   - `GET http://localhost:8081/api/eventos/1` → `vagasDisponiveis` caiu de `50` para `49` (comunicação síncrona via `RestClient`);
   - `GET http://localhost:8082/api/inscricoes` → inscrição salva com `status: "CONFIRMADA"`;
   - `GET http://localhost:8083/api/notificacoes` → notificação de `CONFIRMACAO` gerada e persistida após consumo da fila `fila.notificacoes` no RabbitMQ.
4. **Cancelar a inscrição** (`PATCH http://localhost:8082/api/inscricoes/1/cancelar`):
   - `GET http://localhost:8081/api/eventos/1` → `vagasDisponiveis` voltou para `50`;
   - `GET http://localhost:8083/api/notificacoes` → nova notificação do tipo `CANCELAMENTO` registrada no banco.

---

## 9. Estrutura do Repositório

```text
eventos-microsservicos/
├── docker-compose.yml      # Container do RabbitMQ (portas 5672 e 15672)
├── eventos-service/        # Microsserviço 1 - Gestão de eventos e vagas (porta 8081)
├── inscricoes-service/     # Microsserviço 2 - Gestão de inscrições (porta 8082)
├── notificacoes-service/   # Microsserviço 3 - Registro de notificações (porta 8083)
└── README.md               # Documentação e instruções de execução
```
