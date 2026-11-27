# FutaieConnect

Application de bureau Java Swing développée dans le cadre du BTS SIO. Elle permet
de gérer les étudiants, les classes, les chambres, les locations et les comptes.
C’est un projet pédagogique, pas une application destinée à héberger des dossiers
étudiants réels.

## Installer et lancer

Prérequis : JDK 17 ou plus récent, Maven et une instance MariaDB locale.

1. Créez une base vide avec l’encodage `utf8mb4`, puis importez
   `database/schema.sql` dans cette base. Le script crée les tables, les rôles,
   leurs autorisations, les régimes et l’année scolaire courante, mais aucun compte.
   Par exemple, dans le client MariaDB : `USE futaieconnect;` puis
   `SOURCE database/schema.sql` depuis la racine du projet.
2. Créez un compte MariaDB dédié, limité à cette base, avec les droits
   `SELECT`, `INSERT`, `UPDATE` et `DELETE`. N’utilisez pas le compte root
   pour lancer l’application.
3. Définissez `FUTAIE_DB` (par exemple `//127.0.0.1:3306/futaieconnect`),
   `FUTAIE_USER` et `FUTAIE_PASSWORD` dans votre terminal. Ne les publiez pas.
4. Dans un terminal interactif, créez le premier compte applicatif avec
   `mvn compile exec:java "-Dexec.args=--creer-admin"`. Choisissez vos identifiants ;
   le mot de passe n’est pas affiché.
5. Lancez la fenêtre Swing avec `mvn compile exec:java`. Connectez-vous avec
   le compte applicatif de l’étape précédente, pas avec le compte MariaDB.

Sur la base vierge, les onglets ne contiennent ni étudiants ni chambres. Pour
explorer les inscriptions et les locations, renseignez d’abord les classes,
les étages et les chambres dans MariaDB ; le schéma indique leurs relations.
N’utilisez pas de données personnelles réelles pour un essai.

`V_*` regroupe les vues Swing, `C_FutaieConnect` coordonne les actions
et les droits, `M_*` contient les modèles et `Db_mariadb` gère l’accès JDBC.

## English — setup

FutaieConnect is a Java Swing desktop application for managing students, classes,
rooms, bookings and user accounts. Intended for practice with fictional data.

1. Install JDK 17+, Maven and MariaDB. Import `database/schema.sql` into
   a new UTF-8 (`utf8mb4`) database.
2. Set `FUTAIE_DB` (e.g. `//127.0.0.1:3306/futaieconnect`), `FUTAIE_USER`
   and `FUTAIE_PASSWORD`. Use a dedicated database user with CRUD permissions
   on that database only.
3. Run `mvn compile exec:java "-Dexec.args=--creer-admin"` in an interactive
   terminal to choose the first administrator’s credentials.
4. Run `mvn compile exec:java` and sign in with the application account.
