# E-Commerce CQRS

Système distribué de gestion de commandes basé sur une architecture micro-services et piloté par les événements.

Projet réalisé dans le cadre de l’**Examen Systèmes Distribués – ENSET**.

L’application permet de gérer des **clients, produits, catégories et commandes** en utilisant les patterns **CQRS** et **Event Sourcing** avec Axon Framework. Elle intègre également une analyse des commandes en temps réel avec **Kafka Streams**, les services techniques **Spring Cloud**, une authentification **Spring Security + JWT**, ainsi qu’un frontend **Angular**.

Le projet est entièrement déployable avec **Docker Compose**.

## Démarrage

Docker Desktop est nécessaire.

```bash
cp .env.example .env
docker compose up -d --build
```

Sous Windows :

```cmd
copy .env.example .env
docker compose up -d --build
```

Une fois les conteneurs démarrés :

| Service | URL |
|---|---|
| Application Angular | http://localhost:8080 |
| Gateway | http://localhost:9999 |
| Eureka | http://localhost:8761 |
| Config Service | http://localhost:8888/order-service/default |
| Axon Server | http://localhost:8024 |
| Swagger Customer | http://localhost:8081/swagger-ui.html |
| Swagger Inventory | http://localhost:8082/swagger-ui.html |
| Swagger Order | http://localhost:8083/swagger-ui.html |
| MySQL | localhost:3307 |

Les identifiants de démonstration sont :

```text
Administrateur : admin / admin123
Utilisateur     : user / 1234
```

## Architecture

```text
                         Angular + Nginx
                              :8080
                                │
                                ▼
                    Gateway Service :9999
                                │
              ┌─────────────────┼─────────────────┐
              │                 │                 │
         Eureka :8761     Config :8888       Auth :8084
              │                 │
              └─────────────────┼─────────────────┘
                                │
       ┌────────────────────────┼────────────────────────┐
       │                        │                        │
       ▼                        ▼                        ▼
Customer Service          Inventory Service         Order Service
     :8081                     :8082                    :8083
       │                        │                        │
       └───────────────┬────────┴───────────────┬──────┘
                       │                        │
                       ▼                        ▼
                  Axon Server                  Kafka
                     :8124                     :9092
                                                  │
                                                  ▼
                                        Analytics Service :8085
                                                  │
                                                  ▼
                                        Real-time Statistics
```

Les services métier sont organisés autour de deux parties :

- **Command** : traitement des commandes et gestion des agrégats avec Axon.
- **Query** : lecture des données à partir des projections.

Les deux parties sont découplées et communiquent à travers les événements.

## Services

### Customer Service

Gestion des clients :

- création et modification des clients ;
- consultation des clients ;
- gestion des événements avec Axon ;
- projection des données dans MySQL.

### Inventory Service

Gestion des produits et des catégories :

- création et modification des catégories ;
- gestion des produits ;
- gestion de l'état du produit ;
- projection des données dans MySQL.

Les états possibles sont :

```text
Disponible
Rupture
Production
Abandon
```

### Order Service

Gestion des commandes :

- création des commandes ;
- gestion des lignes de commande ;
- association avec un client ;
- communication avec Customer et Inventory via OpenFeign ;
- publication des commandes dans Kafka.

Les commandes suivent un cycle de vie défini par leur statut.

### Analytics Service

Analyse en temps réel des commandes avec **Kafka Streams**.

Les événements publiés dans le topic `orders` sont regroupés sur des fenêtres temporelles de **5 secondes** afin de calculer :

- le nombre de commandes ;
- le montant total des commandes.

Les résultats sont ensuite disponibles via le topic `orders-stats` et une API REST.

### Auth Service

Service d'authentification basé sur :

- Spring Security ;
- JWT ;
- rôles utilisateur ;
- validation du token par les services protégés.

## Services techniques

Le projet utilise plusieurs services Spring Cloud :

| Service | Rôle |
|---|---|
| Eureka | Service Discovery |
| Gateway | Point d'entrée de l'application |
| Config Server | Configuration centralisée |
| Axon Server | Gestion des événements et communication CQRS |
| Kafka | Communication événementielle et analytics |

## Technologies

- Java 21
- Spring Boot 3.5
- Spring Cloud 2025.0
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- Spring Cloud Config
- Spring Security
- JWT
- Axon Framework 4.13
- Axon Server 2025.2
- Apache Kafka 4.2
- Kafka Streams
- MySQL 8.4
- Angular 22
- Nginx
- Docker Compose

## Structure du projet

```text
distributed-systems-white-exam/
├── config-repo/          # Configuration centralisée
├── config-service/       # Spring Cloud Config Server
├── discovery-service/    # Eureka Server
├── gateway-service/      # Spring Cloud Gateway
├── auth-service/         # Authentification JWT
├── customer-service/     # Gestion des clients
├── inventory-service/    # Gestion des produits et catégories
├── order-service/        # Gestion des commandes
├── analytics-service/    # Kafka Streams
├── angular-front/        # Application Angular
├── docker/
│   └── mysql/             # Initialisation des bases MySQL
└── docker-compose.yml     # Déploiement de la stack
```

## Correspondance avec l'énoncé

Le projet couvre les différents points demandés dans l'énoncé :

| # | Travail demandé | Implémentation |
|---|---|---|
| 1 | Architecture technique | Architecture micro-services |
| 2 | Diagramme de classes global | Classes des différents services |
| 3 | Axon Server / Kafka | Axon Server + Kafka |
| 4 | Customer-Service | `customer-service/` |
| 5 | Inventory-Service | `inventory-service/` |
| 6 | Order-Service | `order-service/` |
| 7 | Gateway, Eureka, Config | `gateway-service/`, `discovery-service/`, `config-service/` |
| 8 | Real-time Analytics | `analytics-service/` avec Kafka Streams |
| 9 | Frontend | `angular-front/` |
| 10 | Authentification | `auth-service/` + Spring Security / JWT |
| 11 | Docker | `docker-compose.yml` |

## Configuration

Les variables d'environnement sont regroupées dans `.env.example`.

Créer le fichier `.env` avant de démarrer le projet :

```bash
cp .env.example .env
```

Le fichier `.env` contient notamment les paramètres liés aux bases MySQL, au JWT et aux ports utilisés par les différents services.

Les fichiers `.env` réels ne sont pas versionnés.

