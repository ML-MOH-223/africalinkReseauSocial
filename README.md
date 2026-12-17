# AfricaLink-Social

Réseau social africain développé en **Jakarta EE 10** (Servlets, JSP, JSTL), **Hibernate 6**, **HikariCP**, **MySQL / MariaDB**, **BCrypt** et **Maven** (Java 17), déployable sur **Apache Tomcat 10.1**.

## Fonctionnalités
- **Page de destination & À propos** (`/accueil`, `/a-propos`) avec animations et design responsive.
- **Authentification sécurisée** (`/register`, `/login`, `/logout`) : hachage BCrypt, session HTTP, filtre `AuthFilter` sur les pages privées.
- **Fil d'actualité** (`/fil`) : publications (CRUD complet), pièces jointes (images, vidéos, documents), sélecteur d'emojis, réactions, commentaires, signalements et suggestions d'abonnements.
- **Profil social** (`/profil`) : changement de photo de profil, édition des informations, compteurs et onglets (*Publications*, *Groupes*, *Événements*).
- **Groupes** (`/groupes`) & **Événements** (`/evenements`) : création, filtrage et inscriptions persistés en base. Les groupes privés sont masqués aux non-membres et toute demande d'adhésion directe est refusée côté serveur.

## À développer
- **Invitation aux groupes privés** : le flux d'invitation / d'acceptation de nouveaux membres dans un groupe privé reste à développer (les membres actuels restent conservés et les non-membres ne peuvent pas rejoindre un groupe privé directement).

## Configuration locale
1. Importez le schéma [src/main/resources/africalink.sql](src/main/resources/africalink.sql) dans MySQL / MariaDB (`africalink`).
2. Copiez `src/main/resources/db.properties.example` vers `src/main/resources/db.properties` et renseignez votre mot de passe local (`db.properties` est ignoré par Git).
3. Compilez le projet :
   ```bash
   mvn clean package
   ```
4. Déployez `target/africalink-social.war` dans le dossier `webapps/` de **Tomcat 10.1**.
