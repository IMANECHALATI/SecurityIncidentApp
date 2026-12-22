# SecurityIncidentApp

Application web de signalement d'incidents de sécurité (Sujet 27 — Projet Java avancé).
Elle enregistre les tentatives de connexion, détecte les comportements suspects
(par exemple 5 échecs en 10 minutes depuis la même IP) et crée des tickets d'incident.

## Équipe

| Membre  | Module |
| ------- | ------ |
| Imane   | Logs et détection |
| Youssef | Authentification, utilisateurs et tableau de bord |
| Hiba    | Gestion des incidents |

## Fonctionnalités

| Page | Adresse | Rôle |
| ---- | ------- | ---- |
| Tableau de bord : indicateurs et graphiques | `/dashboard` | tous |
| Incidents : recherche, filtres, création, modification, statut | `/incidents` | tous (suppression : ADMIN) |
| Logs de connexion, avec filtres | `/logs` | tous |
| Règles de détection | `/rules` | ADMIN |
| Comptes utilisateurs | `/users` | ADMIN |

## Technologies

Java 17 · Jakarta EE 10 (Servlets, JSP, JSTL) · JPA / Hibernate 6 · MySQL 8 · Maven · Apache Tomcat 10.1 · Chart.js 4

## Organisation du code

Une requête passe par `filter` (connexion et rôle), puis `controller` (servlets), `service` (règles de gestion),
`dao` (accès à la base avec JPA) et `model` (entités). Les pages JSP sont dans `src/main/webapp/views`.

## Prérequis

- JDK 17 ou plus
- Maven 3.8 ou plus
- MySQL 8.0.16 ou plus
- Apache Tomcat 10.1
- Une connexion Internet pour les graphiques (Chart.js est chargé depuis un CDN)

## Installation

1. Créer la base : exécuter `database/securityapp.sql` dans MySQL Workbench, ou dans une invite de commandes (cmd) :
   `mysql -u root -p --default-character-set=utf8mb4 < database/securityapp.sql`.
   Attention : ce script efface la base `securityapp` si elle existe déjà.
2. Mettre l'utilisateur et le mot de passe MySQL dans `src/main/resources/META-INF/persistence.xml`.
   Ne pas envoyer ce mot de passe sur GitHub.
3. Construire : `mvn clean package`

## Lancement

Copier `target/SecurityIncidentApp.war` dans le dossier `webapps` de Tomcat, démarrer Tomcat,
puis ouvrir http://localhost:8080/SecurityIncidentApp

## Comptes de test

| Identifiant | Mot de passe | Rôle |
| ----------- | ------------ | ---- |
| admin       | Admin@123    | ADMIN |
| analyste1   | Analyste@123 | ANALYSTE |
| analyste2   | Analyste@123 | ANALYSTE |

## Scénario de démonstration

1. Sur la page de connexion, saisir 5 fois un mauvais mot de passe pour `admin`.
2. Se connecter avec `admin` : le tableau de bord compte un incident de plus.
3. Ouvrir **Logs** : les 5 échecs sont enregistrés avec l'adresse IP.
4. Ouvrir **Incidents** : un incident « Force brute » de gravité ELEVEE est ouvert.
   Un 6e échec ne crée pas de doublon.
5. Affecter l'incident à un analyste (il passe EN_COURS), puis le passer à RESOLU.
6. Revenir au tableau de bord : les chiffres et les graphiques sont à jour.
