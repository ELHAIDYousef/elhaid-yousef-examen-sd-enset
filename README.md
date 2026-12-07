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
