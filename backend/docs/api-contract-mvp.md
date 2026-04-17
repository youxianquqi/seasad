# SOLO Backend MVP API Contract (v1)

Base URL: `/api`  
Auth Header: `Authorization: Bearer <token>`  
Response Envelope:

```json
{
  "code": 200,
  "message": "Success",
  "data": {}
}
```

OpenAPI file: `backend/docs/openapi-mvp.yaml`

## Auth

- `POST /auth/register`
  - Public
  - Body: `email`, `password`, `nickname`, `role(student|organization)`, `school?`, `orgType?`
  - Returns: `{ token, user }`
- `POST /auth/login`
  - Public
  - Body: `email`, `password`
  - Returns: `{ token, user }`
- `POST /auth/refresh`
  - Auth required
  - Returns: `{ token, user }`
- `POST /auth/logout`
  - Auth required (idempotent)
  - Returns: `null`

## User

- `GET /user/profile`
  - Auth required
  - Returns current user profile (password is always null)
- `PUT /user/profile`
  - Auth required
  - Body: partial updatable fields by role
  - Returns updated profile

## Clubs

- `GET /clubs`
  - Public
  - Query: `school?`, `keyword?`
- `GET /clubs/{id}`
  - Public
- `GET /clubs/search?keyword=...`
  - Public
- `POST /clubs`
  - `student` only
- `PUT /clubs/{id}`
  - `student` only
  - Club owner/admin only
- `POST /clubs/{id}/join`
  - `student` only
- `POST /clubs/{id}/leave`
  - `student` only
- `GET /clubs/my`
  - Auth required
- `GET /clubs/{id}/members`
  - Public
- `POST /clubs/{id}/members/{memberUserId}/role?role=admin|member`
  - `student` only
  - Club owner only
- `DELETE /clubs/{id}/members/{memberUserId}`
  - `student` only
  - Club owner/admin only

## Activities

- `GET /activities`
  - Public
  - Query: `clubId?`
- `GET /activities/{id}`
  - Public
- `POST /activities`
  - `student` only
  - Must be club owner or club admin
- `POST /activities/{id}/register`
  - `student` only
- `POST /activities/{id}/cancel`
  - `student` only

## Recruitments

- `GET /recruitments`
  - Public
  - Only returns `auditStatus=approved`
  - Query: `type?`
- `GET /recruitments/{id}`
  - Public
  - Only returns approved records; otherwise 404
- `POST /recruitments`
  - `organization` only
  - New records default to `auditStatus=pending`
- `POST /recruitments/{id}/apply`
  - `student` only
  - Recruitment must be approved and not expired

## Knowledge

- `GET /knowledge`
  - Public
  - Only returns `visibility=public`
  - Query: `clubId?`
- `GET /knowledge/{id}`
  - Public
  - Only public articles are visible
- `POST /knowledge`
  - `student` only
  - Must be a member of the target club
- `PUT /knowledge/{id}`
  - `student` only
  - Author only
- `DELETE /knowledge/{id}`
  - `student` only
  - Author only

## Messages

- `GET /messages/conversations`
  - Auth required
- `POST /messages/conversations/start`
  - Auth required
  - Body: `targetUserId`, `sceneType?`, `sceneId?`
- `GET /messages/{conversationId}`
  - Auth required, conversation participant only
- `POST /messages/{conversationId}/send`
  - Auth required, conversation participant only
  - Body: `content`

## Admin

- `GET /admin/recruitments/pending`
  - `admin` only
- `POST /admin/recruitments/{id}/audit?status=approved|rejected`
  - `admin` only
- `GET /admin/clubs/pending`
  - `admin` only
- `POST /admin/clubs/{id}/certification?status=approved|rejected`
  - `admin` only
- `GET /admin/users`
  - `admin` only
- `POST /admin/users/{id}/ban`
  - `admin` only
- `POST /admin/users/{id}/unban`
  - `admin` only

## Error Codes

- `400`: Validation or business rule failure
- `401`: Unauthorized (missing/invalid token)
- `403`: Forbidden (role/permission denied)
- `404`: Resource not found
- `500`: Internal server error
