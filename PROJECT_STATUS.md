# ÉTAT D'AVANCEMENT DU PROJET (PROJECT_STATUS.md) — MOHSINON

**Dernière mise à jour :** 11 Septembre 2026  
**Statut Global :** **Milestone 4 Terminé, Validé & Clôturé** 🚀  

---

## 📊 Tableau de Bord des Milestones

| Milestone | Périmètre | Statut | Tests / Validation |
| :--- | :--- | :---: | :--- |
| **Milestone 0** | **Foundation + Documentation + Repository** | 🟢 **Terminé** | Documentation rédigée, Git initialisé, `.gitignore` créé, arborescences créées. |
| **Milestone 1** | **Core + Config + Database + BaseEntity + Exceptions** | 🟢 **Terminé** | 24 tests unitaires & d'intégration passés (GeoLocation, BaseEntity UUID, PageResponse, Impact Ledger, RFC 7807). |
| **Milestone 2** | **Identity + Authentication + JWT + Refresh Tokens** | 🟢 **Terminé** | 41 tests passés (Enregistrement, Login, JWT Access/Refresh, Rotation automatique, Détection de réutilisation/fraude, Logout, Migration Flyway V1). |
| **Milestone 3** | **Authorization + Roles + Permissions + Contextual Memberships** | 🟢 **Terminé & Clôturé** | 110 tests passés (Pipeline Deny by Default, PermissionRegistry in-memory, Membership lifecycle, Isolation stricte cross-mosque, Évaluateur SpEL `@authz`, Migration Flyway V2 sur PostgreSQL 18.2). |
| **Milestone 4** | **Users + Profiles & Credential Security** | 🟢 **Terminé & Clôturé** | **138 tests passés** (UserProfile 1:1, Privacy-by-Design, DTOs Public/Private étanches, REST API `/me` et `/public`, Changement de mot de passe sécurisé avec révocation de session, Migration Flyway V3). |
| **Milestone 5** | **Mosques + Imam + Mosque Committee + Memberships** | ⚪ À venir | Prochaine étape prioritaire. |
| **Milestone 6** | **Donations Multi-Ressources** | ⚪ À venir | - |
| **Milestone 7** | **Volunteers + Skills** | ⚪ À venir | - |
| **Milestone 8** | **Initiatives + Projects** | ⚪ À venir | - |
| **Milestone 9** | **Impact + Reputation + Badges** | ⚪ À venir | - |

---

## 🔍 Détail du Milestone 4 (Identity, Profile & Credential Security)

### Sous-étapes & Commits :
1. ✅ **M4.1 — Profile Domain & Persistence** (`1696f27`) :
   - Entité JPA `UserProfile` (1:1 avec `User`, dérivant de `BaseEntity`).
   - Méthode de préservation de la vie privée `getApproximateLocation()` (~1.1 km precision).
   - Repository `UserProfileRepository`.
   - Migration Flyway `V3__init_user_profiles_schema.sql` (`user_profiles`, contrainte FK cascade, index `user_id` et `city`).
2. ✅ **M4.2 — Profile Service & DTOs** (`3d12697`) :
   - Séparation stricte au niveau des types : `PrivateUserProfileResponse` (propriétaire) vs `PublicUserProfileResponse` (communauté).
   - DTO de mise à jour `UpdateUserProfileRequest` restreint aux champs modifiables (immutabilité des identifiants et rôles).
   - Service `UserProfileService` / `DefaultUserProfileService` avec gestion du cycle de vie et onboarding lazy.
3. ✅ **M4.3 — REST Profile API + Security + OpenAPI** (`fec48a6`) :
   - Endpoints `GET /api/v1/users/me` et `PUT /api/v1/users/me` (authentification obligatoire via `CurrentUserProvider`).
   - Endpoint public `GET /api/v1/public/users/{username}` (accessible sans JWT, zéro fuite de données privées, 404 pour comptes inactifs/suspendus).
   - Documentation complète OpenAPI/Swagger (`@Tag`, `@Operation`, `@SecurityRequirement`).
4. ✅ **M4.4 — Password Change & Credential Security** (`beae9c1`) :
   - DTO `ChangePasswordRequest` avec règles de complexité réutilisées de l'inscription ($\ge 8$ caractères).
   - Endpoint `PUT /api/v1/auth/password` (vérification `passwordEncoder.matches`, ré-encodage BCrypt, révocation automatique de toutes les sessions refresh actives).
5. ✅ **M4.5 — Lifecycle Validation & Closure** :
   - Validation de l'intégralité du cycle de vie et des frontières d'isolation d'identité.
   - Suite complète : 138 tests passés avec succès (`mvn clean test`), 0 échec, 0 erreur.

---

## 🎯 Prochaine Étape Immédiate
👉 **Milestone 5 : Mosques, Imam & Mosque Committee**
- Modélisation du domaine Mosquée (`Mosque`, adresses, géolocalisation, statut de vérification).
- Gouvernance locale et rattachement de l'Imam et du Comité de gestion.
- Recherche de proximité (Haversine / PostGIS).
- Administration locale protégée par le moteur d'autorisation M3 (`MOSQUE_UPDATE`, `MOSQUE_MANAGE_MEMBERS`).
