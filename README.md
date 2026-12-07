# Gestion des clients, produits et commandes

Application REST construite avec Java 21, Spring Boot, Spring Data JPA et MySQL. Elle propose un CRUD pour quatre tables relationnelles : `clients`, `products`, `orders` et `order_details`. Les tests utilisent une base H2 temporaire et ne nécessitent pas de serveur MySQL.

## Prérequis

- JDK 21
- MySQL 8 ou compatible
- Maven Wrapper fourni (`mvnw.cmd` sous Windows)

Hibernate 7 requiert MySQL 8 ou une version de MariaDB prise en charge. Le serveur local vérifié pendant le développement annonce MariaDB 10.4.32 et déclenche un avertissement de compatibilité; mettez-le à niveau avant d'utiliser cette version comme base de production.

## Installation et démarrage

1. Créez la base de données dans MySQL sans supprimer une base existante :

   ```sql
   CREATE DATABASE IF NOT EXISTS po
       CHARACTER SET utf8mb4
       COLLATE utf8mb4_unicode_ci;
   ```

2. Configurez la connexion. Par défaut, l’application utilise `localhost:3306`, la base `po`, l’utilisateur `root` et un mot de passe vide. Adaptez les variables d’environnement à votre installation. Dans PowerShell :

   ```powershell
   $env:DB_URL = "jdbc:mysql://localhost:3306/po?useSSL=false&serverTimezone=UTC"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "votre_mot_de_passe"
   ```

3. Depuis la racine du projet, démarrez l’application :

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

Hibernate crée ou met à jour les tables avec `ddl-auto=update`; cette option ne demande pas la suppression préalable des données. La base `po` doit toutefois exister avant le démarrage. Ne mettez pas de mot de passe réel dans les fichiers suivis par Git.

## API REST

Les routes versionnées `/api/v1` suivent l’organisation montrée en cours; les routes `/api` restent disponibles pour compatibilité.

| Méthode | Route | Description |
|---|---|---|
| POST | `/api/v1/clients` | Créer un client |
| GET | `/api/v1/clients` | Lister les clients |
| GET | `/api/v1/clients/{id}` | Lire un client |
| PUT | `/api/v1/clients/{id}` | Modifier un client |
| DELETE | `/api/v1/clients/{id}` | Supprimer un client sans commande |
| POST | `/api/v1/products` | Créer un produit |
| GET | `/api/v1/products` | Lister les produits |
| GET | `/api/v1/products/{id}` | Lire un produit |
| PUT | `/api/v1/products/{id}` | Modifier un produit |
| DELETE | `/api/v1/products/{id}` | Supprimer un produit non utilisé |
| POST | `/api/v1/orders?clientId={id}` | Créer une commande pour un client |
| GET | `/api/v1/orders` | Lister les commandes |
| GET | `/api/v1/orders/{id}` | Lire une commande et ses détails |
| PUT | `/api/v1/orders/{id}` | Modifier une commande |
| DELETE | `/api/v1/orders/{id}` | Supprimer une commande sans détails |
| POST | `/api/v1/order-details` | Ajouter un produit à une commande |
| GET | `/api/v1/order-details` | Lister les détails de commande |
| GET | `/api/v1/order-details/{id}` | Lire un détail |
| PUT | `/api/v1/order-details/{id}` | Modifier un détail |
| DELETE | `/api/v1/order-details/{id}` | Supprimer un détail |

Les mêmes opérations clients, produits et commandes sont aussi accessibles sans version sous `/api`. L’ancienne route `/api/v1/commandes` reste un alias de `/api/v1/orders`.

Exemple de création d’un client :

```json
{
  "nom": "Diawara",
  "prenom": "Libasse",
  "email": "libasse@example.com"
}
```

Exemple de création d’un produit :

```http
POST /api/v1/products
Content-Type: application/json
```

```json
{
  "name": "Clavier",
  "price": 49.90
}
```

Exemple de création d’une commande (date au format `AAAA-MM-JJ`) :

```http
POST /api/v1/orders?clientId=1
Content-Type: application/json
```

```json
{
  "dateCommande": "2026-12-07",
  "statut": "EN_COURS"
}
```

Ajoutez ensuite le produit à la commande. Le prix courant du produit est copié dans le détail afin de conserver le prix appliqué à la commande :

```http
POST /api/v1/order-details
Content-Type: application/json
```

```json
{
  "orderId": 1,
  "productId": 1,
  "quantity": 2
}
```

Le total d’une ligne est calculé avec `quantity × unitPrice`. Modifier le prix du produit ne change donc pas les détails de commande déjà enregistrés. Pour modifier une commande, envoyez `dateCommande` et `statut`; le champ facultatif `clientId` permet de la rattacher à un autre client.

Les réponses de création utilisent le statut `201 Created`, les suppressions réussies `204 No Content`. Une ressource absente renvoie `404`; les données invalides renvoient `400`. Un client ayant des commandes ne peut pas être supprimé (`409`) : supprimez d’abord ses commandes.

Les champs requis des clients sont `nom`, `prenom` et un `email` valide. Les produits ont un `name` et un prix positif ou nul. Les commandes exigent une date, un statut et un client existant. Un détail exige une commande existante, un produit existant et une quantité supérieure à zéro. Les produits référencés ne peuvent pas être supprimés; les commandes doivent être vidées de leurs détails avant suppression.

## Organisation du code

```text
src/main/java/sn/unchk/po/
├── Controller/   # Endpoints REST et gestion des erreurs
├── DTO/          # Objets d’entrée validés et réponses API
├── Entity/       # Entités JPA Client, Product, Order et OrderDetails
├── Repository/   # Interfaces Spring Data JPA
└── Services/     # Logique métier et transactions
```

Un client possède plusieurs commandes. Une commande référence un client et possède plusieurs détails; chaque détail référence un produit. Les réponses API utilisent des DTO pour éviter la récursion JSON et les problèmes de chargement différé.

## Compilation et tests

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

Les tests d’intégration exercent les CRUD des quatre ressources, leurs relations et les règles de suppression sur H2 en mémoire. Ils ne modifient pas la base MySQL locale.

## Dépôt GitHub

Le dépôt distant est `https://github.com/libasse22/projet-op-rationnel`, branche `main`. Les fichiers IDE, résultats de compilation et exports locaux ne sont pas nécessaires pour exécuter le projet.
