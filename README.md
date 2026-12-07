# Plateforme Bancaire — Microservices CQRS, Event Sourcing & MCP

**Auteur :** Mohamed SAIFI (Big Data & Cloud Computing — ENSET)  
**Domaine :** `saifi.ma` (`ma.saifi`)

Projet Maven multi-modules basé sur **Spring Boot 4.1.2**, **Java 21**, **Axon Framework 4.13.2** et **Spring AI 2.1.0** (Ollama `llama3.2` + MCP).

## Architecture & Diagrammes

### Architecture générale
![Architecture générale](ag.png)

### Diagramme de classes
![Diagramme de classes](dc.png)

## Modules

### 1. `beneficiary-service` (port `8081`)
- Gestion des bénéficiaires (`PHYSIQUE` / `MORALE`) avec validation métier, vérification simulée du RIB (24 chiffres) et exposition des outils MCP en lecture (`/mcp`).
- Commandes : `POST /commands/beneficiaries/add`, `PUT /commands/beneficiaries/update/{id}`, `DELETE /commands/beneficiaries/delete/{id}`, `GET /commands/beneficiaries/events/{id}`.
- Requêtes : `GET /query/beneficiaries/all`, `GET /query/beneficiaries/{id}`, `GET /query/beneficiaries/watch/{id}`.

### 2. `transfer-service` (port `8082`)
- Gestion des virements (`NORMAL` / `INSTANTANE`) avec validation du montant (`> 100 DH`), vérification simulée du solde, transitions d'état (`PENDING` -> `EXECUTED`, `REJECTED` ou `CANCELED`) et exposition des outils MCP en lecture (`/mcp`).
- Commandes : `POST /commands/transfers/add`, `PUT /commands/transfers/status/{id}`, `GET /commands/transfers/events/{id}`.
- Requêtes : `GET /query/transfers/all`, `GET /query/transfers/{id}`, `GET /query/transfers/beneficiary/{beneficiaryId}`, `GET /query/transfers/watch/{id}`.

### 3. `chat-bot-service` (port `8083`)
- Assistant conversationnel connecté à **Ollama (`llama3.2`)** et aux serveurs MCP de `beneficiary-service` et `transfer-service`.
- Endpoints : `GET /api/chat?question=...`, `POST /api/chat`, `GET /api/chat/tools`.

## Exécution & Tests

```bash
docker compose up -d
./mvnw clean test
```

Lancer chaque module :

```bash
./mvnw -pl beneficiary-service spring-boot:run
./mvnw -pl transfer-service spring-boot:run
./mvnw -pl chat-bot-service spring-boot:run
```

- Swagger `beneficiary-service` : `http://localhost:8081/swagger-ui.html`
- Swagger `transfer-service` : `http://localhost:8082/swagger-ui.html`
- Swagger `chat-bot-service` : `http://localhost:8083/swagger-ui.html`
