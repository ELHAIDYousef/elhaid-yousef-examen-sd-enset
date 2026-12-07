# Examen Systèmes Distribués Agentiques — Bénéficiaires et virements

> **Étudiant :** Yousef ELHAID — GLSID, ENSET Mohammedia
> **Encadrant :** Pr. Mohamed YOUSSFI

Preuve de concept (POC) d'une application web permettant aux clients d'une banque de gérer leurs **bénéficiaires** et leurs **virements**, basée sur une architecture micro-services **CQRS + Event Sourcing** (Spring Boot, Spring Cloud, Axon Framework, Spring AI / MCP, Angular).

## 1. Préparation du projet

- Dépôt GitHub : `elhaid-yousef-examen-sd-enset` (privé pendant l'épreuve, public à la fin)
- Un **projet Maven multi-modules** : un module par micro-service (le `pom.xml` racine liste les modules)
- Commits réguliers toutes les 15 minutes

| Module | Port | Rôle |
|---|---|---|
| `beneficiary-service` | 8081 | Gestion des bénéficiaires (CQRS + Event Sourcing) |
| `transfer-service` | 8082 | Gestion des virements (CQRS + Event Sourcing) |
| `chat-bot-service` | 8083 | Assistant conversationnel (Spring AI + MCP) |
| `discovery-service` | 8761 | Enregistrement et découverte des services (Eureka) |
| `gateway-service` | 8888 | Passerelle API (Spring Cloud Gateway réactif) |
| `config-service` | 9999 | Configuration centralisée (Spring Cloud Config) |
| `frontend-angular` | 4200 | Interface web (hors Maven) |

**Stack :** Java 21 · Spring Boot 4.1.3 · Spring Cloud 2025.1.5 · Axon Framework 4.13 + Axon Server · Spring AI 2.0 · PostgreSQL · Angular 21 · Docker Compose

**Compiler tous les modules :**
```bash
./mvnw clean package -DskipTests
```

## 2. Architecture technique et diagramme de classes global

### 2.1 Architecture technique

```mermaid
flowchart TB
    WEB["Navigateur Web / Mobile<br/>Angular 21 · :4200"]

    subgraph DC["Docker Compose"]
        GW["gateway-service · :8888<br/>Spring Cloud Gateway (réactif)"]
        DS["discovery-service · :8761<br/>Eureka Server"]
        CS["config-service · :9999<br/>Spring Cloud Config"]
        CR[("config-repo")]
        BS["beneficiary-service · :8081<br/>commande + lecture + serveur MCP"]
        TS["transfer-service · :8082<br/>commande + lecture + serveur MCP"]
        CB["chat-bot-service · :8083<br/>EbankAIAgent + client MCP"]
        AX["Axon Server · :8024 / :8124<br/>Command Bus · Event Bus · Query Bus · Event Store"]
        DB1[("PostgreSQL<br/>beneficiary_db")]
        DB2[("PostgreSQL<br/>transfer_db")]
    end

    LLM["LLM OpenAI<br/>clé API dans .env"]

    WEB -->|"REST / JSON"| GW
    GW -.->|"découverte"| DS
    GW -.->|"configuration"| CS
    CS --- CR
    GW --> BS
    GW --> TS
    GW -->|"/chat/**"| CB
    BS <==>|"MCP"| CB
    TS <==>|"MCP"| CB
    CB --> LLM
    BS --> DB1
    TS --> DB2
    BS <-->|"gRPC"| AX
    TS <-->|"gRPC"| AX
```

| Composant | Port | Rôle | Technologie |
|---|---|---|---|
| frontend-angular | 4200 | Interface web (responsive, utilisable sur mobile) | Angular 21, Bootstrap |
| gateway-service | 8888 | Point d'entrée unique, routage vers les micro-services, CORS | Spring Cloud Gateway (version réactive, WebFlux) |
| discovery-service | 8761 | Enregistrement et découverte des micro-services | Eureka Server |
| config-service | 9999 | Configuration centralisée (fichiers de `config-repo/`) | Spring Cloud Config Server |
| beneficiary-service | 8081 | Gestion des bénéficiaires (CQRS + Event Sourcing) + serveur MCP | Spring Boot, Axon Framework, Spring AI MCP Server |
| transfer-service | 8082 | Gestion des virements (CQRS + Event Sourcing) + serveur MCP | Spring Boot, Axon Framework, Spring AI MCP Server |
| chat-bot-service | 8083 | Assistant conversationnel, interroge la partie lecture via MCP | Spring AI (OpenAI, MCP Client) |
| Axon Server | 8024 / 8124 | Broker de messages (commandes, événements, requêtes) + Event Store | Axon Server |
| PostgreSQL | 5432 | Bases de lecture : `beneficiary_db`, `transfer_db` | PostgreSQL |
| pgAdmin | 5050 | Administration de PostgreSQL | pgAdmin 4 |

**Choix clés**
- **Écriture** : l'état des agrégats est reconstruit à partir des événements stockés dans l'**Event Store** d'Axon Server (Event Sourcing).
- **Lecture** : chaque service projette ses événements dans sa propre base PostgreSQL (CQRS).
- Les micro-services communiquent **de manière asynchrone via Axon Server** (gRPC) : aucun appel HTTP direct entre services métier.
- Le chatbot n'accède qu'à la **partie lecture** : les outils MCP passent par le `QueryGateway`.
- La clé de l'API OpenAI est stockée dans un fichier **`.env`** (non versionné).

### 2.2 Flux CQRS dans un micro-service

```mermaid
sequenceDiagram
    autonumber
    actor C as Client
    participant CC as BeneficiaryCommandController
    participant AX as Axon Server
    participant AG as BeneficiaryAggregate
    participant EH as BeneficiaryEventHandler
    participant DB as PostgreSQL
    participant QH as BeneficiaryQueryHandler
    participant QC as BeneficiaryQueryController

    C->>CC: POST /commands/beneficiaries/create
    CC->>AX: CommandGateway.send(CreateBeneficiaryCommand)
    AX->>AG: @CommandHandler (vérification du RIB)
    AG->>AX: apply(BeneficiaryCreatedEvent) → Event Store
    AX-->>C: id du bénéficiaire
    AX->>EH: @EventHandler(BeneficiaryCreatedEvent)
    EH->>DB: save(Beneficiary)
    C->>QC: GET /query/beneficiaries/all
    QC->>AX: QueryGateway.query(GetAllBeneficiariesQuery)
    AX->>QH: @QueryHandler
    QH->>DB: findAll()
    QH-->>C: liste des bénéficiaires (JSON)
```

### 2.3 Diagramme de classes global

```mermaid
classDiagram
    direction LR
    class PersonType {
        <<enumeration>>
        PHYSICAL
        LEGAL
    }
    class BeneficiaryAggregate {
        <<Aggregate>>
        -String beneficiaryId
        -String lastName
        -String firstName
        -String rib
        -PersonType type
        +BeneficiaryAggregate(CreateBeneficiaryCommand cmd)
        +handle(UpdateBeneficiaryCommand cmd) void
        +handle(DeleteBeneficiaryCommand cmd) void
        -checkRibWithBankService(String rib) boolean
    }
    class Beneficiary {
        <<Entity>>
        -String id
        -String lastName
        -String firstName
        -String rib
        -PersonType type
    }
    class TransferType {
        <<enumeration>>
        NORMAL
        INSTANT
    }
    class TransferStatus {
        <<enumeration>>
        PENDING
        EXECUTED
        REJECTED
        CANCELED
        +canTransitionTo(TransferStatus next) boolean
    }
    class TransferAggregate {
        <<Aggregate>>
        -String transferId
        -String beneficiaryId
        -String sourceRib
        -double amount
        -String description
        -Instant date
        -TransferType type
        -TransferStatus status
        +TransferAggregate(CreateTransferCommand cmd)
        +handle(UpdateTransferStatusCommand cmd) void
        -getAccountBalance(String rib) double
    }
    class Transfer {
        <<Entity>>
        -String id
        -String beneficiaryId
        -String sourceRib
        -double amount
        -String description
        -Instant date
        -TransferType type
        -TransferStatus status
    }
    BeneficiaryAggregate ..> Beneficiary : événements → projection
    TransferAggregate ..> Transfer : événements → projection
    Beneficiary --> PersonType
    Transfer --> TransferType
    Transfer --> TransferStatus
    Transfer "0..*" --> "1" Beneficiary : beneficiaryId
```

- **«Aggregate»** = modèle d'écriture (état reconstruit depuis l'Event Store). **«Entity»** = modèle de lecture (table PostgreSQL).
- `Transfer.beneficiaryId` est une **référence logique** vers un bénéficiaire d'un autre micro-service (pas de clé étrangère : chaque service a sa propre base).

