# Activité pratique N°4 — CQRS et Event Sourcing avec Axon et Spring Cloud

**Réalisé par :** Fatima-Zahra MASSANE  
**Formation :** Master SDIA — ENSET Mohammedia  
**Encadrant :** Pr. Mohamed Youssfi

## 1. Objectif du projet

Développer une application bancaire permettant de créer des comptes, de réaliser des crédits et des débits, de modifier leur statut et de consulter leur historique. Le projet applique CQRS (Command Query Responsibility Segregation) et Event Sourcing avec Axon Framework. Les projections sont persistées dans PostgreSQL et les nouvelles opérations sont diffusées en temps réel par Server-Sent Events (SSE).

## 2. Technologies utilisées

| Technologie | Rôle |
|---|---|
| Java 21, Spring Boot 3.3.5 | Développement du backend REST |
| Axon Framework 4.10.3 | Commandes, événements, requêtes et agrégats |
| Axon Server | Routage des messages et stockage des événements en profil `axon` |
| Spring Data JPA / Hibernate | Persistance des projections |
| PostgreSQL 16 / H2 | Base persistante / base locale en mémoire |
| Jackson | Sérialisation JSON |
| Reactor Core | Flux réactifs SSE |
| SpringDoc OpenAPI 2.6.0 | Documentation et tests Swagger |
| Docker Compose, PgAdmin | Infrastructure locale et administration de la base |
| Maven | Compilation et gestion des dépendances |

## 3. Architecture CQRS et Event Sourcing

```mermaid
flowchart TD
    C[Client REST / Swagger] --> CC[Command Controller]
    CC --> CG[CommandGateway]
    CG --> A[AccountAggregate]
    A --> E[Event Store]
    E -. Reconstruction de l'état .-> A
    E --> H[AccountEventHandler]
    H --> DB[(Projections JPA / PostgreSQL)]
    C --> QC[Query Controller]
    QC --> QG[QueryGateway]
    QG --> QH[AccountQueryHandler]
    QH --> DB
    H --> U[QueryUpdateEmitter]
    U --> S[Subscription Query / SSE]
    S --> C
```

Le Command Side valide les opérations métier et produit des événements. Le Query Side consulte les projections sans modifier l'agrégat. L'Event Store conserve les événements permettant de reconstruire l'état de l'agrégat. En profil `axon`, Axon Server héberge cet historique, tandis que PostgreSQL stocke le modèle de lecture. La mise à jour des projections peut être asynchrone.

## 4. Structure du projet

```text
cqrs-event-sourcing-axon/
├── pom.xml
├── docker-compose.yml
├── README.md
├── screenshots/
└── src/
    ├── main/
    │   ├── java/com/fatimazahramassane/bank/
    │   │   ├── BankApplication.java
    │   │   ├── aggregates/
    │   │   ├── commands/
    │   │   ├── events/
    │   │   ├── controllers/
    │   │   ├── handlers/
    │   │   ├── entities/
    │   │   ├── repositories/
    │   │   ├── queries/
    │   │   └── dto/
    │   └── resources/
    │       ├── application.properties
    │       ├── application-postgres.properties
    │       └── application-axon.properties
    └── test/java/com/fatimazahramassane/bank/
        └── AccountAggregateTest.java
```

## 5. Command Side

Les commandes `AddAccountCommand`, `CreditAccountCommand`, `DebitAccountCommand` et `UpdateAccountStatusCommand` représentent les intentions de modification. L'identifiant de l'agrégat cible permet le routage des commandes.

`AccountAggregate` utilise `@Aggregate`, `@AggregateIdentifier`, `@CommandHandler` et `@EventSourcingHandler`. Les règles métier vérifient que le solde initial est non négatif, que le compte est activé pour les crédits et débits, que le montant de ces opérations est strictement positif et que le solde est suffisant avant un débit. Les statuts autorisés sont `ACTIVATED`, `SUSPENDED` et `CLOSED` ; un compte fermé ne peut plus changer de statut.

### Événements

| Événement | Effet |
|---|---|
| `AccountCreatedEvent` | Initialise le compte et son solde |
| `AccountActivatedEvent` | Active le compte |
| `AccountCreditedEvent` | Augmente le solde |
| `AccountDebitedEvent` | Diminue le solde |
| `AccountStatusUpdatedEvent` | Modifie le statut |

Les événements sont produits par `AggregateLifecycle.apply(...)`. Les méthodes `@EventSourcingHandler` appliquent leurs effets à l'état de l'agrégat, y compris lors de sa reconstruction.

## 6. Query Side et streaming SSE

`AccountEventHandler` traite les événements avec `@EventHandler` et maintient les entités `Account` et `AccountOperation` via les repositories JPA. Les opérations sont identifiées par l'identifiant du message événement afin d'éviter leur réinsertion lors d'un traitement répété.

