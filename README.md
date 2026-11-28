# CampusConnect

Réseau social universitaire des clubs de l'ENSAM Casablanca.
**Stack :** Spring Boot 4 · Spring MVC + **Thymeleaf** (rendu côté serveur, pas de React) · Spring Data JPA · Spring Security (BCrypt) · MySQL.

## Lancer le projet

1. Créer la base et les données de démonstration :
   ```bash
   mysql -u tp_user -p campusconnect < database/campusconnect.sql
   ```
   Le script **supprime puis recrée** les 6 tables du livrable (`utilisateur`, `club`, `role_club`, `adhesion`, `abonnement`, `publication`).
2. Vérifier l'adresse de la base et l'utilisateur MySQL dans `src/main/resources/application.properties`.
3. Donner le mot de passe MySQL, qui n'est pas versionné : copier `application-local.properties.example`
   en `application-local.properties` (à la racine du projet, ignoré par Git) et le compléter,
   ou définir la variable d'environnement `DB_PASSWORD`.
4. Démarrer depuis la racine du projet (JDK 21) : `./mvnw spring-boot:run` puis ouvrir <http://localhost:8080>.

Sans le script de démonstration, l'administrateur `admin@ensam.ma` n'est créé au démarrage que si
`APP_ADMIN_PASSWORD` (ou `app.admin.password`) est défini, avec au moins 8 caractères.

> Les mots de passe de démonstration ci-dessous sont publics : ne pas charger ce script en production.

## Comptes de démonstration

| E-mail | Mot de passe | Profil |
|---|---|---|
| admin@ensam.ma | Admin123! | Administrateur principal |
| aya.smali@ensam.ma | Etudiant123! | Responsable média · AI & Data Club |
| ibtissame.eljezzar@ensam.ma | Etudiant123! | Responsable adhésion · AI & Data Club, responsable média · Robotics |
| etudiant@ensam.ma | Etudiant123! | Étudiante simple (Salma Benali) |
| nora.idrissi@ensam.ma | Etudiant123! | Compte désactivé (connexion refusée) |

Tous les autres étudiants du script utilisent `Etudiant123!`.

## Correspondance avec le Livrable 2

| N° | Fonctionnalité | Où |
|---|---|---|
| F1 | Connexion / déconnexion | `/login`, `SecurityConfig`, `UtilisateurDetailsService` |
| F2 | Consulter / modifier son profil | `/profile`, `/settings` |
| F3 | Créer, modifier, supprimer un club | `/admin` → onglet Clubs |
| F4 | Créer les comptes | `/admin` → onglet Comptes |
| F5 | Attribuer un rôle dans un club | `/admin` → onglet Rôles (le responsable devient membre actif) |
| F6 | Publication de l'école (annonce / compétition) | `/admin` → onglet Publications de l'école |
| F7 | Liste des clubs, page d'un club | `/clubs`, `/clubs/{id}` |
| F8 | Modifier la page du club | `/club-management` → Page du club |
| F9–F11 | Publier, modifier, supprimer, choisir type et visibilité | `/club-management` → Publications |
| F12 | Suivre / ne plus suivre | boutons « Suivre » |
| F13 | Liste des abonnés | `/club-management` → Abonnés |
| F14 | Fil d'actualité (clubs suivis + école) | `/home` |
| F15–F17 | Ajouter un membre, liste des membres, valider / désactiver | `/club-management` → Demandes, Membres |
| F18 | Publications privées selon l'adhésion | `PublicationAffichageService` |
| F19 | Demander à adhérer | page du club |
| F20 | Consulter les compétitions | `/competitions` |

Hors périmètre (absent du code) : notifications, likes, commentaires, signalements, événements, inscription aux compétitions, messagerie.

**Titre d'une publication :** le livrable ne prévoit pas de colonne `titre` ; la première ligne du `contenu` est affichée comme titre.
