# Gestion des clients, produits et commandes

Application REST réalisée avec Java 21, Spring Boot, Spring Data JPA et MySQL.

## Fonctionnalités

L'application permet de gérer quatre tables relationnelles :

- **Client** : informations des clients.
- **Product** : catalogue des produits.
- **Order** : commandes associées à un client.
- **OrderDetails** : produits et quantités associés à une commande.

Les relations sont les suivantes :

- Un client peut avoir plusieurs commandes.
- Une commande appartient à un seul client.
- Une commande peut contenir plusieurs détails.
- Un détail de commande concerne un produit.
- Un produit peut apparaître dans plusieurs détails de commande.

## Prérequis

- JDK 21
- Maven (ou le Maven Wrapper fourni)
- MySQL

## Configuration de la base de données

Créer une base de données nommée `po` dans MySQL.

Par défaut, l'application utilise :

- URL : `jdbc:mysql://localhost:3306/po?useSSL=false&serverTimezone=UTC`
- Utilisateur : `root`
- Mot de passe : vide

Ces paramètres peuvent être remplacés avec les variables d'environnement :

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Hibernate met à jour le schéma au démarrage grâce à `spring.jpa.hibernate.ddl-auto=update`.

## Lancer le projet

Sous Windows :

```bash
mvnw.cmd spring-boot:run
```

Sous Linux ou macOS :

```bash
./mvnw spring-boot:run
```

L'API est ensuite disponible sur `http://localhost:8080`.

## Routes principales

Les routes principales utilisent le préfixe `/api/v1`.

| Ressource | Méthodes | Route |
|---|---|---|
| Clients | GET, POST | `/api/v1/clients` |
| Client par identifiant | GET, PUT, DELETE | `/api/v1/clients/{id}` |
| Produits | GET, POST | `/api/v1/products` |
| Produit par identifiant | GET, PUT, DELETE | `/api/v1/products/{id}` |
| Commandes | GET, POST | `/api/v1/orders` |
| Commande par identifiant | GET, PUT, DELETE | `/api/v1/orders/{id}` |
| Détails de commande | GET, POST | `/api/v1/order-details` |
| Détail par identifiant | GET, PUT, DELETE | `/api/v1/order-details/{id}` |

Pour créer une commande, fournir l'identifiant du client avec le paramètre `clientId` ou dans le corps JSON.

Les réponses de création utilisent le statut HTTP 201. Les suppressions réussies utilisent le statut HTTP 204. Les erreurs de validation renvoient le statut HTTP 400, les ressources inexistantes le statut HTTP 404 et les suppressions empêchées par une relation existante le statut HTTP 409.

## Exécuter les tests

Les tests utilisent une base H2 en mémoire et ne nécessitent pas de serveur MySQL :

```bash
mvnw.cmd test
```

Sous Linux ou macOS, remplacer `mvnw.cmd` par `./mvnw`.
