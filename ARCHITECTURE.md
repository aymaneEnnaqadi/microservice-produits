# Spring Cloud Config · API produits / Product API

[Français](#français) · [English](#english)

## Français

### Six produits en base, trois dans la réponse HTTP

Au démarrage, mon microservice enregistre six produits dans H2. Lors de mon premier test avec Spring Cloud Config, `GET /Produits` en a renvoyé trois. Cet écart rend visible l’effet d’un seul paramètre, `mes-configs.limitDeProduits`. En changeant sa valeur, je peux modifier la taille de la réponse sans reconstruire le JAR.

### Comment le service trouve sa configuration

J’ai commencé avec un [fichier de configuration local](https://github.com/aymaneEnnaqadi/microservice-produits/blob/local-config/src/main/resources/application.properties). J’ai ensuite déplacé le port HTTP, les paramètres H2 et la limite dans un [dépôt Git dédié](https://github.com/aymaneEnnaqadi/config-server-repo/blob/main/microservice-produits.properties). Le [fichier local actuel](src/main/resources/application.properties) conserve les deux informations nécessaires au démarrage.

```properties
spring.application.name=microservice-produits
spring.config.import=configserver:http://localhost:9101
```

```mermaid
sequenceDiagram
    participant P as microservice-produits
    participant C as Config Server (9101)
    participant G as GitHub
    P->>C: GET /microservice-produits/default
    C->>G: Lecture de la branche main
    G-->>C: microservice-produits.properties
    C-->>P: Valeurs et version Git
```

Le [serveur de configuration](https://github.com/aymaneEnnaqadi/config-server) utilise le nom de l’application et le profil `default` pour sélectionner les propriétés. Le client reçoit notamment le port `9001`. J’ai rendu cet import obligatoire pour détecter immédiatement une configuration inaccessible. Il faut donc démarrer le serveur avant le client.

Dans [ApplicationPropertiesConfiguration](src/main/java/com/mproduits/configurations/ApplicationPropertiesConfiguration.java), `@ConfigurationProperties(prefix = "mes-configs")` permet à Spring de convertir la valeur reçue en entier et de renseigner le champ `limitDeProduits`. Le contrôleur lit ensuite cette valeur en mémoire. Une requête de consultation ne sollicite ni GitHub ni le serveur de configuration.

### Ce qui se passe pendant une requête

[ServiceProduct](src/main/java/com/mproduits/service/ServiceProduct.java) implémente `CommandLineRunner` pour insérer les six produits de démonstration au démarrage. J’ai choisi H2 en mémoire pour pouvoir reproduire le même scénario à chaque lancement.

Quand le client appelle `GET /Produits`, Spring MVC exécute cette méthode du [contrôleur](src/main/java/com/mproduits/controller/ProductController.java).

```java
@GetMapping("/Produits")
public List<Product> listeDesProduits() {
    List<Product> products = serviceProduct.findAll();
    return products.stream()
            .limit(appProperties.getLimitDeProduits())
            .toList();
}
```

Spring injecte le service et la configuration via le constructeur généré par Lombok. Le service délègue la lecture à [ProductDao](src/main/java/com/mproduits/dao/ProductDao.java). Spring Data JPA fournit l’implémentation de `findAll()` et Hibernate transforme les lignes SQL en objets [Product](src/main/java/com/mproduits/model/Product.java).

**La limite intervient après la lecture des six lignes.** Elle ne restreint donc pas l’accès à un produit par son identifiant. Sur `GET /Produits/{id}`, le service renvoie un `Optional<Product>`. Si celui-ci est vide, le contrôleur lève [ProductNotFoundException](src/main/java/com/mproduits/exceptions/ProductNotFoundException.java), associée au statut HTTP 404.

### Vérification et limites

Après le [démarrage des services](README.md#français), j’ai comparé les résultats suivants avec la limite réglée à 3.

| Vérification | Résultat observé |
|---|---|
| [Configuration du client](http://localhost:9101/microservice-produits/default) | `mes-configs.limitDeProduits = 3` |
| [Liste des produits](http://localhost:9001/Produits) | HTTP 200, trois produits |
| [Produit 1](http://localhost:9001/Produits/1) | HTTP 200, Laptop |
| [Produit 2000](http://localhost:9001/Produits/2000) | HTTP 404 |
| [État du service](http://localhost:9001/actuator/health) | HTTP 200, UP |

Ces vérifications HTTP ont été effectuées séparément des tests automatisés. Les deux tests automatisés couvrent le chargement du contexte Spring et [la persistance d’un produit](src/test/java/com/mproduits/ProductPersistenceTests.java). Le second test vide le contexte de persistance avant la relecture pour vérifier les données enregistrées.

Pour un catalogue volumineux, je déplacerais la limite dans la requête avec une pagination triée par identifiant. La version actuelle charge toute la table et ne garantit aucun ordre. Elle expose deux routes de lecture. Les méthodes d’écriture restent dans la couche service.

Avec cette version, modifier Git change la configuration disponible sur le serveur. Le client conserve la valeur chargée au démarrage jusqu’à son redémarrage. Le TP 2.2 portera sur l’actualisation à chaud avec Actuator.

---

## English

### Six products in the database, three in the HTTP response

My service inserts six products into H2 at startup. When I first tested it with Spring Cloud Config, `GET /Produits` returned three. That difference shows the effect of one setting. Changing `mes-configs.limitDeProduits` lets me adjust the response size without rebuilding the JAR.

### How the service finds its settings

I started with a [local configuration file](https://github.com/aymaneEnnaqadi/microservice-produits/blob/local-config/src/main/resources/application.properties). I then moved the HTTP port, H2 settings and product limit to a [dedicated Git repository](https://github.com/aymaneEnnaqadi/config-server-repo/blob/main/microservice-produits.properties). The [current local file](src/main/resources/application.properties) keeps the two settings needed to start the client.

```properties
spring.application.name=microservice-produits
spring.config.import=configserver:http://localhost:9101
```

```mermaid
sequenceDiagram
    participant P as microservice-produits
    participant C as Config Server (9101)
    participant G as GitHub
    P->>C: GET /microservice-produits/default
    C->>G: Read main branch
    G-->>C: microservice-produits.properties
    C-->>P: Settings and Git revision
```

[Config Server](https://github.com/aymaneEnnaqadi/config-server) uses the application name and the `default` profile to select the settings. The client learns its HTTP port, `9001`, from the response. I made the import mandatory so an unavailable configuration fails visibly at startup. That decision means Config Server must start first.

In [ApplicationPropertiesConfiguration](src/main/java/com/mproduits/configurations/ApplicationPropertiesConfiguration.java), `@ConfigurationProperties(prefix = "mes-configs")` lets Spring convert the incoming value to an integer and populate the `limitDeProduits` field. The controller then reads that value from memory. A product request needs no network call to GitHub or Config Server.

### What happens during a request

[ServiceProduct](src/main/java/com/mproduits/service/ServiceProduct.java) implements `CommandLineRunner` to insert six sample products at startup. I chose an in-memory H2 database so each fresh run starts with the same example.

When a client calls `GET /Produits`, Spring MVC invokes this [controller](src/main/java/com/mproduits/controller/ProductController.java) method.

```java
@GetMapping("/Produits")
public List<Product> listeDesProduits() {
    List<Product> products = serviceProduct.findAll();
    return products.stream()
            .limit(appProperties.getLimitDeProduits())
            .toList();
}
```

Spring injects the service and configuration through a constructor generated by Lombok. The service delegates the query to [ProductDao](src/main/java/com/mproduits/dao/ProductDao.java). Spring Data JPA supplies the implementation of `findAll()`, and Hibernate maps SQL rows to [Product](src/main/java/com/mproduits/model/Product.java) objects.

**The limit applies after all six rows have been read.** It leaves individual product lookups unaffected. For `GET /Produits/{id}`, the service returns an `Optional<Product>`. If it is empty, the controller throws [ProductNotFoundException](src/main/java/com/mproduits/exceptions/ProductNotFoundException.java), which maps to HTTP 404.

### Verification and limitations

After [starting both services](README.md#english), I compared these results with the limit set to 3.

| Check | Observed result |
|---|---|
| [Client configuration](http://localhost:9101/microservice-produits/default) | `mes-configs.limitDeProduits = 3` |
| [Product list](http://localhost:9001/Produits) | HTTP 200, three products |
| [Product 1](http://localhost:9001/Produits/1) | HTTP 200, Laptop |
| [Product 2000](http://localhost:9001/Produits/2000) | HTTP 404 |
| [Service health](http://localhost:9001/actuator/health) | HTTP 200, UP |

These HTTP checks were run separately from the automated tests. The two automated tests cover Spring context startup and [product persistence](src/test/java/com/mproduits/ProductPersistenceTests.java). The persistence test clears the persistence context before reading the product back to verify the stored data.

For a large catalog, I would move the limit into the database query and page results in ID order. The current implementation loads the whole table and guarantees no ordering. The API exposes two read endpoints. Write operations remain in the service layer.

In this version, a Git change updates the configuration available from the server. The client keeps its startup value until restarted. Lab 2.2 will explore refreshing that value at runtime with Actuator.
