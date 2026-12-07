# Plateforme Bancaire — Microservices CQRS, Event Sourcing & MCP

**Auteur :** Mohamed SAIFI (Big Data & Cloud Computing — ENSET)

## Architecture & Diagrammes

### Architecture générale
![Architecture générale](ag.png)

### Diagramme de classes
![Diagramme de classes](dc.png)

## Services techniques

- **`discovery-service`** (port `8761`) : Eureka Server pour l'enregistrement et la découverte des microservices.
- **`config-service`** (port `8888`) : Spring Cloud Config Server pour la gestion centralisée de la configuration (`config-repo`).
- **`gateway-service`** (port `8880`) : Spring Cloud Gateway réactif (WebFlux) assurant le routage vers les microservices via Eureka.

## Services métier & IA

- **`beneficiary-service`** (port `8081`) : Gestion des bénéficiaires (`PHYSIQUE` / `MORALE`), CQRS & Event Sourcing, validation simulée du RIB et serveur MCP (`/mcp`).
- **`transfer-service`** (port `8082`) : Gestion des virements (`NORMAL` / `INSTANTANE`), montant `> 100 DH`, vérification simulée du solde, transitions d'état (`PENDING` -> `EXECUTED`, `REJECTED`, `CANCELED`) et serveur MCP (`/mcp`).
- **`chat-bot-service`** (port `8083`) : Assistant conversationnel connecté à Ollama (`llama3.2`) et aux serveurs MCP métier.
- **`frontend-angular`** (port `4200`) : Interface web Angular minimaliste connectée aux microservices via l'API Gateway (`http://localhost:8880`).

## Sécurité (Keycloak & OAuth2 / JWT)

L'authentification et l'autorisation reposent sur **Keycloak 26.0** (démarré via `docker compose up -d`) et **Spring Security OAuth2 Resource Server** côté `gateway-service`.

- **Console Keycloak :** `http://localhost:8180` (`admin` / `admin`)
- **Realm préconfiguré :** `bank-realm` (importé automatiquement depuis `keycloak/realm-export.json`)
- **Clients :**
  - `bank-frontend` : client public (`http://localhost:4200/*`)
  - `bank-gateway` : client `bearer-only`
- **Utilisateurs de test :**
  - `saifi` / `1234` — rôle `USER`
  - `admin` / `admin` — rôles `ADMIN`, `USER`
- **Activation sur l'API Gateway :** par défaut les routes sont ouvertes pour le développement. Pour activer la validation JWT et le contrôle d'accès par rôles (`DELETE /commands/**` réservé à `ADMIN`, `/commands/**`, `/query/**` et `/api/chat/**` accessibles à `USER` et `ADMIN`), lancer `gateway-service` avec le profil `security` :

```bash
./mvnw -pl gateway-service spring-boot:run -Dspring-boot.run.profiles=security
```

## Frontend Angular (`frontend-angular`)

Application **Angular 19** connectée aux microservices via l'API Gateway (`http://localhost:8880`).

- **Fonctionnalités :**
  - `/beneficiaries` : liste, ajout et suppression des bénéficiaires.
  - `/transfers` : liste, création et changement de statut des virements.
  - `/chatbot` : dialogue avec l'assistant IA (`chat-bot-service`) et consultation des outils MCP exposés.
- **Lancement en local :**

```bash
cd frontend-angular
npm install
npm start
```

L'application est ensuite accessible sur `http://localhost:4200`.

## Exécution & Tests

```bash
docker compose up -d
./mvnw clean test
```

- Frontend Angular : `http://localhost:4200`
- Keycloak : `http://localhost:8180`
- Eureka Dashboard : `http://localhost:8761`
- Config Server : `http://localhost:8888/beneficiary-service/default`
- API Gateway : `http://localhost:8880`
- Swagger `beneficiary-service` : `http://localhost:8081/swagger-ui.html`
- Swagger `transfer-service` : `http://localhost:8082/swagger-ui.html`
- Swagger `chat-bot-service` : `http://localhost:8083/swagger-ui.html`
