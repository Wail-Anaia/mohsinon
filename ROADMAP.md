# FEUILLE DE ROUTE (ROADMAP) — MOHSINON

La feuille de route suit strictement le principe :  
**BUILD SMALL → VALIDATE → DOCUMENT → EXPAND**

---

## 🎯 Phase 1 : Le MVP Fondateur (Milestones 0 à 9)

```mermaid
flowchart LR
    M0[M0: Foundation] --> M1[M1: Core & Config]
    M1 --> M2[M2: Auth & JWT]
    M2 --> M3[M3: RBAC & Perms]
    M3 --> M4[M4: Users & Profiles]
    M4 --> M5[M5: Mosques & Hubs]
    M5 --> M6[M6: Donations]
    M6 --> M7[M7: Volunteers & Skills]
    M7 --> M8[M8: Initiatives & Projects]
    M8 --> M9[M9: Reputation & Badges]
```

---

### 🔹 Milestone 0 : Foundation, Documentation & Repository
- [x] Initialisation du dépôt Git avec `.gitignore` universel.
- [x] Création des 9 documents de référence et de la baseline technique.
- [x] Mise en place de l'arborescence documentaire (`docs/daily/`, `docs/architecture/`, etc.).
- [x] Squelette de projet Backend (Spring Boot 3 / Java 17) et Frontend (Angular 18+).

