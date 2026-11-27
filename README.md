# FutaieConnect

Application de bureau **Java Swing / MariaDB** développée par Clément Musset dans le cadre du BTS SIO, option SLAM. Le projet couvre un cas de gestion scolaire : inscrire les étudiants dans des classes, suivre les effectifs et attribuer des chambres sans dépasser leur capacité.

[Installation](#installation) · [Architecture](#architecture) · [Base de données](#base-de-données) · [English](#english)

## Fonctionnalités

| Module | Fonctionnement |
| --- | --- |
| Étudiants | Consultation, recherche, création, modification et suppression des dossiers. Chaque étudiant est rattaché à une classe et à un régime. |
| Classes | Consultation des effectifs par année scolaire, modification du libellé et définition d’une capacité maximale facultative. |
| Chambres et locations | Consultation des places libres sur une période, création, modification et suppression des locations. La capacité et le tarif sont définis par la catégorie de chambre. |
| Comptes et accès | Connexion, édition du compte personnel et changement du mot de passe. Administration des comptes réservée au rôle habilité. |

Le rôle **Administrateur** a accès à tous les modules. Le **Gestionnaire** accède aux étudiants, aux classes, aux locations et à son compte, mais pas à l’administration des comptes ni aux catégories.

## Installation

### Prérequis

- JDK **17 ou plus récent**, Maven 3 et une instance MariaDB.
- Un environnement graphique pour exécuter l’interface Swing sur un poste de travail.

```sh
git clone https://github.com/clement-pix/futaieconnect.git
cd futaieconnect
```

### 1. Initialiser une base vide

Depuis la racine du projet, ouvrez le client MariaDB avec un compte d’installation habilité, puis exécutez :

```sql
CREATE DATABASE futaieconnect CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE futaieconnect;
SOURCE database/schema.sql
```

`SOURCE` est une commande du client MariaDB, pas une instruction SQL à envoyer par JDBC. Le script crée les tables et initialise les rôles, les autorisations, les régimes et l’année scolaire courante. Il ne crée aucun compte applicatif et ne contient ni étudiants ni chambres.

Créez ensuite un **compte MariaDB dédié**, limité à cette base, avec les droits `SELECT`, `INSERT`, `UPDATE` et `DELETE`. L’application n’a pas besoin du compte `root` ni de droits de création de tables.

### 2. Configurer la connexion

Définissez ces variables dans le terminal qui lancera l’application :

| Variable | Valeur attendue |
| --- | --- |
| `FUTAIE_DB` | Adresse de la base, par exemple `//127.0.0.1:3306/futaieconnect`. L’application ajoute le préfixe JDBC. |
| `FUTAIE_USER` | Nom du compte MariaDB dédié. |
| `FUTAIE_PASSWORD` | Mot de passe de ce compte MariaDB. Ne pas le versionner. |

Le compte MariaDB sert à établir la connexion technique. Il est distinct du compte applicatif saisi dans Swing.

### 3. Créer l’administrateur et démarrer Swing

Dans un terminal interactif :

```sh
mvn compile exec:java "-Dexec.args=--creer-admin"
mvn compile exec:java
```

La première commande demande un identifiant et un mot de passe sans afficher la saisie. Elle refuse l’initialisation si un compte existe déjà. La deuxième ouvre la fenêtre de connexion.

Pour un premier essai, connectez-vous et ouvrez les modules : les listes vides sont normales. Pour tester une inscription, insérez d’abord une classe rattachée à une année scolaire. Pour tester une location, renseignez un étage et une chambre reliée à une catégorie, puis créez l’étudiant à loger. Le [schéma SQL](database/schema.sql) précise les colonnes et clés à respecter. Utilisez des données fictives.

## Architecture

Le code suit une **séparation modèle–vue–contrôleur** dans le paquet `pj_futaieconnect`.

| Composant | Responsabilité |
| --- | --- |
| `V_*` | Fenêtres Swing, formulaires, tableaux et messages affichés à l’utilisateur. |
| `C_FutaieConnect` | Point d’entrée, coordination des actions et vérification des droits avant les opérations. |
| `M_*` | Modèles métier, requêtes JDBC et règles de gestion. |
| `Db_mariadb` | Connexion JDBC, préparation des requêtes et gestion des transactions. |
| `CreerAdministrateur` | Initialisation du premier compte depuis le terminal, sans identifiants par défaut. |

Maven cible Java 17 et déclare MariaDB Connector/J pour JDBC, BCrypt pour le hachage des mots de passe et JCalendar pour la saisie des dates dans Swing.

### Règles métier et intégrité

- **Inscription en classe** : le contrôle de capacité et l’écriture sont réalisés dans la même transaction. Lors d’une modification, l’étudiant concerné n’est pas compté deux fois.
- **Disponibilité d’une chambre** : les dates sont inclusives. Les places libres sont calculées à partir du pic d’occupation sur la période demandée, pas en additionnant toutes les locations qui la croisent. Lors d’un enregistrement, la chambre est verrouillée pendant le contrôle et l’écriture.
- **Autorisation** : le contrôleur relit en base l’état du compte et les droits de son rôle. Les mots de passe applicatifs sont stockés sous forme d’empreintes BCrypt.

## Base de données

Le [schéma MariaDB](database/schema.sql) est la référence. CP = clé primaire, CE = clé étrangère.

| Relation | Cardinalité et clé |
| --- | --- |
| Année scolaire → classe | **1:N**. `FU_CLASSE` a une CP composée `(codeClasse, codeAs)`. |
| Classe → étudiant | **1:N**. `FU_ETUDIANT` référence la classe par une CE composée `(codeClasse, codeAs)`. |
| Régime → étudiant | **1:N** via `codeRegime`. |
| Étage / catégorie → chambre | **1:N** pour chaque relation, via `idEtage` et `idCategorie`. |
| Chambre / étudiant / année → location | **1:N** pour chaque relation. Une location peut aussi référencer une prise réseau, via `idPrise` facultatif. |
| Étudiant ↔ période en entreprise | **N:N** via `FU_ETRE_PRESENT`, qui stocke l’indicateur de présence. |
| Rôle → compte et rôle ↔ autorisation | **1:N** via `idRole` pour les comptes ; **N:N** via `FU_AUTORISER` pour les droits. |

## Vérifications et limites

- Compilation vérifiée avec une cible Java 17 et import du schéma vérifié sur une base vierge.
- Création du premier administrateur, refus d’une seconde initialisation, authentification et refus d’un mauvais mot de passe vérifiés sur une base de test.
- Le dépôt ne fournit pas de suite de tests automatisés. Il s’agit d’un projet pédagogique, pas d’une application destinée aux dossiers d’étudiants réels.

Les versions d’origine de `Db_mariadb.java` et `M_Categorie.java` sont des exemples de cours écrits par Alice Clochard et adaptés pour ce projet. L’attribution figure dans les deux fichiers.

## English

FutaieConnect is a **Java Swing desktop application** built by Clément Musset as a BTS SIO coursework project. It manages students, classes, room bookings and user accounts. Administrators can manage accounts and room categories; managers can work with students, classes and bookings.

### Setup

1. Install **JDK 17+**, Maven 3 and MariaDB. Clone the repository and import [`database/schema.sql`](database/schema.sql) into a new `utf8mb4` database. The schema seeds roles, permissions, student regimes and the current academic year, but no accounts or student records.
2. Create a dedicated MariaDB account with `SELECT`, `INSERT`, `UPDATE` and `DELETE` on that database only. Set `FUTAIE_DB` (e.g. `//127.0.0.1:3306/futaieconnect`), `FUTAIE_USER` and `FUTAIE_PASSWORD` in your terminal.
3. In an interactive terminal, run `mvn compile exec:java "-Dexec.args=--creer-admin"` to choose the first application administrator’s credentials. Run `mvn compile exec:java` to open Swing, then sign in with that application account.
4. To try enrolment or booking, populate the prerequisite classes and room inventory in MariaDB using fictional data.

### Design

`V_*` classes implement the Swing views, `C_FutaieConnect` coordinates actions and permission checks, and `M_*` classes hold the domain and persistence logic. `Db_mariadb` handles JDBC and transactions. The database uses a composite class key (class code and academic year), foreign keys for bookings, and a join table for role permissions.

Enrolment capacity is checked in the same transaction as the write. Booking availability is based on peak occupancy across inclusive dates; the room is locked while a booking is checked and saved. Application passwords are hashed with BCrypt.

Java 17 compilation, clean schema import and first-admin authentication were checked. No automated test suite is included. The original versions of `Db_mariadb.java` and `M_Categorie.java` were classroom examples written by Alice Clochard and adapted for this project.
