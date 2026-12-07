# Plateforme Bancaire — Microservices CQRS & Event Sourcing

**Auteur :** Mohamed SAIFI (Big Data & Cloud Computing — ENSET)  
**Domaine :** `saifi.ma` (`ma.saifi`)

Projet Maven multi-modules basé sur **Spring Boot 4.1.2**, **Java 21** et **Axon Framework 4.13.2** mettant en œuvre **CQRS** et **Event Sourcing**.

## Architecture & Diagrammes

### Architecture générale
![Architecture générale](ag.png)

### Diagramme de classes
![Diagramme de classes](dc.png)

## Modules

### 1. `beneficiary-service` (port `8081`)
- Gestion des bénéficiaires (`PHYSIQUE` / `MORALE`) avec validation métier et vérification simulée du RIB (24 chiffres).
- Commandes : `POST /commands/beneficiaries/add`, `PUT /commands/beneficiaries/update/{id}`, `DELETE /commands/beneficiaries/delete/{id}`, `GET /commands/beneficiaries/events/{id}`.
- Requêtes : `GET /query/beneficiaries/all`, `GET /query/beneficiaries/{id}`, `GET /query/beneficiaries/watch/{id}`.

### 2. `transfer-service` (port `8082`)
- Gestion des virements (`NORMAL` / `INSTANTANE`) avec validation du montant (`> 100 DH`), vérification simulée du solde et gestion des transitions d'état (`PENDING` -> `EXECUTED`, `REJECTED` ou `CANCELED`).
- Commandes : `POST /commands/transfers/add`, `PUT /commands/transfers/status/{id}`, `GET /commands/transfers/events/{id}`.
- Requêtes : `GET /query/transfers/all`, `GET /query/transfers/{id}`, `GET /query/transfers/beneficiary/{beneficiaryId}`, `GET /query/transfers/watch/{id}`.

## Exécution & Tests

```bash
docker compose up -d
./mvnw clean test
```

Lancer chaque module :

```bash
./mvnw -pl beneficiary-service spring-boot:run
./mvnw -pl transfer-service spring-boot:run
```

- Swagger `beneficiary-service` : `http://localhost:8081/swagger-ui.html`
- Swagger `transfer-service` : `http://localhost:8082/swagger-ui.html`


- h2 database `beneficiary-db` : `http://localhost:8081/h2_console`
- h2 database `transfer-db` : `http://localhost:8082/h2_console`