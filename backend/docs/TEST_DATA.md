# Test Data Guide

This project now includes scenario seed data via:

- `com.solo.config.DataInitializer`
- `com.solo.config.ScenarioDataInitializer`

Both are idempotent and will auto-run on backend startup.

## Test Accounts

All accounts below are auto-created.

- `admin.qa@solo.local` / `admin123456` (admin)
- `student.owner@solo.local` / `12345678` (student, club owner)
- `student.admin@solo.local` / `12345678` (student, club admin)
- `student.member@solo.local` / `12345678` (student, member)
- `student.banned@solo.local` / `12345678` (student, banned)
- `org.enterprise@solo.local` / `12345678` (organization)
- `org.government@solo.local` / `12345678` (organization)
- `org.foundation@solo.local` / `12345678` (organization)

## Covered Scenarios

- Club certification: `pending`, `approved`, `rejected`
- Club member roles: `owner`, `admin`, `member`
- Activity states with registrations: `registered`, `cancelled`
- Recruitment audit: `pending`, `approved`, `rejected`
- Recruitment lifecycle: `open`, `published`, `closed`
- Recruitment applications: `submitted`, `pending`, `accepted`, `rejected`, `withdrawn`
- Knowledge articles: `draft`, `pending`, `approved`, `rejected`
- Conversations and messages with read/unread mix
- Notifications with read/unread mix
- Reports with `pending` and `processed`
- Ranking history snapshots with multiple periods
- Tag and tag-relation data with usage counts

## Quick Validation Paths

- Student side:
  - clubs list/detail, join/leave
  - activities list/detail, register/cancel
  - knowledge list/detail
  - recruitments list/apply
  - messages and unread count
- Organization side:
  - my recruitments
  - application list and review
- Admin side:
  - pending club certifications
  - pending recruitment audits
  - pending reports and process actions
  - user ban/unban