| Énoncé | Code |
|---|---|
| nom, prénom, RIB, type de personne (physique / morale) | `lastName`, `firstName`, `rib`, `PersonType` (`PHYSICAL` / `LEGAL`) |
| identifiant du bénéficiaire, RIB du compte débité, montant, description, date | `beneficiaryId`, `sourceRib`, `amount`, `description`, `date` |
| type (normal / instantané), état | `TransferType` (`NORMAL` / `INSTANT`), `TransferStatus` (`PENDING`, `EXECUTED`, `REJECTED`, `CANCELED`) |

### 2.4 Commandes, événements et requêtes

| Service | Commande | Événement | Règles métier |
|---|---|---|---|
| beneficiary-service | `CreateBeneficiaryCommand` | `BeneficiaryCreatedEvent` | nom, prénom et type obligatoires ; RIB valide (24 chiffres + validation simulée par une méthode privée) |
| beneficiary-service | `UpdateBeneficiaryCommand` | `BeneficiaryUpdatedEvent` | mêmes règles ; bénéficiaire non supprimé |
| beneficiary-service | `DeleteBeneficiaryCommand` | `BeneficiaryDeletedEvent` | bénéficiaire non déjà supprimé |
| transfer-service | `CreateTransferCommand` | `TransferCreatedEvent` (état `PENDING`) | montant > 100 DH ; solde du compte débité ≥ montant (vérification simulée par une méthode privée) |
| transfer-service | `UpdateTransferStatusCommand` | `TransferStatusUpdatedEvent` | transition d'état autorisée (voir question 4) |

