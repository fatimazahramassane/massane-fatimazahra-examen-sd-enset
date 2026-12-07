
<div align="center">

#  Banking Management System

### Gestion distribuée des bénéficiaires et des virements bancaires

**Architecture Microservices · CQRS · Event Sourcing · Intelligence Artificielle · MCP**

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.15-6DB33F?logo=springboot&logoColor=white)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.0.0-6DB33F)
![Axon](https://img.shields.io/badge/Axon-4.12.0-blue)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![OpenAI](https://img.shields.io/badge/OpenAI-GPT--4.1--mini-412991)
![MCP](https://img.shields.io/badge/Protocol-MCP-purple)
![H2](https://img.shields.io/badge/Database-H2-blue)

**Réalisé par : MASSANE Fatima-Zahra**

Master Systèmes Distribués et Intelligence Artificielle (SDIA)  
ENSET Mohammedia — 2026–2027

**Encadré par : Pr. Mohamed YOUSSFI**

[ Rapport d'examen](Rapport_MASSANE_Fatima-Zahra.pdf) · [Architecture](#architecture-globale) · [Démarrage](#installation-et-démarrage) · [Démonstration](#démonstration-de-lapplication)

</div>

---

## Présentation du projet

Ce projet a été réalisé dans le cadre de l'examen de **Systèmes Distribués Agentiques**.

Il consiste à développer une preuve de concept (POC) d'une application bancaire distribuée permettant aux utilisateurs de gérer leurs bénéficiaires, d'effectuer des virements et de consulter leurs informations bancaires à travers un assistant conversationnel intelligent.

L'application repose sur une architecture microservices utilisant les patterns **CQRS** et **Event Sourcing**, avec Axon Framework pour la gestion des commandes et des événements.

L'intégration de **Spring AI**, **OpenAI** et du **Model Context Protocol (MCP)** permet au chatbot de consulter les données métier à travers des outils dédiés en lecture seule.

![Interface principale](captures/Interface%20APP.png)

---

## Table des matières

- [Fonctionnalités](#fonctionnalités)
- [Architecture globale](#architecture-globale)
- [Diagramme de classes](#diagramme-de-classes)
- [Stack technique](#stack-technique)
- [Microservices](#microservices)
- [CQRS et Event Sourcing](#cqrs-et-event-sourcing)
- [Règles métier](#règles-métier)
- [API REST](#api-rest)
- [Assistant intelligent et MCP](#assistant-intelligent-et-mcp)
- [Démonstration de l'application](#démonstration-de-lapplication)
- [Infrastructure distribuée](#infrastructure-distribuée)
- [Installation et démarrage](#installation-et-démarrage)
- [Tests et validation](#tests-et-validation)
- [Structure du projet](#structure-du-projet)
- [Rapport d'examen](#rapport-dexamen)
- [Limites et perspectives](#limites-et-perspectives)
- [Auteur](#auteur)

---

## Fonctionnalités

### Gestion des bénéficiaires

- Création d'un bénéficiaire.
- Consultation des bénéficiaires enregistrés.
- Modification des informations.
- Suppression d'un bénéficiaire.
- Validation simulée du RIB bancaire.
- Gestion des personnes physiques et morales.
- Traçabilité des opérations avec Event Sourcing.

### Gestion des virements

- Création d'un ordre de virement.
- Vérification de l'existence du bénéficiaire.
- Validation du montant.
- Gestion des virements normaux et instantanés.
- Exécution, rejet et annulation des virements.
- Vérification simulée du solde bancaire.
- Consultation de l'historique des virements.

### Assistant conversationnel intelligent

- Interaction en langage naturel.
- Intégration d'OpenAI avec Spring AI.
- Découverte et utilisation des outils MCP.
- Consultation des bénéficiaires et des virements.
- Gestion des identifiants invalides ou inexistants.
- Accès aux données métier en lecture seule.

### Infrastructure distribuée

- Découverte dynamique des microservices avec Eureka.
- Routage centralisé avec Spring Cloud Gateway.
- Configuration centralisée avec Spring Cloud Config.
- Gestion des événements avec Axon Server.
- Persistance des projections dans H2.

---

## Architecture globale

L'architecture repose sur six modules Maven indépendants, communiquant à travers des mécanismes synchrones et événementiels.

Le frontend React communique avec les microservices métier exclusivement à travers l'API Gateway.

<div align="center">

![Architecture globale](documentation/architecture.svg)

*Figure 1 — Architecture globale du système distribué*

</div>

### Principes de communication

| Communication | Technologie |
|---|---|
| Frontend vers API Gateway | HTTP / REST |
| Gateway vers microservices | Spring Cloud LoadBalancer et Eureka |
| Services métier vers Axon Server | gRPC |
| Gestion des commandes et événements | Axon Framework |
| Chatbot vers services métier | MCP Streamable HTTP |
| Chatbot vers modèle de langage | OpenAI API |
| Configuration des services | Spring Cloud Config |

---

## Diagramme de classes

Le diagramme suivant présente les principaux composants métier, les agrégats, les commandes, les événements, les projections et les outils MCP.

<div align="center">

![Diagramme de classes](documentation/classes.svg)

*Figure 2 — Diagramme de classes global*

</div>

---

## Stack technique

| Domaine | Technologies |
|---|---|
| Langage backend | Java 17 |
| Framework backend | Spring Boot 3.5.15 |
| Architecture distribuée | Spring Cloud 2025.0.0 |
| CQRS et Event Sourcing | Axon Framework 4.12.0 |
| Event Store | Axon Server |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway WebFlux |
| Configuration | Spring Cloud Config |
| Intelligence artificielle | Spring AI 1.1.8 |
| Modèle de langage | OpenAI GPT-4.1-mini |
| Protocole d'intégration IA | Model Context Protocol |
| Base de données | H2 |
| Frontend | React 19, Vite |
| Conteneurisation | Docker |
| Gestion des dépendances | Maven |
| Tests d'intégration | Python |
| Gestion de versions | Git et GitHub |

---

## Microservices

| Service | Port | Responsabilité |
|---|---:|---|
| `api-gateway` | 8080 | Routage réactif des requêtes |
| `beneficiary-service` | 8081 | Gestion CQRS des bénéficiaires et serveur MCP |
| `transfer-service` | 8082 | Gestion CQRS des virements et serveur MCP |
| `chat-bot-service` | 8085 | Assistant intelligent, OpenAI et client MCP |
| `discovery-service` | 8761 | Enregistrement et découverte des services |
| `config-service` | 8888 | Configuration centralisée |
| Axon Server | 8024 / 8124 | Event Store et communication gRPC |
| Frontend React | 4173 | Interface utilisateur |

---

## CQRS et Event Sourcing

### Command Query Responsibility Segregation

Le pattern CQRS permet de séparer les opérations d'écriture des opérations de lecture.

- **Command Side :** réception des commandes, validation des règles métier et production des événements.
- **Query Side :** consultation des projections de lecture stockées dans H2.

```mermaid
flowchart LR
    U[Frontend React] --> G[API Gateway]
    G --> C[REST Controller]
    C --> CG[Command Gateway]
    CG --> A[Aggregate]
    A --> E[Domain Event]
    E --> ES[(Axon Event Store)]
    ES --> P[Event Projection]
    P --> DB[(H2 Database)]
    C --> Q[Read Operations]
    Q --> DB
```

### Event Sourcing

Les changements d'état des agrégats sont enregistrés sous forme d'événements dans Axon Server.

L'état courant d'un agrégat peut être reconstruit en rejouant ses événements.

#### Événements des bénéficiaires

| Commande | Événement |
|---|---|
| Create | Created |
| Update | Updated |
| Delete | Deleted |

#### Événements des virements

| Commande | Événement |
|---|---|
| Create | Created |
| ChangeStatus | StatusChanged |

### Consultation de l'Event Store

![Event Store Axon](captures/Event%20store%20search.png)

*Consultation des événements métier enregistrés dans Axon Server.*

La capture présente les identifiants des agrégats, les numéros de séquence, les types d'événements et leurs horodatages.

Un total de **21 événements** était enregistré au moment de cette capture.

---

## Règles métier

### Bénéficiaires

| Attribut | Description |
|---|---|
| `id` | Identifiant unique UUID |
| `nom` | Nom du bénéficiaire |
| `prenom` | Prénom du bénéficiaire |
| `rib` | RIB bancaire |
| `type` | PHYSIQUE ou MORALE |

La validation simulée du RIB impose :

- Exactement 24 chiffres.
- Une valeur différente de 24 zéros.
- Une validation avant la production de l'événement métier.

### Virements

| Attribut | Description |
|---|---|
| `id` | Identifiant unique UUID |
| `beneficiaryId` | Identifiant du bénéficiaire |
| `ribSource` | RIB du compte source |
| `montant` | Montant du virement |
| `description` | Description de l'opération |
| `date` | Date de création |
| `type` | NORMAL ou INSTANTANE |
| `statut` | État du virement |

Les principales contraintes sont :

- Le bénéficiaire doit exister.
- Le montant doit être strictement supérieur à 100 DH.
- Le solde simulé est de 10 000 DH.
- Un nouveau virement possède le statut PENDING.
- Une demande d'exécution dépassant le solde simulé entraîne un rejet.
- Les statuts finaux ne peuvent plus être modifiés.

### Cycle de vie d'un virement

```mermaid
stateDiagram-v2
    [*] --> PENDING : Création
    PENDING --> EXECUTED : Exécution avec solde suffisant
    PENDING --> REJECTED : Rejet ou solde insuffisant
    PENDING --> CANCELED : Annulation
    EXECUTED --> [*]
    REJECTED --> [*]
    CANCELED --> [*]
```

---

## API REST

Toutes les API métier sont accessibles via la passerelle :

```text
http://localhost:8080
```

### Beneficiary Service

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/beneficiaries` | Lister les bénéficiaires |
| GET | `/api/beneficiaries/{id}` | Consulter un bénéficiaire |
| POST | `/api/beneficiaries` | Créer un bénéficiaire |
| PUT | `/api/beneficiaries/{id}` | Modifier un bénéficiaire |
| DELETE | `/api/beneficiaries/{id}` | Supprimer un bénéficiaire |

### Transfer Service

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/transfers` | Lister les virements |
| GET | `/api/transfers/{id}` | Consulter un virement |
| POST | `/api/transfers` | Créer un virement |
| PATCH | `/api/transfers/{id}/status` | Modifier le statut |

### Chatbot Service

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/chat` | Envoyer une question au chatbot |

### Exemple de requête chatbot

```json
{
  "message": "Comment effectuer un virement bancaire ?"
}
```

### Codes HTTP

| Code | Signification |
|---:|---|
| 200 | Consultation réussie |
| 201 | Ressource créée |
| 204 | Modification ou suppression réussie |
| 400 | Données ou règle métier invalides |
| 404 | Ressource inexistante |
| 409 | Transition de statut interdite |

### Test de consultation des bénéficiaires

![API bénéficiaires](captures/benficaire.png)

### Test d'un virement exécuté

![Virement exécuté](captures/api-virement-execute.png)

---

## Assistant intelligent et MCP

L'assistant conversationnel repose sur Spring AI et OpenAI.

Le protocole MCP permet au chatbot de découvrir et d'utiliser les outils exposés par les services métier afin de consulter les projections de lecture.

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant F as React
    participant G as API Gateway
    participant C as Chatbot Service
    participant O as OpenAI
    participant M as Serveur MCP
    participant P as Projection H2

    U->>F: Question
    F->>G: POST /api/chat
    G->>C: Transmettre la question
    C->>O: Question et outils disponibles
    O-->>C: Demande d'appel d'outil
    C->>M: tools/call
    M->>P: Consultation
    P-->>M: Données métier
    M-->>C: Résultat MCP
    C->>O: Résultat de l'outil
    O-->>C: Réponse finale
    C-->>G: Réponse
    G-->>F: Affichage
    F-->>U: Réponse conversationnelle
```

### Outils MCP

| Service | Outil | Description |
|---|---|---|
| Beneficiary Service | `find_beneficiary` | Rechercher un bénéficiaire par UUID |
| Beneficiary Service | `list_beneficiaries` | Lister les bénéficiaires |
| Transfer Service | `find_transfer` | Rechercher un virement par UUID |
| Transfer Service | `list_transfers` | Lister les virements |

Les outils exposés consultent les projections métier en lecture seule. Ils ne permettent pas de créer, modifier ou supprimer des ressources.

### Réponse générale OpenAI

![Réponse OpenAI](captures/chatbot-openai-reponse.png)

### Consultation d'un bénéficiaire

![Chatbot MCP bénéficiaire](captures/chatbot-mcp-beneficiaire.png)

La réponse obtenue contient des informations cohérentes avec les données du bénéficiaire enregistré.

### Consultation d'un virement

![Chatbot MCP virement](captures/chatbot-mcp-virement.png)

### Gestion des cas particuliers

| Bénéficiaire inexistant | UUID invalide |
|---|---|
| ![Bénéficiaire inexistant](captures/chatbot-mcp-introuvable.png) | ![UUID invalide](captures/chatbot-uuid-invalide.png) |

### Vérification indépendante du protocole MCP

Le protocole MCP a également été testé indépendamment d'OpenAI à travers les opérations :

- `initialize`
- `tools/list`
- `tools/call`

![Test transport MCP](captures/mcp-consultation.png)

*Validation initiale du transport MCP sur le prototype.*

![Tests MCP projections](captures/mcp-projections.png)

*Synthèse des tests des outils MCP connectés aux projections métier.*

Les réponses conversationnelles sont cohérentes avec les données consultées. Les tests directs des serveurs MCP complètent cette validation.

---

## Démonstration de l'application

Le frontend React propose trois interfaces principales accessibles à travers une navigation par onglets.

### 1. Gestion des bénéficiaires

![Interface bénéficiaires](captures/frontend-beneficiaires.png)

Cette interface permet de créer, consulter, modifier et supprimer les bénéficiaires.

### 2. Gestion des virements

![Interface virements](captures/frontend-virements.png)

Cette interface permet de créer des virements et de suivre leur cycle de vie.

Les différents statuts sont représentés visuellement afin de faciliter la consultation de l'historique.

### 3. Assistant intelligent

![Interface assistant](captures/frontend-assistant.png)

L'utilisateur peut poser des questions en langage naturel concernant les bénéficiaires et les virements.

<details>
<summary>Voir une capture supplémentaire du test de l'assistant</summary>

![Test assistant](captures/test_Assistance.png)

</details>

---

## Infrastructure distribuée

### Eureka Discovery Server

Le serveur Eureka assure l'enregistrement et la découverte dynamique des microservices.

**URL :** http://localhost:8761

![Eureka services](captures/eureka-services-complets.png)

Les cinq services clients sont enregistrés avec le statut **UP** :

- API-GATEWAY
- BENEFICIARY-SERVICE
- TRANSFER-SERVICE
- CHAT-BOT-SERVICE
- CONFIG-SERVICE

Le serveur Eureka ne s'enregistre pas lui-même.

<details>
<summary>Captures supplémentaires du démarrage Eureka</summary>

![Eureka](captures/Site%20eureka.png)

![Enregistrement des services](captures/eureka-services.png)

</details>

### Axon Server

Axon Server assure la gestion du journal des événements et le routage des messages entre les composants Axon.

**Dashboard :** http://localhost:8024

![Dashboard Axon](captures/Axon.jpeg)

Le tableau de bord présente les connexions de Beneficiary Service et Transfer Service au contexte `default`.

### Vérification de l'état de santé

![Axon Health](captures/axon-server.png)

### Spring Cloud Gateway

La passerelle réactive constitue le point d'entrée unique des API métier.

| Route | Destination |
|---|---|
| `/api/beneficiaries/**` | `lb://beneficiary-service` |
| `/api/transfers/**` | `lb://transfer-service` |
| `/api/chat` | `lb://chat-bot-service` |

### Spring Cloud Config

Le serveur de configuration centralise les propriétés des microservices à partir du dossier `config-repo`.

### Persistance H2

Chaque service métier possède sa propre base H2 contenant :

- Les projections de lecture.
- Les jetons de suivi des événements Axon.

Les événements métier restent conservés dans Axon Server.

---

## Installation et démarrage

### Prérequis

Avant de lancer le projet, installer :

- Java JDK 17
- Maven
- Node.js 24
- Docker Engine ou Docker Desktop
- Python
- Git

### 1. Cloner le repository

```bash
git clone https://github.com/fatimazahramassane/massane-fatimazahra-examen-sd-enset.git

cd massane-fatimazahra-examen-sd-enset
```

### 2. Vérifier l'environnement

```powershell
java -version
mvn -version
node -v
npm -v
docker --version
```

### 3. Configurer OpenAI

Dans PowerShell :

```powershell
$env:OPENAI_API_KEY="VOTRE_CLE_API"
$env:OPENAI_CHAT_MODEL="gpt-4.1-mini"
```

> Ne jamais enregistrer une véritable clé API dans le code source ou dans le repository GitHub.

La clé doit être disponible dans le processus qui lance le chatbot.

Sans clé API, les services métier et les outils MCP restent utilisables indépendamment du chatbot.

### 4. Compiler le backend

```powershell
mvn package
```

### 5. Compiler le frontend

```powershell
npm --prefix frontend ci
npm --prefix frontend run build
```

### 6. Démarrer les microservices

Vérifier que Docker Engine est en cours d'exécution, puis lancer :

```powershell
.\scripts\start-local.ps1
```

Le script démarre Axon Server et les microservices.

Attendre la fin du premier cycle d'enregistrement auprès d'Eureka.

### 7. Démarrer le frontend

```powershell
npm --prefix frontend run preview -- --host 127.0.0.1
```

### 8. Accéder à l'application

| Interface | URL |
|---|---|
| Application React | http://127.0.0.1:4173 |
| API Gateway | http://localhost:8080 |
| Eureka Dashboard | http://localhost:8761 |
| Axon Dashboard | http://localhost:8024 |
| Config Server | http://localhost:8888 |

Les journaux techniques sont disponibles dans `target/services`.

Les projections H2 et les jetons Axon sont conservés dans le dossier local `data`.

---

## Tests et validation

### Tests d'intégration automatisés

Depuis la racine du projet :

```powershell
python scripts/test-integration.py
```

Le script crée des données de démonstration et vérifie les API REST à travers la passerelle ainsi que les serveurs MCP.

> Utiliser uniquement une base locale contenant des données fictives.

### Scénarios de validation

| Test | Résultat attendu |
|---|---|
| Création d'un bénéficiaire valide | HTTP 201 |
| Création avec RIB invalide | HTTP 400 |
| Modification d'un bénéficiaire | HTTP 204 |
| Suppression d'un bénéficiaire | HTTP 204 |
| Consultation après suppression | HTTP 404 |
| Virement de 100 DH | HTTP 400 |
| Virement vers un bénéficiaire inconnu | HTTP 400 |
| Création d'un virement valide | PENDING |
| Exécution avec solde suffisant | EXECUTED |
| Exécution avec solde insuffisant | REJECTED |
| Annulation d'un virement | CANCELED |
| Modification d'un statut final | HTTP 409 |
| Découverte des outils MCP | Outils disponibles |
| Consultation des projections par MCP | Données métier retournées |

### Bilan de l'exécution

| Composant | Résultat rapporté |
|---|---|
| Compilation Maven | 6 modules compilés |
| Compilation React | Réussie |
| Tests d'intégration | 25 contrôles réussis après relance |
| Eureka | 5 services enregistrés |
| Axon Server | UP |
| Event Store | 21 événements au moment de la capture |
| Serveurs MCP | Tests directs réussis |
| Chatbot OpenAI | Réponses obtenues lors des tests manuels |

---

## Structure du projet

```text
massane-fatimazahra-examen-sd-enset/
│
├── api-gateway/
├── beneficiary-service/
├── transfer-service/
├── chat-bot-service/
├── discovery-service/
├── config-service/
├── config-repo/
│
├── frontend/
│   ├── src/
│   └── package.json
│
├── scripts/
│   ├── start-local.ps1
│   └── test-integration.py
│
├── documentation/
│   ├── architecture.svg
│   └── classes.svg
│
├── captures/
│   ├── Axon.jpeg
│   ├── Event store search.png
│   ├── Interface APP.png
│   ├── Site eureka.png
│   ├── api-virement-execute.png
│   ├── axon-server.png
│   ├── benficaire.png
│   ├── chatbot-mcp-beneficiaire.png
│   ├── chatbot-mcp-introuvable.png
│   ├── chatbot-mcp-virement.png
│   ├── chatbot-openai-reponse.png
│   ├── chatbot-uuid-invalide.png
│   ├── eureka-services-complets.png
│   ├── eureka-services.png
│   ├── frontend-assistant.png
│   ├── frontend-beneficiaires.png
│   ├── frontend-virements.png
│   ├── mcp-consultation.png
│   ├── mcp-projections.png
│   └── test_Assistance.png
│
├── pom.xml
├── README.md
└── Rapport_MASSANE_Fatima-Zahra.pdf
```

---

## Rapport d'examen

Le rapport détaillé présente les sept questions traitées dans le cadre de l'examen :

1. Initialisation et organisation du projet.
2. Conception et architecture.
3. Microservice de gestion des bénéficiaires.
4. Microservice de gestion des virements.
5. Chatbot intelligent avec OpenAI et MCP.
6. Infrastructure distribuée.
7. Application frontend React.

Il contient également les diagrammes, les extraits de code, les captures des tests, les résultats obtenus et les difficultés rencontrées.

<div align="center">

[![Rapport PDF](https://img.shields.io/badge/Télécharger_le_rapport-PDF-red?style=for-the-badge&logo=adobeacrobatreader)](Rapport_MASSANE_Fatima-Zahra.pdf)

</div>

---

## Limites et perspectives

Cette application constitue une preuve de concept académique et non un système bancaire destiné à la production.

### Limites actuelles

- Validation simulée du RIB.
- Solde bancaire simulé.
- Vérification du solde lors de l'exécution du virement.
- Persistance locale des projections.
- Dépendance à la disponibilité de l'API OpenAI pour le chatbot.

### Perspectives d'amélioration

- Authentification et autorisation avec Spring Security et Keycloak.
- Sécurisation des communications entre les microservices.
- Migration des projections vers PostgreSQL.
- Conteneurisation complète avec Docker Compose.
- Automatisation CI/CD avec GitHub Actions.
- Supervision avec Prometheus et Grafana.
- Traçabilité détaillée des appels d'outils MCP.

---

## Auteur

**MASSANE Fatima-Zahra**

Étudiante en Master 2 Systèmes Distribués et Intelligence Artificielle  
ENSET Mohammedia — Université Hassan II de Casablanca

[![GitHub](https://img.shields.io/badge/GitHub-fatimazahramassane-181717?logo=github)](https://github.com/fatimazahramassane)

### Encadrement pédagogique

**Pr. Mohamed YOUSSFI**

Examen de Systèmes Distribués Agentiques  
Année universitaire 2026–2027

---

<div align="center">

**Projet académique — Master SDIA — ENSET Mohammedia**

Développé avec Java, Spring Cloud, Axon, React et Spring AI.

</div>