`AccountQueryHandler` traite les requêtes suivantes :

| Requête | Réponse |
|---|---|
| `GetAllAccountsQuery` | Tableau `Account[]` |
| `GetAccountStatementQuery` | `AccountStatement` : compte et historique |
| `WatchAccountQuery` | Historique initial puis nouvelles opérations via subscription query |

Le contrôleur SSE utilise `QueryGateway.subscriptionQuery`, un `Flux` Reactor et `QueryUpdateEmitter`. L'abonnement transmet les opérations existantes puis les nouvelles opérations du compte concerné, sans actualisation du client.

## 7. Installation et démarrage

Prérequis : JDK 21, Maven et Docker Desktop avec Docker Compose.

Depuis la racine du projet, sous PowerShell, vérifier la version Java utilisée par Maven :

```powershell
mvn -version
```

Si Maven utilise un JDK antérieur, adapter le chemin suivant à l'installation locale (dans le même terminal) :

```powershell
$env:JAVA_HOME="$HOME\.jdks\openjdk-21.0.2"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn clean compile
```

### Mode local H2

```powershell
mvn spring-boot:run
```

Le profil par défaut désactive le connecteur Axon Server et utilise H2 en mémoire avec un Event Store JPA local.

### Mode PostgreSQL et Axon Server

```powershell
docker compose up -d
docker compose ps
mvn spring-boot:run "-Dspring-boot.run.profiles=axon"
```

| Service | Adresse locale |
|---|---|
| API REST | http://localhost:8080 |
| Swagger | http://localhost:8080/swagger-ui/index.html |
| Axon Server | http://localhost:8024 |
| Axon gRPC | localhost:8124 |
| PostgreSQL | localhost:5432 |
| PgAdmin | http://localhost:5050 |

Configuration locale : base `bank`, utilisateur `bank`, mot de passe `bank`. Pour PgAdmin : `admin@example.com` / `admin`, hôte PostgreSQL `postgres` depuis le conteneur PgAdmin. Ces identifiants sont réservés à la démonstration locale.

Le profil `postgres` permet aussi d'utiliser PostgreSQL avec le connecteur Axon désactivé. Ne pas mélanger les projections provenant de deux Event Stores distincts : utiliser une base de projection dédiée ou vierge lors d'un changement de store.

## 8. API REST

| Méthode | Endpoint | Corps JSON |
|---|---|---|
| POST | `/commands/accounts` | `{"amount":1000}` |
| POST | `/commands/accounts/{id}/credit` | `{"amount":500}` |
| POST | `/commands/accounts/{id}/debit` | `{"amount":200}` |
| PUT | `/commands/accounts/{id}/status` | `{"status":"SUSPENDED"}` |
| GET | `/queries/accounts` | — |
| GET | `/queries/accounts/{id}` | — |
| GET | `/queries/accounts/{id}/watch` | — (SSE) |

### Exemple de scénario reproductible

```powershell
$id = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/commands/accounts' -ContentType 'application/json' -Body '{"amount":1000}'
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/commands/accounts/$id/credit" -ContentType 'application/json' -Body '{"amount":500}'
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/commands/accounts/$id/debit" -ContentType 'application/json' -Body '{"amount":200}'
Invoke-RestMethod "http://localhost:8080/queries/accounts/$id" | ConvertTo-Json -Depth 8
```

Solde attendu : 1 300. Pour tester SSE, ouvrir un terminal avec `curl.exe -N "http://localhost:8080/queries/accounts/$id/watch"`, puis effectuer un crédit de 100 dans un autre terminal en y renseignant le même identifiant. Le solde attendu devient 1 400. Attendre la mise à jour de la projection si nécessaire.

## 9. Réalisations et résultats

Les neuf premières illustrations sont des captures originales du scénario local H2. Les quatre dernières sont des reproductions de sorties terminal réelles du scénario PostgreSQL/Axon Server. Les deux scénarios utilisent des comptes différents.

### 9.1. Démarrage de l'application

Spring Boot démarre sur le port 8080 avec Java 21.

![Démarrage Spring Boot](screenshots/01-application-startup.png)

### 9.2. Documentation Swagger

Swagger expose les endpoints du Command Side et du Query Side.

![Swagger UI](screenshots/02-swagger-endpoints.png)

### 9.3. Création d'un compte

La commande de création retourne un identifiant UUID.

![Création du compte](screenshots/03-create-account.png)

### 9.4. Activation du compte

Le compte créé est automatiquement activé par `AccountActivatedEvent`.

![Activation du compte](screenshots/04-account-activated.png)

### 9.5. Crédit

