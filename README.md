# Beneficiary Service — CQRS & Event Sourcing

**Auteur :** Mohamed SAIFI (Big Data & Cloud Computing — ENSET)  
**Domaine :** `saifi.ma` (`ma.saifi.beneficiaryservice`)

Service de gestion des bénéficiaires implémentant les patterns **CQRS** et **Event Sourcing** avec **Spring Boot 4.1.2**, **Java 21** et **Axon Framework 4.13.2**.

## Stack technique

- Java 21 / Spring Boot 4.1.2
- Axon Framework 4.13.2 & Axon Server
- Spring Data JPA / PostgreSQL / H2
- SpringDoc OpenAPI (Swagger UI)
- Docker & Docker Compose

## Architecture & Diagrammes

### Architecture générale
![Architecture générale](ag.png)

### Diagramme de classes
![Diagramme de classes](dc.png)

## Fonctionnalités (CQRS & Event Sourcing)

### Côté Command (`/commands/beneficiaries`)
- `POST /commands/beneficiaries/add` — Créer un bénéficiaire (validation métier + simulation de validation REST du RIB sur 24 chiffres)
- `PUT /commands/beneficiaries/update/{id}` — Mettre à jour un bénéficiaire
- `DELETE /commands/beneficiaries/delete/{id}` — Supprimer un bénéficiaire
- `GET /commands/beneficiaries/events/{id}` — Consulter l'historique des événements (Event Store)

### Côté Query (`/query/beneficiaries`)
- `GET /query/beneficiaries/all` — Lister tous les bénéficiaires
- `GET /query/beneficiaries/{id}` — Récupérer un bénéficiaire par identifiant
- `GET /query/beneficiaries/watch/{id}` — Suivi temps réel (SSE)

## Lancer le projet

```bash
docker compose up -d
./mvnw spring-boot:run
```

Exécuter les tests :

```bash
./mvnw test
```

Swagger UI : `http://localhost:8081/swagger-ui.html`
