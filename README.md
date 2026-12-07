# Plateforme Bancaire — Microservices CQRS, Event Sourcing & MCP

**Auteur :** Mohamed SAIFI (Big Data & Cloud Computing — ENSET)  
**Domaine :** `saifi.ma` (`ma.saifi`)

Projet Maven multi-modules basé sur **Spring Boot 4.1.2**, **Spring Cloud 2025.1.5**, **Java 21**, **Axon Framework 4.13.2** et **Spring AI 2.1.0** (Ollama `llama3.2` + MCP).

## Architecture & Diagrammes

### Architecture générale
![Architecture générale](ag.png)

### Diagramme de classes
![Diagramme de classes](dc.png)

## Services techniques

- **`discovery-service`** (port `8761`) : Eureka Server pour l'enregistrement et la découverte des microservices.
- **`config-service`** (port `8888`) : Spring Cloud Config Server pour la gestion centralisée de la configuration (`config-repo`).
- **`gateway-service`** (port `8080`) : Spring Cloud Gateway réactif (WebFlux) assurant le routage vers les microservices via Eureka.

## Services métier & IA

- **`beneficiary-service`** (port `8081`) : Gestion des bénéficiaires (`PHYSIQUE` / `MORALE`), CQRS & Event Sourcing, validation simulée du RIB et serveur MCP (`/mcp`).
- **`transfer-service`** (port `8082`) : Gestion des virements (`NORMAL` / `INSTANTANE`), montant `> 100 DH`, vérification simulée du solde, transitions d'état (`PENDING` -> `EXECUTED`, `REJECTED`, `CANCELED`) et serveur MCP (`/mcp`).
- **`chat-bot-service`** (port `8083`) : Assistant conversationnel connecté à Ollama (`llama3.2`) et aux serveurs MCP métier.
- **`frontend-angular`** (port `4200`) : Interface web Angular minimaliste connectée aux microservices via l'API Gateway (`http://localhost:8880`).

## Exécution & Tests

```bash
docker compose up -d
./mvnw clean test
```

- Eureka Dashboard : `http://localhost:8761`
- Config Server : `http://localhost:8888/beneficiary-service/default`
- API Gateway : `http://localhost:8080`
- Swagger `beneficiary-service` : `http://localhost:8081/swagger-ui.html`
- Swagger `transfer-service` : `http://localhost:8082/swagger-ui.html`
- Swagger `chat-bot-service` : `http://localhost:8083/swagger-ui.html`