Une opération de crédit augmente le solde du compte.

![Résultat du crédit](screenshots/05b-credit-result.png)

### 9.6. Débit

Le débit diminue le solde après validation des règles métier.

![Débit du compte](screenshots/06-debit-account.png)

### 9.7. Solde insuffisant

Une tentative de débit de 2 000 est rejetée. Dans cette version, le rejet est exposé sous forme de HTTP 500 ; le solde reste inchangé.

![Rejet du débit](screenshots/07-insufficient-balance.png)

### 9.8. Consultation des comptes

Le Query Side permet de consulter les comptes enregistrés dans les projections.

![Liste des comptes](screenshots/08-all-accounts.png)

### 9.9. Historique bancaire

Le relevé associe le compte à ses opérations de crédit et de débit.

![Historique bancaire](screenshots/09-account-statement.png)

### 9.10. Connexion à PostgreSQL et Axon Server

Le profil `axon` établit une connexion PostgreSQL et une connexion Axon Server sur le port 8124. Les handlers sont enregistrés auprès du serveur.

![Connexion Axon et PostgreSQL](screenshots/10-axon-postgresql.png)

### 9.11. Streaming SSE en temps réel

Le flux transmet deux opérations existantes (crédit de 500 et débit de 200), puis reçoit automatiquement un nouveau crédit de 100.

![Streaming SSE](screenshots/11-sse-live.png)

### 9.12. Vérification finale des soldes

La requête `GET /queries/accounts` retourne HTTP 200 avec deux comptes activés. Le compte utilisé pour le scénario Axon possède un solde de 1 400.

![Soldes finaux](screenshots/12-final-accounts.png)

### 9.13. Projections PostgreSQL

Les tables `account` et `account_operation` contiennent les données du modèle de lecture. L'illustration correspond à l'état intermédiaire avant le dernier crédit SSE.

![Projections PostgreSQL](screenshots/13-postgresql-projections.png)

## 10. Résolution des difficultés techniques

- **Java :** configuration de `JAVA_HOME` sur JDK 21 pour résoudre `release version 21 not supported`.
- **Sérialisation des listes :** remplacement de `List<Account>` par `Account[]` dans le handler de `GetAllAccountsQuery` et utilisation de `ResponseTypes.instanceOf(Account[].class)` dans le contrôleur. Cela préserve le type de réponse lors du transport.
- **Records Java :** abandon de XStream pour les messages après une erreur de désérialisation des records. La configuration finale conserve Jackson pour les messages et les événements.
- **Ancien processus :** arrêt de l'ancienne application occupant le port 8080, recompilation et redémarrage avec le profil `axon`.
- **Débogage :** retrait des propriétés temporaires d'affichage des traces dans `application-axon.properties` après les tests.

## 11. Bilan des validations

| Test | Résultat observé |
|---|---|
| Compilation Maven Java 21 | BUILD SUCCESS |
| Création et activation | Réussies |
| Crédit et débit | Réussis |
| Débit supérieur au solde (H2) | Rejeté, solde conservé |
| PostgreSQL et Axon Server | Connexions établies |
| Consultation des comptes avec Axon | HTTP 200 |
| Historique avec Axon | HTTP 200 |
| Conservation des comptes après redémarrage | Confirmée |
| SSE initial et nouvelle opération | Confirmés |
| Solde final du compte testé avec Axon | 1 400 |

Les tests fonctionnels réalisés avec PostgreSQL et Axon Server confirment le bon fonctionnement du scénario complet : création de compte, activation, opérations de crédit et débit, changement de statut, consultation du relevé et réception en temps réel via SSE. L'ensemble des règles métier (solde positif, compte activé, solde suffisant) est correctement appliqué par l'agrégat, et les projections JPA sont maintenues à jour par les event handlers. La persistance dans PostgreSQL garantit la conservation des comptes et de leur historique entre les redémarrages de l'application.

## 12. Conclusion

Cette activité illustre la séparation des responsabilités entre commandes et requêtes, la reconstruction de l'état à partir des événements, la mise à jour des projections persistantes et la diffusion réactive des opérations bancaires. Les tests fonctionnels réalisés avec PostgreSQL et Axon Server confirment le fonctionnement du scénario principal, jusqu'à la réception en temps réel d'une nouvelle opération et la vérification du solde final.

## Références pédagogiques

- [Cours CQRS et Event Sourcing](https://www.youtube.com/watch?v=AVpyvoJI4Cc)
- [Activité pratique — Axon et Spring Cloud](https://www.youtube.com/watch?v=ZxE9mbvu0og)

## Interface Axon Server

Interface de supervision du serveur Axon sur le port 8024.

![Axon Server](screenshots/14-axon-server.png)
