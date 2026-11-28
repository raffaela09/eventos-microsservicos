# Sistema de Gerenciamento de Eventos — Microsserviços

Projeto Final da disciplina **APIs e Microsserviços** (CST em Análise e Desenvolvimento de Sistemas — IFMS Campus Três Lagoas, Prof. Fernando Cesar Balbino).

---

## 1. Domínio Escolhido

O domínio escolhido é o **Gerenciamento de Eventos**, abrangendo o cadastro de eventos com controle de capacidade, realização de inscrições de participantes e registro de notificações de confirmação/cancelamento.

Esse domínio foi escolhido por possuir fronteiras claras entre responsabilidades, permitindo separar naturalmente o sistema em microsserviços independentes que se comunicam tanto de forma **síncrona** quanto **assíncrona**.

---

## 2. Propósito da Aplicação

Atender à necessidade de gerenciar eventos com número limitado de vagas de forma organizada e desacoplada:
- Permitir que organizadores criem, atualizem, consultem e cancelem eventos com controle automático de vagas disponíveis e status (`ATIVO`, `ESGOTADO`, `CANCELADO`);
- Validar em tempo real se um evento existe e possui vagas antes de efetivar uma inscrição;
- Registrar notificações de forma assíncrona após operações de inscrição/cancelamento, sem bloquear a resposta da operação principal e mantendo histórico verificável.

---

## 3. Arquitetura

A solução segue o padrão de **arquitetura baseada em microsserviços**, com **banco de dados isolado por serviço** (*Database per Service*, utilizando H2 em memória) e comunicação híbrida:
- **Síncrona (`RestClient` / HTTP):** usada quando há necessidade de validação e resposta imediata (ex.: verificar evento e reservar/liberar vaga).
- **Assíncrona (`RabbitMQ` / AMQP):** usada para desacoplar o envio e registro de notificações, garantindo resiliência via mensageria.

```mermaid
flowchart LR
    C[Cliente / Postman] -->|HTTP REST| E["eventos-service :8081"]
    C -->|HTTP REST| I["inscricoes-service :8082"]
    C -->|HTTP REST| N["notificacoes-service :8083"]

    I -->|"RestClient (Síncrono HTTP)"| E
    I -->|"Publica mensagem (Assíncrono)"| R[(RabbitMQ :5672)]
    R -->|"Consome mensagem (Assíncrono)"| N

    E --- DBE[(H2: eventosdb)]
    I --- DBI[(H2: inscricoesdb)]
    N --- DBN[(H2: notificacoesdb)]
```

---

## 4. Descrição dos Microsserviços

| Serviço | Porta | Banco H2 | Responsabilidade | Status atual |
| :--- | :--- | :--- | :--- | :--- |
| `eventos-service` | `8081` | `eventosdb` | Cadastro, atualização, cancelamento de eventos e controle de vagas (`reservar-vaga` / `liberar-vaga`). | Implementado |
| `inscricoes-service` | `8082` | `inscricoesdb` | Gestão de inscrições, consulta/reserva de vagas no `eventos-service` via `RestClient` e publicação de mensagens no RabbitMQ. | Estrutura inicial (em desenvolvimento) |
| `notificacoes-service` | `8083` | `notificacoesdb` | Consumo de mensagens do RabbitMQ, persistência do histórico de notificações no banco próprio e consulta via API REST. | Estrutura inicial (em desenvolvimento) |

### Endpoints disponíveis atualmente no `eventos-service` (`/api/eventos`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/eventos` | Cadastra um novo evento (`201 Created`) |
| `GET` | `/api/eventos` | Lista todos os eventos cadastrados |
| `GET` | `/api/eventos/{id}` | Busca os detalhes de um evento pelo ID |
| `PUT` | `/api/eventos/{id}` | Atualiza dados e capacidade de um evento ativo/esgotado |
| `PATCH` | `/api/eventos/{id}/cancelar` | Cancela um evento |
| `POST` | `/api/eventos/{id}/reservar-vaga` | Decrementa 1 vaga disponível (alterando para `ESGOTADO` se zerar) |
| `POST` | `/api/eventos/{id}/liberar-vaga` | Devolve 1 vaga disponível (reativando o evento se estava `ESGOTADO`) |

