# JOURNAL DES MODIFICATIONS (CHANGELOG) — MOHSINON

Toutes les modifications notables apportées au projet Mohsinon sont consignées dans ce document.  
Le format est basé sur [Keep a Changelog](https://keepachangelog.com/fr/1.0.0/), et ce projet adhère à [Semantic Versioning](https://semver.org/lang/fr/).

---

## [0.7.0-alpha] - 2026-10-21

### Ajouté (Milestone 6 : Multi-Resource Donations & Resource Sharing — Clôturé)
- **Modèle de Domaine & Persistance Don (M6.1 - Commit `9d6b693`)** :
  - Entité JPA `Donation` (dérivant de `BaseEntity` avec verrouillage optimiste `@Version` et `@Embedded GeoLocation`).
  - Enums `DonationCategory` (9 catégories : `MONEY`, `FOOD`, `CLOTHES`, `FURNITURE`, `BOOKS`, `EQUIPMENT`, `MATERIAL`, `SERVICE`, `TIME`), `DonationStatus` (`DRAFT`, `AVAILABLE`, `RESERVED`, `COMPLETED`, `CANCELLED`), `ItemCondition` et `PickupMode` (`DIRECT`, `MOSQUE_RELAY`).
  - Migration Flyway `V5__init_donations_schema.sql` (table `donations`, index de performance et contraintes d'intégrité vers `users` et `mosques`).
  - Repository `DonationRepository` avec pagination par statut, catégorie, ville et géolocalisation par bounding box sans PostGIS.
- **Service Métier & DTOs Étanches (M6.2 - Commit `619d7fd`)** :
  - DTOs `CreateDonationRequest`, `UpdateDonationRequest`, `ReserveDonationRequest`.
  - Séparation stricte : `DonationResponse` (authentifié / interne) vs `PublicDonationResponse` (public, masquage complet de l'identité du donateur, bénéficiaire, motif d'annulation et coordonnées fines).
  - Service `DonationService` / `DefaultDonationService` résolvant le donateur depuis le JWT courant.
- **REST Donation API & Découverte Publique (M6.3 - Commit `d31cd05`)** :
  - Endpoints authentifiés `POST /api/v1/donations`, `GET /api/v1/donations/{id}` et `PUT /api/v1/donations/{id}`.
  - Endpoints publics `GET /api/v1/public/donations` et `GET /api/v1/public/donations/{id}` restreints aux seuls dons `AVAILABLE` (404 Not Found sur les autres statuts).
  - Recherche par catégorie, ville et proximité géographique (rayon en km).
- **Cycle de Vie, Réservation & Gouvernance (M6.4 - Commit `9d86034`)** :
  - DTO `CancelDonationRequest`.
  - Endpoints de transition : `POST /api/v1/donations/{id}/publish`, `/reserve`, `/cancel-reservation`, `/complete`, `/cancel`.
  - Contrôle d'éligibilité : le mode relais mosquée `MOSQUE_RELAY` impose que la mosquée associée soit `VERIFIED`.
  - Gouvernance M3 et isolation cross-mosque : seuls les gestionnaires de la mosquée rattachée disposant de la permission `DONATION_MANAGE` peuvent intervenir sur un don relais. Les dons directs restent strictement inaccessibles aux gestionnaires de mosquées.
- **Validation Bout-en-Bout & Clôture (M6.5)** :
  - Test d'intégration complet `DonationLifecycleIntegrationTest` vérifiant toute la chaîne : création DRAFT $\rightarrow$ tentative sur mosquée non vérifiée bloquée $\rightarrow$ publication sur mosquée vérifiée $\rightarrow$ découverte publique $\rightarrow$ réservation $\rightarrow$ étanchéité publique $\rightarrow$ annulation de réservation $\rightarrow$ ré-apparition publique $\rightarrow$ complétion $\rightarrow$ étanchéité des dons directs.
  - Suite complète : 304 tests exécutés avec succès (`mvn test`), 0 échec, 0 erreur, 0 ignoré.

---

## [0.6.0-alpha] - 2026-09-19

### Ajouté (Milestone 5 : Mosques + Local Hub Governance & Memberships — Clôturé)
- **Modèle de Domaine & Persistance Mosquée (M5.1 - Commit `edb0357`)** :
  - Entité JPA `Mosque` (dérivant de `BaseEntity`) avec nom, description, adresse, quartier, code postal, coordonnées `@Embedded GeoLocation`, capacité, contacts, statut `MosqueStatus`, `registeredBy`, `verifiedBy` et `verifiedAt`.
  - Migration Flyway `V4__init_mosques_schema.sql` créant la table `mosques` avec clés étrangères vers `users(id)` et index optimisés (statut, ville, composite statut+ville, localisation spatiale).
  - Repository `MosqueRepository` avec support de pagination, recherche insensible à la casse et requêtes par bounding box sans PostGIS.
- **Service Métier & DTOs Étanches (M5.2 - Commit `dc8ae03`)** :
  - DTOs `CreateMosqueRequest` et `UpdateMosqueRequest` avec validations Bean Validation.
  - Séparation stricte : `MosqueResponse` (authentifié / interne) vs `PublicMosqueResponse` (public, données d'administration masquées).
  - Service `MosqueService` / `DefaultMosqueService` appliquant le démarrage forcé en `PENDING_VERIFICATION`, les transitions de cycle de vie (`verify`, `reject`, `deactivate`) et la visibilité exclusive des mosquées `VERIFIED` en public.
- **REST Mosque API & Recherche Publique (M5.3 - Commit `c6c3350`)** :
  - `POST /api/v1/mosques` (création sécurisée rattachée à l'utilisateur JWT courant).
  - `GET /api/v1/mosques/{id}` et `PUT /api/v1/mosques/{id}` protégés par `@authz.canManageMosque` et `@authz.hasPermission`.
  - `GET /api/v1/public/mosques` et `GET /api/v1/public/mosques/{id}` avec filtrage par ville, rayon kilométrique et masquage complet des données privées/non-vérifiées (404 Not Found).
  - Documentation OpenAPI complète (`@Tag`, `@Operation`, `@SecurityRequirement`).
- **Gouvernance Locale & API d'Adhésion (M5.4 - Commit `931c843`)** :
  - Endpoints `/api/v1/mosques/{mosqueId}/members` (`GET`, `POST`, `DELETE`) pour lister, assigner et révoquer les membres locaux.
  - Sécurisation via `@PreAuthorize("@authz.hasPermission(principal, 'MOSQUE_MANAGE_MEMBERS', 'MOSQUE', #mosqueId)")`.
  - Réutilisation intégrale de `MembershipService` (M3) et validation de l'isolation cross-mosque.
- **Validation Bout-en-Bout & Clôture (M5.5)** :
  - Test d'intégration complet `MosqueLifecycleIntegrationTest` validant l'ensemble de la chaîne de valeur.
  - Suite complète : 205 tests exécutés avec succès (`mvn clean test`), 0 échec, 0 erreur, 0 ignoré.

---

## [0.5.0-alpha] - 2026-09-11

### Ajouté (Milestone 4 : Users + Profiles & Credential Security — Clôturé)
- **Modèle de Données & Entité UserProfile (M4.1 - Commit `1696f27`)** : Entité JPA `UserProfile` (1:1 avec `User`) encapsulant bio, avatar, téléphone, langue préférée, et localisation (`GeoLocation`).
- **Migration Flyway V3 (M4.1)** : Script SQL `V3__init_user_profiles_schema.sql` créant la table `user_profiles` avec clé étrangère en cascade et index sur `user_id` et `city`.
- **Privacy-by-Design & DTOs Étanches (M4.2 - Commit `3d12697`)** :
  - `PrivateUserProfileResponse` pour l'utilisateur authentifié (contenant coordonnées complètes et téléphone).
  - `PublicUserProfileResponse` pour la communauté (exclusion stricte d'email, téléphone, statut de compte, et fourniture d'une localisation approximative `getApproximateLocation()` ~1.1 km).
  - `UpdateUserProfileRequest` restreint aux champs modifiables sans altération possible des rôles ou de l'identité.
- **Service Métier UserProfileService (M4.2)** : Service d'application gérant la consultation et la mise à jour transactionnelle des profils avec onboarding lazy.
- **REST Profile API & OpenAPI (M4.3 - Commit `fec48a6`)** :
  - `GET /api/v1/users/me` et `PUT /api/v1/users/me` protégés par JWT (résolution exclusive du `userId` via `CurrentUserProvider`).
  - `GET /api/v1/public/users/{username}` accessible publiquement avec protection contre l'énumération des comptes suspendus/inactifs (404 Not Found).
  - Documentation OpenAPI complète avec `@Tag`, `@Operation` et `@SecurityRequirement(name = "BearerAuth")`.
- **Gestion Sécurisée du Mot de Passe (M4.4 - Commit `beae9c1`)** :
  - `ChangePasswordRequest` et endpoint `PUT /api/v1/auth/password`.
  - Vérification de l'ancien mot de passe via `passwordEncoder.matches`, ré-encodage BCrypt, et révocation immédiate de toutes les sessions refresh actives via `refreshTokenRepository.revokeAllActiveByUserId`.
- **Validation Globale & Tests (M4.5)** : 138 tests exécutés avec succès (`mvn clean test`), 0 échec, 0 erreur, 0 ignoré.

---

## [0.4.0-alpha] - 2026-08-30

### Ajouté (Milestone 3 : Authorization & Contextual Governance — Clôturé)
- **Modèle Tridimensionnel d'Autorisation** : Découplage strict entre Rôles Globaux (`GlobalRoleType`), Positions Locales (`MembershipRole`), Permissions Granulaires (`PermissionType`), et Contexte (`ResourceContext`).
- **ResourceContext Value Object** : Encapsulation immuable `(resourceType, resourceId)` avec constructeurs typés (`ResourceContext.mosque(id)`).
- **PermissionRegistry In-Memory** : Registre statique immuable résolvant les permissions sans jointure SQL (ADR-013).
- **Entités JPA & Persistance** : `GlobalRole`, `UserGlobalRole`, `Membership` (avec statuts `ACTIVE`, `PENDING_APPROVAL`, `REVOKED`, `EXPIRED`, audit `assignedBy` et date de fin optionnelle).
- **Moteur d'Autorisation (`AuthorizationService` / `DefaultAuthorizationService`)** : Pipeline Deny-by-Default en 6 étapes garantissant l'isolation inter-mosquées et le bypass universel pour `ROLE_ADMIN` (ADR-012).
- **MembershipService** : Gestion du cycle de vie des appartenances et positions locales (Imam, Président, Trésorier, etc.).
- **Évaluateur Spring Security SpEL (`SecurityAuthzEvaluator` / `@authz`)** : Composant `@Component("authz")` pour annotations déclaratives `@PreAuthorize`.
- **Intégration UserPrincipal** : Chargement dynamique des rôles globaux dans le contexte de sécurité via `JwtAuthenticationFilter`.
- **Flyway V2** : Script de migration SQL `V2__init_authorization_schema.sql` validé sur serveur réel PostgreSQL 18.2 (`mohsinon_db`) avec `ddl-auto: validate`.
- **Tests & Validation** : 110 tests unitaires et d'intégration validés sans erreur (`mvn clean test`), incluant la preuve formelle d'isolation cross-mosque, l'étanchéité inter-ressources et la frontière d'authentification 401/403.

---

## [0.3.0-alpha] - 2026-08-15

### Ajouté (Milestone 2 : Identity & Authentication)
- **Modèle User** : Entité `User` (`UUID id`, `username`, `email`, `passwordHash`, `firstName`, `lastName`, `displayName`, `status`).
- **UserStatus** : Enum de cycle de vie de compte (`ACTIVE`, `INACTIVE`, `SUSPENDED`, `PENDING_VERIFICATION`).
- **RefreshToken & Sécurité** : Entité `RefreshToken` avec stockage haché (SHA-256), rotation atomique et détection de réutilisation/fraude invalidant toutes les sessions (ADR-010).
- **JWT & TokenProvider** : Émission et validation de jetons JWT Access Token signés HMAC-SHA-256 (JJWT 0.12) et génération de refresh tokens sécurisés.
- **Filtres de Sécurité** : `JwtAuthenticationFilter`, `JwtAuthenticationEntryPoint` (formatant les 401 en RFC 7807 ProblemDetail).
- **Abstraction CurrentUserProvider** : Découplage de `SecurityContextHolder` via `CurrentUserProvider` / `SecurityContextCurrentUserProvider` (ADR-011).
- **Service d'Authentification** : `AuthService` gérant inscription, connexion, rafraîchissement avec rotation, déconnexion et profil.
- **API REST `/api/v1/auth/*`** : Endpoints `/register`, `/login`, `/refresh`, `/logout`, `/me`.
- **Flyway V1** : Script de migration SQL `V1__init_identity_schema.sql`.
- **Tests** : 41 tests unitaires et d'intégration validés sans erreur.

---

## [0.2.0-alpha] - 2026-08-15

### Ajouté (Milestone 1 : Core Foundation & Infrastructure)
- **BaseEntity** : Entité abstraite avec `UUID`, timestamps et verrouillage optimiste.
- **GeoLocation** : Value Object `@Embeddable` avec calcul Haversine et floutage de coordonnées.
- **RFC 7807 Problem Details** : `GlobalExceptionHandler` et hiérarchie `BusinessException`.
- **Pagination & Sorting** : DTOs génériques (`PageResponse<T>`, `PaginationRequest`).
- **Impact Transaction Ledger** : Modèle immuable `ImpactTransaction` et repository de calcul de solde.
- **Sécurité Core & Configuration** : `CoreSecurityConfig`, `JpaConfig`, `OpenApiConfig`, `/api/v1/health`.

---

## [0.1.0-alpha] - 2026-08-15

### Ajouté (Milestone 0 : Foundation, Documentation & Repository)
- Initialisation Git, `.gitignore`, suite documentaire complète et arborescence `docs/`.