| Service | Requêtes |
|---|---|
| beneficiary-service | `GetAllBeneficiariesQuery`, `GetBeneficiaryByIdQuery`, `SearchBeneficiariesQuery` |
| transfer-service | `GetAllTransfersQuery`, `GetTransferByIdQuery`, `GetTransfersByBeneficiaryQuery`, `GetTransfersByStatusQuery` |

## 3. beneficiary-service (CQRS + Event Sourcing)

Micro-service des bénéficiaires, port **8081**. Le côté **écriture** (`commands/`) passe par l'agrégat `BeneficiaryAggregate` et l'Event Store d'**Axon Server** ; le côté **lecture** (`query/`) est une projection dans **PostgreSQL** (`beneficiary_db`). Les deux côtés ne s'importent jamais.

**Infrastructure** (PostgreSQL, pgAdmin, Axon Server) :
```bash
docker compose up -d
./mvnw -q -DskipTests package
java -jar beneficiary-service/target/beneficiary-service-0.0.1-SNAPSHOT.jar
```
PostgreSQL est publié sur le port **5433** de la machine hôte, pgAdmin sur http://localhost:5050 (`admin@enset.ma` / `admin`), Axon Server sur http://localhost:8024.

| Méthode | URL | Rôle |
|---|---|---|
| POST | `/commands/beneficiaries/create` | Créer un bénéficiaire (retourne l'identifiant) |
| PUT | `/commands/beneficiaries/update/{id}` | Modifier un bénéficiaire |
| DELETE | `/commands/beneficiaries/delete/{id}` | Supprimer un bénéficiaire |
| GET | `/commands/beneficiaries/events/{id}` | Événements de l'agrégat |
| GET | `/query/beneficiaries` | Tous les bénéficiaires |
| GET | `/query/beneficiaries/{id}` | Un bénéficiaire (404 s'il n'existe pas) |
| GET | `/query/beneficiaries/search?keyword=` | Recherche par nom ou prénom |

**Règles métier** (dans `BeneficiaryAggregate`) :
- `lastName`, `firstName` et `type` (`PHYSICAL` ou `LEGAL`) sont obligatoires ;
- le **RIB** contient exactement 24 chiffres **et** est validé par la méthode privée `checkRibWithBankService`, qui simule le service REST de validation de la banque : la clé (2 derniers chiffres) doit valoir `97 - ((22 premiers chiffres × 100) mod 97)` ;
- après une suppression, toute commande sur l'agrégat est refusée (`markDeleted`) ;
- toute erreur métier renvoie **HTTP 400** avec le message.

**Tests :**
```bash
curl -X POST localhost:8081/commands/beneficiaries/create -H 'Content-Type: application/json' \
  -d '{"lastName":"Alaoui","firstName":"Sara","rib":"012345678901234567890104","type":"PHYSICAL"}'
curl -X POST localhost:8081/commands/beneficiaries/create -H 'Content-Type: application/json' \
  -d '{"lastName":"Alaoui","firstName":"Sara","rib":"012345678901234567890199","type":"PHYSICAL"}'   # RIB refusé
curl localhost:8081/query/beneficiaries
curl "localhost:8081/query/beneficiaries/search?keyword=ala"
```
RIB valides pour les tests : `012345678901234567890104` et `123456789012345678901234`.

## 4. transfer-service (CQRS + Event Sourcing)

Micro-service des virements, port **8082**, base PostgreSQL `transfer_db`. Même organisation que `beneficiary-service` : `commands/` (agrégat `TransferAggregate`, Event Store Axon Server) et `query/` (projection JPA).

| Méthode | URL | Rôle |
|---|---|---|
| POST | `/commands/transfers/create` | Créer un virement (statut `PENDING`) |
| PUT | `/commands/transfers/status/{id}` | Changer le statut (`{"status":"EXECUTED"}`) |
| GET | `/commands/transfers/events/{id}` | Événements de l'agrégat |
| GET | `/query/transfers` | Tous les virements |
| GET | `/query/transfers/{id}` | Un virement |
| GET | `/query/transfers/beneficiary/{beneficiaryId}` | Virements d'un bénéficiaire |
| GET | `/query/transfers/status/{status}` | Virements dans un statut |

**Règles à la création** (dans `TransferAggregate`) :
- le **montant doit être strictement supérieur à 100 DH** (sinon `InvalidAmountException`) ;
- le **solde du compte débité doit couvrir le montant** : la méthode privée `getAccountBalance` simule le service des comptes (10 000 DH par défaut, **500 DH** pour le RIB de démonstration `123456789012345678901234`) ; sinon `InsufficientBalanceException` ;
- le statut initial est `PENDING` et la date est celle de la création.

**Transitions de statut autorisées** (`TransferStatus.canTransitionTo`) :

| De → Vers | Autorisé ? |
|---|---|
| `PENDING` → `EXECUTED` ou `REJECTED` | oui |
| `PENDING` → `CANCELED` | oui, **seulement si le type est `NORMAL`** (un virement `INSTANT` ne peut pas être annulé) |
| `EXECUTED`, `REJECTED`, `CANCELED` → tout | non (états finaux) |
| un statut → le même statut | non |

```mermaid
stateDiagram-v2
    [*] --> PENDING : création (montant > 100, solde suffisant)
    PENDING --> EXECUTED : exécuter
    PENDING --> REJECTED : rejeter
    PENDING --> CANCELED : annuler (NORMAL seulement)
    EXECUTED --> [*]
    REJECTED --> [*]
    CANCELED --> [*]
```

Une transition interdite renvoie **HTTP 400** avec un message clair (`Transition EXECUTED -> CANCELED is not allowed`).

**Tests :**
```bash
curl -X POST localhost:8082/commands/transfers/create -H 'Content-Type: application/json' \
  -d '{"beneficiaryId":"b1","sourceRib":"012345678901234567890104","amount":250,"description":"Loyer","type":"NORMAL"}'
curl -X PUT localhost:8082/commands/transfers/status/{id} -H 'Content-Type: application/json' -d '{"status":"EXECUTED"}'
curl localhost:8082/query/transfers/status/EXECUTED
```

## 5. chat-bot-service (Spring AI + MCP)

Assistant conversationnel, port **8083**. Il lit les données des services métier **uniquement par leur côté lecture**, grâce au protocole **MCP** (Model Context Protocol, transport *streamable HTTP*).

- **Serveurs MCP** : `beneficiary-service` et `transfer-service` exposent leurs outils sur `/mcp`. Les outils sont les méthodes de `query/services/BeneficiaryQueryService` et `TransferQueryService` (annotées `@McpTool`), qui passent par le `QueryGateway` d'Axon : aucun outil ne peut modifier une donnée.
- **Client MCP + LLM** : `agent/EbankAIAgent` utilise un `ChatClient` (OpenAI, modèle `gpt-4o` par défaut), une mémoire de conversation (`MessageChatMemoryAdvisor`), les outils MCP (`ToolCallbackProvider`) et un prompt système en français.
- La clé `OPENAI_API_KEY` est lue dans le fichier `.env` (ignoré par Git). Copier `.env.example` en `.env` et renseigner la clé.

| Outil MCP | Service | Rôle |
|---|---|---|
| `getAllBeneficiaries`, `getBeneficiaryById`, `searchBeneficiaries` | beneficiary-service | Lire les bénéficiaires |
| `getAllTransfers`, `getTransferById`, `getTransfersByBeneficiary`, `getTransfersByStatus` | transfer-service | Lire les virements |

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/chat?query=` | Réponse complète (`text/plain`) |
| GET | `/chatStream?query=` | Réponse en flux (`text/event-stream`) |

**Tests :**
```bash
npx -y @modelcontextprotocol/inspector --cli http://localhost:8081/mcp --transport http --method tools/list
npx -y @modelcontextprotocol/inspector --cli http://localhost:8082/mcp --transport http --method tools/list
curl -G localhost:8083/chat --data-urlencode "query=Quels sont mes bénéficiaires ?"
curl -G localhost:8083/chat --data-urlencode "query=Combien de virements ont le statut EXECUTED ?"
```
Lancer d'abord `beneficiary-service` et `transfer-service` : le chatbot s'y connecte au démarrage.

## 6. Spring Cloud : discovery, gateway et configuration

| Service | Port | Rôle |
|---|---|---|
| `discovery-service` | 8761 | Serveur **Eureka** : annuaire des micro-services (http://localhost:8761) |
| `config-service` | 9999 | **Spring Cloud Config Server** (profil `native`) : sert les fichiers du dossier `config-repo/` |
| `gateway-service` | 8888 | **Spring Cloud Gateway réactif** : point d'entrée unique, avec CORS pour `http://localhost:4200` |

**Configuration centralisée.** Le dossier `config-repo/` contient `application.properties` (commun) et un fichier par service avec ses profils `-dev` / `-prod` (`beneficiary-service`, `transfer-service`, `chat-bot-service`). Chaque valeur a une valeur par défaut `${VARIABLE:défaut}`, donc une variable d'environnement (Docker) garde la priorité. Les services lisent leur configuration avec `spring.config.import=optional:configserver:...` et s'enregistrent dans Eureka. Les classes `config/BeneficiaryConfigParams` et `config/TransferConfigParams` (`@ConfigurationProperties`) lisent les paramètres, visibles sur `/testConfig1` et `/testConfig2`.

**Routes de la passerelle** (`application.yml`, étape 1 : routes statiques, puis étape 2 : routes dynamiques par Eureka) :

| Chemin | Service |
|---|---|
| `/commands/beneficiaries/**`, `/query/beneficiaries/**` | `BENEFICIARY-SERVICE` |
| `/commands/transfers/**`, `/query/transfers/**` | `TRANSFER-SERVICE` |
| `/chat`, `/chatStream` | `CHAT-BOT-SERVICE` |
| `/<nom-du-service>/**` | route dynamique (ex. `/beneficiary-service/query/beneficiaries`) |

**Lancer** (chaque service depuis le dossier de son module, dans cet ordre : discovery, config, beneficiary, transfer, gateway, chat-bot) :
```bash
docker compose up -d
./mvnw -q -DskipTests package
cd discovery-service && java -jar target/discovery-service-0.0.1-SNAPSHOT.jar
```

**Tests :**
```bash
curl localhost:8761/eureka/apps -H 'Accept: application/json'
curl localhost:9999/beneficiary-service/dev
curl localhost:8081/testConfig2
curl localhost:8888/query/beneficiaries
curl localhost:8888/query/transfers/status/PENDING
curl -G localhost:8888/chat --data-urlencode "query=Quels sont mes bénéficiaires ?"
```

## 7. frontend-angular (Angular 21)

Application web **responsive** (Bootstrap 5, la barre de navigation se replie sur mobile), port **4200**. Tous les appels passent par la passerelle `http://localhost:8888`. Composants standalone, `inject()`, signaux, formulaires réactifs, `LoadingService` + `loading.interceptor.ts`.

| Page | Route | Contenu |
|---|---|---|
| Bénéficiaires | `/beneficiaries` | liste, recherche par nom, modification, suppression avec confirmation |
| Nouveau / modifier | `/beneficiaries/new`, `/beneficiaries/edit/:id` | formulaire (RIB = 24 chiffres), erreur du serveur affichée |
| Virements | `/transfers` | liste, filtre par statut, badges colorés, boutons Exécuter / Rejeter / Annuler affichés seulement si la transition est permise |
| Nouveau virement | `/transfers/new` | bénéficiaire choisi dans la liste, RIB débité, montant > 100, type, description |
| Détails | `/transfers/:id` | données du virement et historique des événements (`/commands/transfers/events/{id}`) |
| Assistant | `/chatbot` | question au chatbot, réponse en flux (`/chatStream`) rendue en Markdown (`ngx-markdown`) |

```bash
cd frontend-angular
npm install
npx ng serve        # http://localhost:4200
npx ng build
```

## 8. DevOps : Docker, Docker Compose et pipeline

- Un `Dockerfile` par service Java (`eclipse-temurin:21-jre`, copie du jar construit par Maven) ; `frontend-angular/Dockerfile` en deux étapes (build Node, puis `nginx:alpine` avec repli SPA dans `nginx.conf`).
- `docker-compose.yml` démarre toute l'application : PostgreSQL (+ `postgres-init/` qui crée `beneficiary_db` et `transfer_db`), pgAdmin, Axon Server, discovery, config, gateway, beneficiary, transfer, chat-bot et frontend. Des *healthchecks* et `depends_on: condition: service_healthy` imposent l'ordre de démarrage. Les adresses sont passées par variables d'environnement (`DB_SERVER`, `AXON_SERVER`, `DISCOVERY_SERVICE_URL`, `CONFIG_SERVER_URL`, `BENEFICIARY_MCP_URL`, `TRANSFER_MCP_URL`, `CONFIG_REPO`). La clé `OPENAI_API_KEY` est lue dans `.env`.
- `deploy.sh` est le pipeline (Docker seulement) : **1. build** Maven → **2. images** `docker compose build` → **3. déploiement** `docker compose up -d` → **4. tests HTTP** (Eureka, config, routes de la passerelle, création d'un bénéficiaire, frontend). Le script s'arrête en erreur si un test échoue.

```bash
cp .env.example .env     # renseigner OPENAI_API_KEY
./deploy.sh
docker compose ps
```
