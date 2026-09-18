# ÉTAT D'AVANCEMENT DU PROJET (PROJECT_STATUS.md) — MOHSINON

**Dernière mise à jour :** 19 Septembre 2026  
**Statut Global :** **Milestone 5 Terminé, Validé & Clôturé** 🚀  

---

## 📊 Tableau de Bord des Milestones

| Milestone | Périmètre | Statut | Tests / Validation |
| :--- | :--- | :---: | :--- |
| **Milestone 0** | **Foundation + Documentation + Repository** | 🟢 **Terminé** | Documentation rédigée, Git initialisé, `.gitignore` créé, arborescences créées. |
| **Milestone 1** | **Core + Config + Database + BaseEntity + Exceptions** | 🟢 **Terminé** | 24 tests unitaires & d'intégration passés (GeoLocation, BaseEntity UUID, PageResponse, Impact Ledger, RFC 7807). |
| **Milestone 2** | **Identity + Authentication + JWT + Refresh Tokens** | 🟢 **Terminé** | 41 tests passés (Enregistrement, Login, JWT Access/Refresh, Rotation automatique, Détection de réutilisation/fraude, Logout, Migration Flyway V1). |
| **Milestone 3** | **Authorization + Roles + Permissions + Contextual Memberships** | 🟢 **Terminé & Clôturé** | 110 tests passés (Pipeline Deny by Default, PermissionRegistry in-memory, Membership lifecycle, Isolation stricte cross-mosque, Évaluateur SpEL `@authz`, Migration Flyway V2 sur PostgreSQL 18.2). |
| **Milestone 4** | **Users + Profiles & Credential Security** | 🟢 **Terminé & Clôturé** | 138 tests passés (UserProfile 1:1, Privacy-by-Design, DTOs Public/Private étanches, REST API `/me` et `/public`, Changement de mot de passe sécurisé avec révocation de session, Migration Flyway V3). |
| **Milestone 5** | **Mosques + Local Hub Governance + Memberships** | 🟢 **Terminé & Clôturé** | **205 tests passés** (Entité `Mosque`, Flyway V4, DTOs Public/Private, API REST de recherche/géolocalisation, Gouvernance et adhésions locales `@authz.hasPermission`, Isolation cross-mosque étanche). |
| **Milestone 6** | **Donations Multi-Ressources** | ⚪ À venir | Prochaine étape prioritaire. |
| **Milestone 7** | **Volunteers + Skills** | ⚪ À venir | - |
| **Milestone 8** | **Initiatives + Projects** | ⚪ À venir | - |
| **Milestone 9** | **Impact + Reputation + Badges** | ⚪ À venir | - |

---

## 🔍 Détail du Milestone 5 (Mosques & Local Hub Governance)

### Sous-étapes & Commits :
1. ✅ **M5.1 — Mosque Domain & Persistence** (`edb0357`) :
   - Entité JPA `Mosque` (dérivant de `BaseEntity`, avec coordonnées `@Embedded GeoLocation`, contact, capacité, statut).
   - Enum `MosqueStatus` (`PENDING_VERIFICATION`, `VERIFIED`, `REJECTED`, `INACTIVE`).
   - Repository `MosqueRepository` avec pagination par statut, recherche insensible à la casse par ville, et filtrage par bounding box.
   - Migration Flyway `V4__init_mosques_schema.sql` (table `mosques`, FKs vers `users(id)`, index sur statut, ville, localisation).
2. ✅ **M5.2 — Mosque Service & DTOs** (`dc8ae03`) :
   - DTOs d'enregistrement et mise à jour (`CreateMosqueRequest`, `UpdateMosqueRequest`).
   - Séparation stricte des DTOs de réponse : `MosqueResponse` (authentifié / interne) vs `PublicMosqueResponse` (public, données d'administration masquées).
   - Service métier `MosqueService` / `DefaultMosqueService` gérant la création sécurisée (démarrage forcé en `PENDING_VERIFICATION`), les transitions d'état et la recherche géographique.
3. ✅ **M5.3 — Mosque REST API & Public Search** (`c6c3350`) :
   - Endpoint authentifié `POST /api/v1/mosques` (créateur résolu depuis la session JWT).
   - Endpoint authentifié `GET /api/v1/mosques/{id}` et `PUT /api/v1/mosques/{id}` protégés par `@authz.canManageMosque`.
   - Endpoints publics `GET /api/v1/public/mosques` et `GET /api/v1/public/mosques/{id}` restreints aux seules mosquées `VERIFIED`.
   - Documentation OpenAPI complète (`@Tag`, `@Operation`, `@SecurityRequirement`).
4. ✅ **M5.4 — Mosque Governance & Membership REST API** (`931c843`) :
   - DTOs `AssignMosqueMemberRequest` et `MosqueMemberResponse`.
   - Contrôleur `MosqueMembershipController` (`/api/v1/mosques/{mosqueId}/members`) pour lister, assigner et révoquer les membres locaux.
   - Sécurisation via `@PreAuthorize("@authz.hasPermission(principal, 'MOSQUE_MANAGE_MEMBERS', 'MOSQUE', #mosqueId)")`.
   - Réutilisation à 100% de `MembershipService` (M3) et validation anti-débordement cross-mosque.
5. ✅ **M5.5 — Lifecycle Validation & Closure** :
   - Test d'intégration bout-en-bout `MosqueLifecycleIntegrationTest` validant l'ensemble du cycle de vie et des frontières d'étanchéité.
   - Suite complète : 205 tests passés avec succès (`mvn clean test`), 0 échec, 0 erreur.

---

## 🎯 Prochaine Étape Immédiate
👉 **Milestone 6 : Multi-Resource Donations**
- Modélisation des dons multi-ressources (`DonationItem`, catégories : argent, nourriture, vêtements, matériel, temps).
- Gestion des points relais mosquée et des remises directes.
- Intégration de la traçabilité et des autorisations M3 (`DONATION_CREATE`, `DONATION_MANAGE`, `DONATION_VERIFY`).
