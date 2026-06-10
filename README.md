# Spring Security & PostgreSQL - Guide de Démarrage

Ce projet est une démonstration complète d'authentification et de gestion d'utilisateurs (CRUD) dynamique basée sur **Spring Boot**, **Spring Security**, **Spring Data JPA**, **PostgreSQL** et **Thymeleaf**.

---

## 🛠️ Prérequis

Assurez-vous d'avoir installé les outils suivants sur votre machine :
* **Java 21** ou supérieur
* **Maven** (intégré via le wrapper `./mvnw` ou installé localement)
* **Docker** et **Docker Desktop** (avec Docker Compose)

---

## 🚀 Étape 1 : Lancement de la Base de Données (Docker Compose)

Le projet utilise un fichier `docker-compose.yml` situé à la racine pour lancer **PostgreSQL** et **pgAdmin 4** (interface graphique de gestion).

1. Ouvrez un terminal à la racine du projet.
2. Démarrez les conteneurs en mode détaché (arrière-plan) :
   ```bash
   docker compose up -d
   ```
3. Vérifiez que les deux conteneurs tournent correctement :
   ```bash
   docker compose ps
   ```

* **PostgreSQL** sera accessible en local sur le port `5432` (hôte) avec l'utilisateur `postgres` et le mot de passe `postgres`.
* **pgAdmin 4** sera accessible sur le port `5050` à l'adresse [http://localhost:5050](http://localhost:5050).

---

## ☕ Étape 2 : Démarrage de l'Application Spring Boot

Une fois la base de données prête, vous pouvez lancer l'application Java.

1. Compilez et démarrez le projet en ligne de commande :
   ```bash
   mvn spring-boot:run
   ```
2. Lors du premier démarrage, la base de données `security_demo` est automatiquement créée et un seeder de données (`DataInitializer`) remplit les tables avec trois comptes de test si elles sont vides.

---

## 🌐 Étape 3 : Accès à l'Application Web

Ouvrez votre navigateur et accédez à [http://localhost:8080](http://localhost:8080).

### Comptes de test pré-configurés :
| Rôle | Identifiant (Username) | Mot de passe | Privilèges |
| :--- | :--- | :--- | :--- |
| **Utilisateur standard** | `user` | `password` | Accès à l'Espace User (`/user/dashboard`) |
| **Administrateur** | `admin` | `admin123` | Accès aux Espaces User et Admin (`/admin/dashboard`) |
| **Super Admin** | `superadmin` | `super123` | Accès à tout, dont la Console de Gestion (`/superadmin/dashboard`) |

---

## 🔍 Étape 4 : Consulter les Données dans PostgreSQL via pgAdmin

Pour explorer visuellement les tables de données (`users` et `user_roles`) :

1. Ouvrez [http://localhost:5050](http://localhost:5050) dans votre navigateur.
2. Connectez-vous à pgAdmin 4 avec les identifiants configurés dans Docker compose :
   * **Email Address** : `admin@admin.com`
   * **Password** : `admin`
3. En arrivant sur l'interface, faites un clic droit sur **Servers** (dans l'arbre de gauche) $\rightarrow$ **Register** $\rightarrow$ **Server...** (ou cliquez sur *Add New Server* sur la page d'accueil).
4. Remplissez les champs dans les onglets :
   * **Onglet "General"** :
     * **Name** : `Local PostgreSQL` (ou le nom de votre choix)
   * **Onglet "Connection"** :
     * **Host name/address** : `postgres` *(Remarque : pgAdmin tournant dans un conteneur Docker, il utilise le nom du service Docker `postgres` pour communiquer avec la base de données, et non `localhost`)*.
     * **Port** : `5432`
     * **Maintenance database** : `security_demo`
     * **Username** : `postgres`
     * **Password** : `postgres`
     * Cochez la case **"Save password"** pour ne pas avoir à le retaper.
5. Cliquez sur **Save** en bas à droite.
6. Le serveur s'affiche maintenant à gauche. Déroulez l'arbre :
   * **Servers** $\rightarrow$ **Local PostgreSQL** $\rightarrow$ **Databases** $\rightarrow$ **security_demo** $\rightarrow$ **Schemas** $\rightarrow$ **public** $\rightarrow$ **Tables**.
7. Vous y trouverez deux tables : `users` et `user_roles`.
8. Faites un clic droit sur la table `users` $\rightarrow$ **View/Edit Data** $\rightarrow$ **All Rows** pour afficher la liste des utilisateurs enregistrés et leurs mots de passe cryptés.
