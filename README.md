# Projet JEE — Architectures Microservices Agentiques (YOUSSFI)

EBank MS : Eureka, Config, Gateway, Customer, Ebank, **Crédit**, **Analytics**, Spring AI/MCP bot, Angular (Client/Conseiller), Kafka, Keycloak.

## Architecture

```
Angular (Client | Conseiller) ──► API Gateway ◄── Keycloak
                                      │
              ┌───────────┬───────────┼───────────┐
         Customer     Ebank       Crédit      Analytics
                          │           │            ▲
                          ▼           └────────────┘
                        Kafka ──► Kafka Streams ───┘
Telegram ──► Bot API ──► Chatbot IA ──► MCP ──► Crédit / Analytics / Gateway
```

## Services

| Service | Port | Rôle |
|---------|------|------|
| config-service | 8888 | Config native (classpath) |
| discovery-service | 8761 | Eureka |
| customer-service | 8056 | Clients + MCP |
| ebank-service | 8057 | Comptes + Feign + CB + MCP (+ Kafka producer optionnel) |
| credit-service | 8059 | Crédits (BD H2) + MCP → Analytics |
| analytics-service | 8060 | Dashboard + Kafka consumer/streams + MCP |
| gateway-service | 9999 | Gateway dynamique + CORS (+ JWT Keycloak profil `secured`) |
| ebank-bot | 8058 | Spring AI + MCP (+ Discord/Telegram) |
| angular-front | 4200 | Comptes, Crédits, Analytics, Assistant IA |
| Keycloak | 8080 | Realm `ebank` (CLIENT / CONSEILLER) |
| Kafka | 9092 | Topic `bank-account-events` |

## Démarrage rapide (sans Kafka / Keycloak)

```powershell
cd suite_projet_ebank

.\mvnw.cmd -pl discovery-service spring-boot:run
.\mvnw.cmd -pl customer-service spring-boot:run
.\mvnw.cmd -pl ebank-service spring-boot:run
.\mvnw.cmd -pl credit-service spring-boot:run
.\mvnw.cmd -pl analytics-service spring-boot:run
.\mvnw.cmd -pl gateway-service spring-boot:run
# optionnel : .\mvnw.cmd -pl ebank-bot spring-boot:run
# optionnel : .\mvnw.cmd -pl config-service spring-boot:run

cd angular-front
npm install
npm start
```

Sous Linux / macOS, remplacer `.\mvnw.cmd` par `./mvnw`. Chaque service se lance dans son propre terminal.

Angular : http://localhost:4200 — bascule **Client / Conseiller** dans la barre de navigation.

## Kafka + Keycloak (suite architecture)

```powershell
docker compose up -d
```

Puis relancer ebank + analytics avec le profil `kafka` :

```powershell
.\mvnw.cmd -pl ebank-service spring-boot:run -Dspring-boot.run.profiles=kafka
.\mvnw.cmd -pl analytics-service spring-boot:run -Dspring-boot.run.profiles=kafka
```

Gateway sécurisé (JWT Keycloak) :

```powershell
.\mvnw.cmd -pl gateway-service spring-boot:run -Dspring-boot.run.profiles=secured
```

Front avec connexion Keycloak (au lieu de `npm start`) :

```powershell
cd angular-front
npm run start:secured
```

Le front et la gateway doivent être dans le même mode : `npm start` avec la gateway
normale (démo, rôle choisi dans la barre de navigation), `npm run start:secured` avec
le profil `secured`.

Règles appliquées en mode sécurisé :

- **CLIENT** : consulte ses propres comptes et crédits, et demande un crédit pour lui-même ;
- **CONSEILLER** : tout, dont approuver / rejeter un crédit, Analytics et l'assistant IA ;
- outils MCP et consoles H2 : inaccessibles via la gateway.

Chaque CLIENT est relié à un client EBank par l'attribut `customerId` de son compte
Keycloak, modifiable uniquement par un administrateur. Pour un nouvel utilisateur,
renseignez-le dans la console, sinon la gateway refuse ses demandes. La gateway le
transmet aux services dans l'en-tête `X-Customer-Id`.

> **Limite actuelle** : les services ne vérifient pas eux-mêmes le jeton. Seule la
> gateway (9999) doit être accessible aux utilisateurs, pas les ports 8056 à 8060.

Keycloak n'importe le realm que s'il n'existe pas encore. Après une mise à jour de
`docker/keycloak/ebank-realm.json`, recréez le conteneur (les utilisateurs ajoutés à la
main sont perdus) :

```powershell
docker compose up -d --force-recreate keycloak
```

Comptes Keycloak (realm `ebank`) :

| User | Password | Rôles |
|------|----------|--------|
| client1 | client | CLIENT (client n° 1) |
| client2 | client | CLIENT (client n° 2) |
| conseiller1 | conseiller | CONSEILLER, CLIENT |
| admin (console) | admin | — |

Console Keycloak : http://localhost:8080

## Tests automatisés

```bash
./mvnw test
cd angular-front && npm test -- --watch=false
```

## Tests utiles

- Eureka : http://localhost:8761
- Clients : http://localhost:9999/customer-service/customers
- Comptes : http://localhost:9999/ebank-service/accounts
- Crédits : http://localhost:9999/credit-service/credits
- Analytics : http://localhost:9999/analytics-service/api/analytics/dashboard
- Chat bot : http://localhost:9999/ebank-bot/chat?query=liste%20des%20credits
- Config : http://localhost:8888/credit-service/default

Clé OpenAI (bot) : `ebank-bot/src/main/resources/application-local.properties` (gitignoré).

## Activité Pratique N°1 — bank-account-service

Port **8081** : REST, Data REST, Swagger, GraphQL (voir historique README / module).

```powershell
.\mvnw.cmd -pl bank-account-service spring-boot:run
```
