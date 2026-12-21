# Order & Notification Asynchronous Messaging Service

Service de messagerie asynchrone basé sur **Spring Boot**, **Jakarta Messaging (JMS)** et **Apache ActiveMQ**, implémentant les architectures **Point-to-Point (Queue)** et **Publish/Subscribe (Topic)** avec sérialisation JSON et gestion de **Dead Letter Queue (DLQ)**.

## Observer la distribution

| Requête | Destination | Observation attendue |
| --- | --- | --- |
| `POST /api/commandes` | File `jms.command` | Une commande est prise en charge par un consommateur de la file. |
| `POST /api/notifications` | Sujet `notifications.topic` | Les deux abonnés actifs reçoivent chacun la notification. |

Démarrez le broker puis le service avant de publier. Utilisez les exemples PowerShell en fin de page et comparez les journaux de `CommandeConsumer`. Le port HTTP par défaut est 8081. Si le service Kafka utilise déjà ce port, définissez `SERVER_PORT=8082` et adaptez les requêtes.

## Architecture & Fonctionnalités

* **Point-to-Point (`Queue` — `jms.command`)** : traitement asynchrone des commandes par un consommateur unique, avec montée en charge horizontale et concurrence configurable (`spring.jms.listener.max-concurrency=5`).
* **Publish/Subscribe (`Topic` — `notifications.topic`)** : diffusion multi-abonnés (`abonneEmail`, `abonneSms`) via une `DefaultJmsListenerContainerFactory` dédiée (`pubSubDomain=true`).
* **Sérialisation JSON (`_type`)** : conversion automatique des objets métier (`Commande`) en `TextMessage` JSON via `JacksonJsonMessageConverter`.
* **Résilience & Dead Letter Queue (`ActiveMQ.DLQ`)** : gestion transactionnelle des listeners JMS ; toute exception de validation métier déclenche la politique de relivraison du broker (6 tentatives par défaut) avant le routage vers `ActiveMQ.DLQ`.
* **API REST** : endpoints d'ingestion asynchrone exposés sur le port `8081` (`HTTP 202 Accepted`).

## Stack Technique

* **Java 17**
* **Spring Boot 4.1.2** (`spring-boot-starter-activemq`, `spring-boot-starter-web`)
* **Jakarta JMS 3.1** & **Jackson**
* **Apache ActiveMQ Classic** (Docker)
* **Maven**

## Structure du projet

```text
src/main/java/com/messaging/orders/
├── OrderMessagingApplication.java     # Point d'entrée Spring Boot (@EnableJms)
├── config/
│   └── JmsConfig.java                 # Convertisseur JSON, JmsTemplates & Topic Factory
├── controller/
│   └── CommandeController.java        # Endpoints REST (/api/commandes, /api/notifications)
├── model/
│   └── Commande.java                  # DTO métier sérialisable (id, client, montant)
├── producer/
│   └── CommandeProducer.java          # Producteur Queue & Topic via JmsTemplate
└── consumer/
    └── CommandeConsumer.java          # Listeners asynchrones (@JmsListener)
```

## Démarrage rapide

### 1. Démarrer le broker Apache ActiveMQ (Docker)

```powershell
docker run -d --name activemq -p 61616:61616 -p 8161:8161 apache/activemq-classic:latest
```

* **Broker JMS (OpenWire)** : `tcp://localhost:61616`
* **Console d'administration** : `http://localhost:8161/admin` (identifiants par défaut : `admin` / `admin`)

### 2. Lancer le service

```powershell
mvn spring-boot:run
```

## Endpoints & Vérification (PowerShell)

### Soumission d'une commande valide (`Queue`)

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/commandes `
  -ContentType "application/json" `
  -Body '{"id":"CMD-001","client":"Alice","montant":99.90}'
```

### Validation métier et routage vers `ActiveMQ.DLQ` (`Queue`)

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/commandes `
  -ContentType "application/json" `
  -Body '{"id":"CMD-ERR","client":"Bob","montant":-5}'
```

### Diffusion d'une notification (`Topic`)

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/notifications?message=Maintenance%20planifiee"
```
