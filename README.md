# AfricaLink-Social

Réseau social africain développé en **Jakarta EE 10** (Servlets, JSP, JSTL), **Hibernate 6**, **HikariCP**, **MySQL / MariaDB**, **BCrypt** et **Maven** (Java 17), déployable sur **Apache Tomcat 10.1**.

## Fonctionnalités
- **Page de destination & À propos** (`/accueil`, `/a-propos`) avec animations et design responsive.
- **Authentification sécurisée** (`/register`, `/login`, `/logout`) : hachage BCrypt strict, renouvellement de session à la connexion, filtre `AuthFilter` sur les pages privées et `/media/*`, protection CSRF globale (`CsrfFilter`).
- **Fil d'actualité** (`/fil`) : publications (CRUD complet), pièces jointes (images, vidéos, documents), sélecteur d'emojis, réactions, commentaires, signalements et suggestions d'abonnements.
- **Profil social** (`/profil`) : changement de photo de profil, édition des informations (unicité du pseudo), compteurs et onglets (*Publications*, *Groupes*, *Événements*).
- **Groupes** (`/groupes`) & **Événements** (`/evenements`) : création, filtrage et inscriptions persistés en base. Les groupes privés sont masqués aux non-membres et toute demande d'adhésion directe est refusée côté serveur.

## Architecture MVC et rôle des packages

```text
src/main/java/com/africalink/social/
├── servlet/    # Contrôleurs HTTP (AuthServlet, FeedServlet, ProfilServlet, GroupeServlet, EvenementServlet, AvatarServlet, MediaFileServlet)
├── filter/     # Filtres transversaux : AuthFilter (session + /media/*) et CsrfFilter (jeton CSRF par session)
├── listener/   # AppLifecycleListener (préchauffage/arrêt Hibernate, exposition de currentYear)
├── service/    # Logique métier, validations, politiques de visibilité (PublicationVisibilityPolicy), stockage médias, contrats *Repository (sans dépendance HttpServlet*/HttpSession)
├── dao/        # Accès MySQL via Hibernate 6 (implémentent les *Repository)
├── model/      # Entités JPA mappées sur les 17 tables existantes (hibernate.hbm2ddl.auto=validate)
├── dto/        # Objets de transfert destinés aux vues JSP (*View : PublicationView, CommentView, MediaView, GroupeView, EvenementView, SuggestionView)
└── util/       # Utilitaires techniques (HibernateUtil, DateFormatUtil)

src/main/webapp/
├── WEB-INF/views/   # Vues JSP (EL + JSTL uniquement, zéro scriptlet, inaccessibles directement sans contrôleur)
├── WEB-INF/web.xml  # Encodage UTF-8 et page d'erreur 403 dédiée (error-403.jsp)
└── assets/          # Ressources statiques (CSS, JS, images)
```

## Trajet d'une requête

1. **Filtres (`CsrfFilter` → `AuthFilter`)** :
   - Sur `GET`, `CsrfFilter` initialise le jeton CSRF de session (`csrfToken`). Sur `POST`, il valide le jeton (sinon `403` → `error-403.jsp`).
   - Sur les routes privées (`/fil`, `/profil`, `/groupes`, `/evenements`, `/media/*`), `AuthFilter` vérifie la session utilisateur (redirection `/login` pour HTML, `401` pour `/media/*`).
2. **Contrôleur (`servlet/`)** : extrait les paramètres HTTP et l'utilisateur connecté en session, puis délègue le traitement au **Service** correspondant (aucun appel direct aux DAO).
3. **Service (`service/`)** : applique les règles métier, les contrôles d'autorisation (`PublicationVisibilityPolicy`, rôles de groupe, unicité du pseudo, quotas de taille) et appelle les contrats `*Repository`.
4. **DAO (`dao/`) & Modèle (`model/` / `dto/`)** : exécute les requêtes Hibernate dans une session dédiée et matérialise les entités en DTO (`com.africalink.social.dto.*`) avant fermeture de la session.
5. **Vue (`WEB-INF/views/*.jsp`)** : affiche les DTO via EL/JSTL (`<c:out />` systématique) après `forward` (sur `GET`) ou `sendRedirect` PRG (sur `POST`).

## Configuration locale et lancement

1. Importez le schéma [src/main/resources/africalink.sql](src/main/resources/africalink.sql) dans MySQL / MariaDB (base `africalink`).
2. Copiez `src/main/resources/db.properties.example` vers `src/main/resources/db.properties` et renseignez votre mot de passe local (`db.properties` est ignoré par Git).
3. Compilez le projet et exécutez les tests unitaires JUnit 5 :
   ```bash
   mvn clean package
   ```
4. Déployez `target/africalink-social.war` dans le dossier `webapps/` d'**Apache Tomcat 10.1** (Java 17+) et démarrez Tomcat.
5. Ouvrez `http://localhost:8080/africalink-social/` (ou le port configuré dans `server.xml`).

## Limites connues et évolutions à prévoir

- **Invitation aux groupes privés** : le flux d'invitation / d'acceptation de nouveaux membres dans un groupe privé reste à développer (les membres actuels restent conservés et les non-membres ne peuvent pas rejoindre un groupe privé directement).
- **Jeton CSRF sur les formulaires avec fichiers (`multipart/form-data`)** : pour éviter que `CsrfFilter` ne déclenche le parsing du corps multipart avant `@MultipartConfig` (et ne provoque une erreur 500 sur les fichiers trop volumineux), le jeton CSRF est actuellement transmis dans la query string de l'attribut `action` des formulaires d'upload (`/fil` et `/profil`). En production derrière un proxy enregistrant les query strings dans ses logs d'accès, ce jeton pourrait y apparaître ; l'évolution recommandée est d'envoyer le jeton via l'en-tête `X-CSRF-Token` (déjà accepté par `CsrfFilter`) ou un filtre multipart dédié.
- **Formatage et assemblage DTO dans les DAO** : pour éviter les `LazyInitializationException` sans activer `hibernate.enable_lazy_load_no_trans`, les méthodes `toViews` des DAO réalisent encore un peu de formatage de présentation (`DateFormatUtil`, nom court, libellés par défaut) lors de l'assemblage des `*View`.
- **Validation des fichiers uploadés** : la vérification repose sur une liste blanche d'extensions/MIME et une limite de taille (5 Mo avatars, 25 Mo médias), sans inspection des *magic bytes* binaires.
