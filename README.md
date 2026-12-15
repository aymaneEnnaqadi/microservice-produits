# Microservice de produits · Product service

[Français](#français) · [English](#english)

[config-server-repo](https://github.com/aymaneEnnaqadi/config-server-repo) → [config-server](https://github.com/aymaneEnnaqadi/config-server) → [microservice-produits](https://github.com/aymaneEnnaqadi/microservice-produits)

## Français

[Six produits en base, trois dans la réponse HTTP · Architecture et choix techniques](ARCHITECTURE.md#français)

Cette API REST utilise Spring Boot, Spring Data JPA et H2. Au démarrage, elle récupère sa configuration auprès de Spring Cloud Config et ajoute six produits dans une base en mémoire.

### TP 2.2 · Actualisation à chaud

Avec les deux services en marche, modifiez la limite dans le dépôt de configuration et vérifiez sa nouvelle valeur sur le serveur. Sans redémarrer le client, exécutez les commandes ci-dessous. Comparez le nombre de produits avant et après le POST. Une réponse `[]` indique que la requête ne signale aucune clé modifiée.

```sh
curl -sS http://localhost:9001/Produits
curl -i -X POST http://localhost:9001/actuator/refresh
curl -sS http://localhost:9001/Produits
```

### Lancer le projet

1. Utilisez Java 17 et démarrez le [serveur de configuration](https://github.com/aymaneEnnaqadi/config-server).
2. Vérifiez que [le profil par défaut](http://localhost:9101/microservice-produits/default) contient les paramètres du service.
3. Depuis la racine de ce projet, lancez les tests puis l’application.

```sh
./mvnw test
./mvnw spring-boot:run
```

### Tester l’API

Dans un second terminal, essayez ces trois requêtes.

```sh
curl -i http://localhost:9001/Produits
curl -i http://localhost:9001/Produits/1
curl -i http://localhost:9001/Produits/2000
```

La première renvoie la liste limitée par `mes-configs.limitDeProduits`. La deuxième renvoie le produit 1. La troisième renvoie HTTP 404 car le produit 2000 est absent.

Le tag [local-config](https://github.com/aymaneEnnaqadi/microservice-produits/tree/local-config) conserve les paramètres locaux avant la migration. Pour exécuter cette version sans serveur, ajoutez `--spring.cloud.config.enabled=false` aux arguments de l’application.

## English

[Six products in the database, three in the HTTP response · Architecture and design decisions](ARCHITECTURE.md#english)

This REST API uses Spring Boot, Spring Data JPA and H2. At startup, it loads its settings from Spring Cloud Config and inserts six products into an in-memory database.

### Lab 2.2 · Runtime configuration refresh

With both services running, change the limit in the configuration repository and verify the new value on Config Server. Run these commands without restarting the client. Compare the product counts before and after the POST. An empty response array `[]` means the request reported no changed keys.

```sh
curl -sS http://localhost:9001/Produits
curl -i -X POST http://localhost:9001/actuator/refresh
curl -sS http://localhost:9001/Produits
```

### Run the project

1. Use Java 17 and start [Config Server](https://github.com/aymaneEnnaqadi/config-server).
2. Check that the [default profile](http://localhost:9101/microservice-produits/default) contains the service settings.
3. From this project's root, run the tests and start the application.

```sh
./mvnw test
./mvnw spring-boot:run
```

### Test the API

In a second terminal, try these three requests.

```sh
curl -i http://localhost:9001/Produits
curl -i http://localhost:9001/Produits/1
curl -i http://localhost:9001/Produits/2000
```

The first returns a list capped by `mes-configs.limitDeProduits`. The second returns product 1. The third returns HTTP 404 because product 2000 is missing.

The [local-config](https://github.com/aymaneEnnaqadi/microservice-produits/tree/local-config) tag preserves the local settings before migration. To run that version without Config Server, add `--spring.cloud.config.enabled=false` to the application arguments.
