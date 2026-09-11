# Journal de Bord — 11 Septembre 2026 (Milestone 4)

**Objet :** Implémentation, Validation et Clôture Officielle du Module Users + Profiles & Sécurité des Identifiants (Milestone 4)  
**Auteur :** Équipe d'Ingénierie Mohsinon  

---

## 1. Contexte & Objectifs

Le Milestone 4 dote la plateforme Mohsinon d'une gestion complète et sécurisée du profil utilisateur et de ses données de communauté, en respectant rigoureusement le principe de **Privacy-by-Design** (RGPD / NFR-SEC-01) :
- Séparation stricte entre données de compte privées et vue publique communautaire.
- Aucune adresse personnelle exacte ni coordonnées GPS de domicile exposées publiquement (utilisation exclusive d'un floutage géographique ~1.1 km).
- Gestion sécurisée du changement de mot de passe avec révocation automatique des sessions actives.

---

## 2. Réalisations Techniques par Sous-Étape

1. **M4.1 — Profile Domain & Persistence** (`1696f27`) :
   - Entité JPA `UserProfile` dérivant de `BaseEntity` (1:1 avec `User`).
   - Repository `UserProfileRepository`.
   - Migration Flyway `V3__init_user_profiles_schema.sql` validée sur PostgreSQL 18.2 avec `ddl-auto: validate`.
2. **M4.2 — Profile Service & DTOs Étanches** (`3d12697`) :
   - DTOs distincts au niveau des types : `PrivateUserProfileResponse` (propriétaire), `PublicUserProfileResponse` (communauté), `UpdateUserProfileRequest` (champs modifiables).
   - Service `UserProfileService` / `DefaultUserProfileService` avec gestion du cycle de vie et onboarding lazy.
3. **M4.3 — REST Profile API + Security + OpenAPI** (`fec48a6`) :
   - `GET /api/v1/users/me` et `PUT /api/v1/users/me` protégés par JWT avec résolution d'identité via `CurrentUserProvider`.
   - `GET /api/v1/public/users/{username}` accessible publiquement avec protection contre l'énumération des comptes (404 Not Found pour comptes suspendus/inactifs).
   - Documentation OpenAPI/Swagger complète.
4. **M4.4 — Password Change & Credential Security** (`beae9c1`) :
   - DTO `ChangePasswordRequest` et endpoint `PUT /api/v1/auth/password`.
   - Vérification du mot de passe actuel via `passwordEncoder.matches`, ré-encodage BCrypt, et révocation immédiate de toutes les sessions refresh actives.
5. **M4.5 — Validation Globale & Tests** :
   - Validation de l'isolation d'identité et de tous les cas limites.
   - 138 tests exécutés avec succès (`mvn clean test`), 0 échec, 0 erreur, 0 ignoré.

---

## 3. Synthèse des Commits du Milestone 4

- `1696f27` — `feat(profile): implement milestone 4.1 user profile entity, repository and flyway v3 migration`
- `3d12697` — `feat(profile): implement milestone 4.2 profile service, public and private dtos and privacy tests`
- `fec48a6` — `feat(profile): expose profile rest api with security and openapi`
- `beae9c1` — `feat(auth): implement secure password change and session revocation`

---

## 4. Statut de Clôture

Le **Milestone 4** est officiellement validé, documenté et clôturé.

👉 **Prochaine Étape : Milestone 5 — Mosques, Imam & Mosque Committee**.