---

## 5. Fluxo de Dados

### Fluxo de Nova Inscrição (Síncrono + Assíncrono)
1. O cliente envia uma requisição `POST` para o **`inscricoes-service`** informando o participante e o `eventoId`.
2. **Comunicação Síncrona (`RestClient`):** o `inscricoes-service` consulta o **`eventos-service`** (`GET /api/eventos/{id}`) para validar se o evento existe e está disponível, e em seguida chama `POST /api/eventos/{id}/reservar-vaga` para reservar a vaga.
3. Com a vaga reservada, o `inscricoes-service` salva a inscrição em seu próprio banco (`inscricoesdb`).
4. **Comunicação Assíncrona (`RabbitMQ`):** o `inscricoes-service` publica uma mensagem com os dados da inscrição confirmada no RabbitMQ.
5. O **`notificacoes-service`** consome essa mensagem da fila e persiste um registro de notificação no banco `notificacoesdb`, permitindo verificação posterior via endpoint `GET` e no H2 Console.

### Fluxo de Cancelamento de Inscrição
1. O `inscricoes-service` atualiza o status da inscrição para cancelada.
2. **Comunicação Síncrona (`RestClient`):** chama `POST /api/eventos/{id}/liberar-vaga` no `eventos-service` para devolver a vaga ao evento.
3. **Comunicação Assíncrona (`RabbitMQ`):** publica mensagem de cancelamento para que o `notificacoes-service` registre a notificação correspondente.

---

## 6. Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 4.2.0** (Spring Web MVC, Spring Data JPA)
- **H2 Database** (banco em memória isolado por serviço + H2 Console)
- **RabbitMQ** (`rabbitmq:3-management` via Docker Compose)
- **Maven Wrapper (`mvnw` / `mvnw.cmd`)**

---

## 7. Pré-requisitos, Configuração e Execução

### Pré-requisitos
- **Java JDK 21** instalado
- **Docker** e **Docker Compose** (com WSL 2 no Windows) para executar o RabbitMQ

### Passo 1 — Subir a dependência (RabbitMQ)
Na pasta raiz do projeto (`eventos-microsservicos`), execute:

```powershell
docker compose up -d
```

- **Broker AMQP:** `localhost:5672`
- **Painel Web (Management):** [http://localhost:15672](http://localhost:15672) (usuário: `guest` / senha: `guest`)

*(Para parar o container depois: `docker compose down`.)*

### Passo 2 — Executar o `eventos-service` (porta `8081`)
Em um terminal, acesse a pasta do serviço e execute:

```powershell
cd eventos-service
.\mvnw.cmd spring-boot:run
```

*(Em Linux/macOS, utilize `./mvnw spring-boot:run`.)*

- **API:** `http://localhost:8081/api/eventos`
- **H2 Console:** `http://localhost:8081/h2-console`
  - **JDBC URL:** `jdbc:h2:mem:eventosdb`
  - **User Name:** `sa`
  - **Password:** *(em branco)*

### Passo 3 — Executar os demais serviços *(após conclusão da implementação)*
Cada microsserviço deve ser executado em seu próprio terminal a partir da respectiva pasta (`inscricoes-service` na porta `8082` e `notificacoes-service` na porta `8083`) usando `.\mvnw.cmd spring-boot:run`.

---

## 8. Exemplo Rápido de Teste (`eventos-service`)

Com o `eventos-service` em execução na porta `8081`, envie um `POST` para `http://localhost:8081/api/eventos` com o seguinte corpo JSON:

```json
{
  "titulo": "Semana de Tecnologia IFMS",
  "descricao": "Palestras e oficinas sobre microsserviços",
  "local": "Auditório Principal",
  "dataHora": "2026-12-10T19:00:00",
  "capacidadeMaxima": 50
}
```

Em seguida, consulte `GET http://localhost:8081/api/eventos` para verificar o evento criado com `vagasDisponiveis: 50` e `status: "ATIVO"`.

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
