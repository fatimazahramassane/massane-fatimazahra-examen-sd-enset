# Gestion des bénéficiaires et des virements

Projet de Systèmes Distribués Agentiques · MASSANE Fatima-Zahra · Master SDIA, ENSET Mohammedia · Pr Mohamed YOUSSFI · 2026–2027.

## Démarrage local sous Windows

Depuis la racine, avec Maven sous Java 17, Node.js 24 et Docker Engine en cours d’exécution.

```powershell
mvn package
npm --prefix frontend ci
npm --prefix frontend run build
.\scripts\start-local.ps1
npm --prefix frontend run preview -- --host 127.0.0.1
```

Ouvrir http://127.0.0.1:4173. Après le démarrage, laisser Eureka terminer le premier cycle de découverte. Les journaux techniques figurent dans `target/services`. Les projections et les jetons Axon sont conservés dans les fichiers H2 du dossier local `data`.

Le lanceur démarre le chatbot si `OPENAI_API_KEY` est disponible dans son processus. `OPENAI_CHAT_MODEL` permet de choisir un modèle compatible avec la clé. Le modèle par défaut est `gpt-4.1-mini`. Les outils MCP fonctionnent indépendamment du chatbot.

## Services

| Service | Port | Rôle |
| --- | ---: | --- |
| `api-gateway` | 8080 | Passerelle réactive et routes `/api` via Eureka |
| `beneficiary-service` | 8081 | CRUD CQRS, projection H2, MCP |
| `transfer-service` | 8082 | Virements CQRS, projection H2, MCP |
| `chat-bot-service` | 8085 | Spring AI, OpenAI et client MCP |
| `discovery-service` | 8761 | Serveur Eureka |
| `config-service` | 8888 | Dépôt local `config-repo` |
| Axon Server | 8024 / 8124 | Administration HTTP et journal d’événements gRPC |

Les services de démonstration sont liés à l’interface locale. Utiliser des données fictives. Un ordre de virement est créé avec le statut `PENDING`. Il peut être exécuté, rejeté ou annulé. Le solde simulé est de 10 000 DH et une exécution au-delà de ce solde aboutit à `REJECTED`. L’interface attend la mise à jour de la projection après une commande.

## Vérification

```powershell
python scripts/test-integration.py
```

Le script crée des enregistrements de démonstration et vérifie les API via Gateway ainsi que les deux serveurs MCP directement. Employer uniquement une base locale de démonstration.

- [Architecture globale](documentation/architecture.svg)
- [Diagramme de classes](documentation/classes.svg)
- [Rapport PDF](Rapport_MASSANE_Fatima-Zahra.pdf)