### 🔹 Milestone 1 : Core Foundation & Infrastructure
- [x] Configuration Spring Boot 3.x, profils `dev` (H2-PostgreSQL) et `prod` (PostgreSQL/PostGIS).
- [x] Entités de base `BaseEntity` (id, timestamps d'audit `createdAt`/`updatedAt`, `version` optimistic locking).
- [x] Gestion centralisée des exceptions conforme **RFC 7807 (Problem Details)**.
- [x] Structure de pagination & filtrage standardisée (`PageResponse`, `FilterCriteria`).
- [x] Abstraction de géolocalisation `GeoLocation` (calcul Haversine découplé).
- [x] Configuration Flyway initiale (Migration V1).

### 🔹 Milestone 2 : Identity & Authentication (JWT & Refresh Tokens)
- [x] Entités `User`, `RefreshToken` (stockage SHA-256).
- [x] Services `AuthService`, `TokenProvider` (JJWT 0.12+).
- [x] Rotation automatique et révocation des Refresh Tokens avec détection de fraude.
- [x] Filtre de sécurité JWT (`JwtAuthenticationFilter`) & Endpoints `/api/v1/auth/login`, `/register`, `/refresh`, `/logout`, `/me`.
- [x] Tests unitaires et d'intégration de sécurité (41 tests).

### 🔹 Milestone 3 : Authorization, Roles & Permissions (Gouvernance Locale Tridimensionnelle)
- [x] Modèle tridimensionnel : Rôle Global $\neq$ Permission $\neq$ Membership $\neq$ ResourceContext.
- [x] Registre statique `PermissionRegistry` in-memory (zéro jointure SQL).
- [x] Entités `GlobalRole`, `UserGlobalRole`, `Membership` (avec cycle de vie et expiration).
- [x] Moteur d'autorisation `AuthorizationService` (pipeline Deny-by-Default en 6 étapes).
- [x] Gestionnaire de positions locales `MembershipService`.
- [x] Évaluateur Spring Security SpEL `@authz` (`SecurityAuthzEvaluator`).
- [x] Migration Flyway V2 (`V2__init_authorization_schema.sql`) validée sur PostgreSQL 18.2.
- [x] Tests d'étanchéité et preuve formelle d'isolation cross-mosque (110 tests passés).

### 🔹 Milestone 4 : Users & Profiles & Credential Security
- [x] Entité JPA `UserProfile` et migration Flyway V3 (`V3__init_user_profiles_schema.sql`).
- [x] Protection stricte de la vie privée (Privacy-by-Design : aucune donnée GPS fine ni téléphone exposés publiquement).
- [x] DTOs étanches : `PrivateUserProfileResponse`, `PublicUserProfileResponse`, `UpdateUserProfileRequest`.
- [x] Endpoints REST `GET /api/v1/users/me`, `PUT /api/v1/users/me`, `GET /api/v1/public/users/{username}` documentés OpenAPI.
- [x] Gestion du changement de mot de passe sécurisé (`PUT /api/v1/auth/password`) et révocation des sessions actives.
- [x] Validation complète du cycle de vie du profil (138 tests passés).

### 🔹 Milestone 5 : Mosques, Local Hub Governance & Memberships
- [x] Entité `Mosque`, `MosqueStatus` et migration Flyway V4 (`V4__init_mosques_schema.sql`).
- [x] DTOs `CreateMosqueRequest`, `UpdateMosqueRequest`, `MosqueResponse`, `PublicMosqueResponse`.
- [x] Recherche et découverte publique de mosquées vérifiées (pagination, ville, rayon de proximité géographique).
- [x] API de gouvernance et de gestion des membres locaux (`/api/v1/mosques/{mosqueId}/members`).
- [x] Isolation stricte cross-mosque garantie par le moteur d'autorisation M3 (`MOSQUE_MANAGE_MEMBERS`, `@authz`).
- [x] Validation de bout-en-bout et étanchéité complète (205 tests passés).

### 🔹 Milestone 6 : Multi-Resource Donations
- [x] Entité générique `Donation` et catégories : `MONEY`, `CLOTHES`, `FOOD`, `FURNITURE`, `BOOKS`, `EQUIPMENT`, `MATERIAL`, `SERVICE`, `TIME`.
- [x] Cycle de vie complet : `DRAFT` $\rightarrow$ `AVAILABLE` $\rightarrow$ `RESERVED` $\rightarrow$ `COMPLETED` / `CANCELLED` avec verrouillage optimiste `@Version`.
- [x] Point relais à la mosquée (`MOSQUE_RELAY` vérifié) ou échange direct (`DIRECT`).
- [x] DTOs étanches et Privacy-by-Design (`PublicDonationResponse` sans coordonnées fines ni PII).
- [x] API REST de recherche, géolocalisation et cycle de vie (`/api/v1/donations`, `/api/v1/public/donations`).
- [x] Validation de bout-en-bout et étanchéité complète (304 tests passés).

### 🔹 Milestone 7 : Volunteers & Skills
- [ ] Taxonomie des compétences (`Skill`, `UserSkill`, niveaux de `BEGINNER` à `MASTER`).
- [ ] Profil de disponibilité bénévole.
- [ ] Moteur de mise en correspondance (matching) entre besoins locaux et compétences disponibles.

### 🔹 Milestone 8 : Initiatives & Projects
- [ ] Cycle de vie complet : Besoin/Idée → Validation locale (Mosquée/Modérateur) → Projet → Jalons (`Milestones`) → Exécution.
- [ ] Gestion des participants et des tâches.
- [ ] Enregistrement des preuves d'impact (comptes-rendus, photos vérifiées).

### 🔹 Milestone 9 : Reputation, Impact Points & Badges
- [ ] Système de points d'impact (`Impact Points`) basé sur des actions réelles vérifiées.
- [ ] Attribution de badges de reconnaissance communautaire.
- [ ] Historique d'impact auditable et profil public de contribution.
- [ ] Préparation du concept d'unité de contribution interne (sans cryptomonnaie réelle).

---

## 🚀 Phase 2 : Extensions & Échelle Mondiale (Post-MVP)

- **Module Education & Mentorat** : Partage de savoirs, cours communautaires, mentorat structuré.
- **Module Marketplace Solidaire** : Échanges de biens sans monnaie spéculative.
- **Module Insertion & Emploi** : Connexion entre talents locaux et opportunités professionnelles.
- **Gouvernance Décentralisée** : Conseils communautaires, votes transparents et mandats audités.
- **Mohsinon AI** : Détection des doublons d'idées, recommandations d'entraide, assistance au cadrage de projets.
