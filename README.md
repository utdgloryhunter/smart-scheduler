# SplitSmart

SplitSmart is a full-stack expense sharing app built with Spring Boot, React, JWT auth, PostgreSQL, Swagger, and Docker. It supports shared groups, flexible split types, settlement suggestions, notifications, analytics, and invite-based group onboarding.

## What works
- JWT signup and login
- Create groups from the UI
- Add shared expenses
- Equal, exact, and percentage splits
- Debt simplification and settlement recording
- Activity feed and notifications
- Monthly analytics
- Shareable group invite links
- Invite-based signup and join flow

## Architecture

### Backend
- Spring Boot 3
- Spring Security + JWT
- JPA / Hibernate
- PostgreSQL
- Layered structure: `controller -> service -> repository -> entity`

### Frontend
- React + Vite
- Tailwind CSS
- Route-based app shell
- Invite join pages and authenticated workspace

## Main backend folders
- [controller](/F:/prgm_workspace/splitwise%20codex/backend/src/main/java/com/splitsmart/api/controller)
- [service](/F:/prgm_workspace/splitwise%20codex/backend/src/main/java/com/splitsmart/api/service)
- [repository](/F:/prgm_workspace/splitwise%20codex/backend/src/main/java/com/splitsmart/api/repository)
- [dto](/F:/prgm_workspace/splitwise%20codex/backend/src/main/java/com/splitsmart/api/dto)
- [entity](/F:/prgm_workspace/splitwise%20codex/backend/src/main/java/com/splitsmart/api/entity)

## Database schema
See [docs/database-schema.sql](/F:/prgm_workspace/splitwise%20codex/docs/database-schema.sql).

## Demo accounts
- `alex@splitsmart.dev / Password123!`
- `maya@splitsmart.dev / Password123!`
- `jordan@splitsmart.dev / Password123!`

## Local run with Docker
From [F:\prgm_workspace\splitwise codex](/F:/prgm_workspace/splitwise%20codex):

```powershell
docker compose up --build
```

Open:
- Frontend: [http://localhost:5173](http://localhost:5173)
- Swagger: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

If you change code later:

```powershell
docker compose down
docker compose up --build
```

## How friends can use it with you
If you deploy it publicly, your friends can:
1. Open the frontend URL.
2. Create an account or log in.
3. Open your invite link.
4. Join the same group.
5. Add expenses and settlements against the same shared PostgreSQL database.

The app is already multi-user in the normal web-app sense because the backend is stateless and all users read and write the same database.

## Public deployment
A basic Render deployment config is included in [render.yaml](/F:/prgm_workspace/splitwise%20codex/render.yaml).

### Render setup
1. Push this repo to GitHub.
2. Create a new Render Blueprint deployment.
3. Point Render at your repo and use `render.yaml`.
4. Let Render create:
   - PostgreSQL database
   - backend web service
   - frontend static site
5. After deploy completes, open the frontend URL.
6. Sign up, create a group, copy the invite link from the group page, and send it to your friends.

### Important Render note
The values in [render.yaml](/F:/prgm_workspace/splitwise%20codex/render.yaml) use placeholder Render URLs. After your services are created, update these if Render gives you different domains:
- `APP_CORS_ALLOWED_ORIGIN`
- `APP_FRONTEND_URL`
- `VITE_API_URL`

## Invite flow
- Group owners can copy an invite link from the group page.
- Friends can open `/invite/{inviteCode}`.
- If they are not signed in, they can sign up or log in and then join automatically.
- If they are already signed in, they can join directly.

## Core API endpoints
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/dashboard`
- `GET /api/v1/groups`
- `POST /api/v1/groups`
- `GET /api/v1/groups/{groupId}`
- `GET /api/v1/groups/invites/{inviteCode}`
- `POST /api/v1/groups/invites/{inviteCode}/accept`
- `POST /api/v1/expenses`
- `POST /api/v1/expenses/settlements`
- `GET /api/v1/activity`
- `GET /api/v1/analytics/summary`
- `GET /api/v1/notifications`
- `GET /api/v1/users/me`
- `PUT /api/v1/users/me`

## Current scope
This is intentionally simple and believable. It does not include email delivery, refresh tokens, websockets, or payment integrations yet, but the product loop for real shared usage is in place.
