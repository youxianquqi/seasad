# Copilot Instructions for Solo

## Project Snapshot
- This repository is defined as a Vue 3 + Vite frontend and Spring Boot backend project.
- The main business domain is a university club alliance platform with three main user roles: student, social organization, and admin.
- The current workspace contains a project plan rather than implementation code, so focus on aligning guidance with the architecture and module design in `PLAN.md`.

## What to look for first
- Frontend structure under `frontend/` should contain `src/api`, `src/components`, `src/views`, `src/router`, `src/stores`, `src/layouts`, `src/hooks`, `src/utils`.
- Backend structure under `backend/src/main/java/com/solo/` should contain `controller`, `service`, `mapper`, `entity`, `dto`, `vo`, `config`, `common`, `job`, `utils`.
- Authentication is JWT-based, with frontend token storage handled in utilities and backend token helpers in `utils`.

## Key architecture patterns
- REST API boundaries are grouped by domain: `/api/auth`, `/api/user`, `/api/clubs`, `/api/activities`, `/api/knowledge`, `/api/recruitments`, `/api/messages`, `/api/rankings`, `/api/tags`, `/api/reports`, `/api/admin`, `/api/ai`.
- Backend uses MyBatis-Plus mappers for database access and separates request/response objects into `dto` / `vo`.
- Frontend likely uses Axios wrappers in `src/api` and Pinia stores for session/user state.
- Real-time messaging is expected via WebSocket plus `/api/messages` for conversation history.

## Domain-specific conventions
- `user.role` distinguishes `student`, `organization`, `admin`.
- `club_certification`, `knowledge_article.auditStatus`, `recruitment.auditStatus` are audit control points.
- `conversation.sceneType` and `sceneId` tie chat to business scenarios (recruitment, club cooperation, activity collaboration).
- `message.messageType` and `isRead` capture chat metadata.
- `report_record` is the moderation record for content and user reports.

## Productivity guidance
- Prioritize features in the MVP scope: registration/login, club listing/details, activity publish/join, recruitment publish/apply, knowledge articles, basic chat, admin review.
- Use the plan's API module names and route patterns as the canonical design when adding or refactoring routes and controllers.
- Keep frontend route naming consistent with `/clubs`, `/activities`, `/recruitments`, `/knowledge`, `/messages`, `/register`, `/login`, `/dashboard`.

## When writing code
- Match backend DTO/VO naming to the plan’s domain entities and API modules.
- Keep frontend components generic and reusable: club cards, activity cards, recruitment cards, pagination/search wrappers.
- Use `tag` as a shared dictionary for filtering clubs, activities, and recruitments.
- Do not invent new high-level modules outside the listed domains without checking the plan.

## Notes for future updates
- If actual repository files appear later, update this instruction file to map real source paths and build commands.
- The current repo has no existing `.github/copilot-instructions.md`; preserve this file for project-specific agent guidance.
