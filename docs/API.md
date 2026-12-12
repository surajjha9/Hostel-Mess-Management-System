# Hostel-Mess REST API

Base URL: `http://localhost:8080` (or your deployed URL). Interactive docs: **`/swagger-ui.html`**.

All `/api/**` endpoints except login, register, health and meta need the header
`Authorization: Bearer <token>` (token comes from login). Errors always look like
`{"status":400,"error":"Bad Request","message":"...","timestamp":"..."}`.

| Method | Endpoint | Role | Purpose |
|---|---|---|---|
| GET | `/api/health` | public | Health check |
| GET | `/api/meta` | public | Server date, timezone, booking rules |
| POST | `/api/auth/login` | public | `{username, password}` → `{token, expiresIn, user}` |
| POST | `/api/auth/register` | public | Student sign-up `{name, username, password, roomNumber, email?}` |
| GET | `/api/auth/me` | any | Current user |
| PUT | `/api/profile` | any | Update `{name, email, roomNumber}` |
| PUT | `/api/profile/password` | any | `{currentPassword, newPassword}` |
| GET | `/api/menus?date=` | any | Menu of a day |
| GET | `/api/menus/week?start=` | any | 7-day menu |
| PUT | `/api/menus` | kitchen, admin | `{date, mealType, items}` create/update |
| GET | `/api/student/day?date=` | student | Menu + my response + status + rating for a day |
| POST | `/api/orders` | student | `{date, mealType, response: ORDER/SKIP}` (one per meal, changeable until locked) |
| GET | `/api/student/history?days=30` | student | My history |
| POST | `/api/feedback` | student | `{date, mealType, rating 1-5, comment?}` for a meal I ordered |
| GET | `/api/kitchen/summary?date=` | kitchen, admin | Head count per meal |
| GET | `/api/kitchen/orders?date=&mealType=&status=` | kitchen, admin | Order list |
| PATCH | `/api/kitchen/orders/{id}/status` | kitchen, admin | `{status: PENDING/COOKING/READY/SERVED}` |
| PATCH | `/api/kitchen/orders/bulk-status` | kitchen, admin | `{date, mealType, status}` for all orders of a meal |
| GET | `/api/kitchen/orders/export?date=` | kitchen, admin | CSV download |
| GET | `/api/kitchen/feedback?date=` | kitchen, admin | Ratings & comments |
| GET | `/api/notices` | any | Latest notices |
| POST | `/api/notices` | kitchen, admin | `{title, message, important}` |
| DELETE | `/api/notices/{id}` | kitchen, admin | Delete notice |
| GET | `/api/admin/users?role=` | admin | List users |
| POST | `/api/admin/users` | admin | Create user of any role |
| PATCH | `/api/admin/users/{id}/active` | admin | `{active: true/false}` |
| PUT | `/api/admin/users/{id}/password` | admin | `{newPassword}` |
| GET | `/api/admin/reports?days=7` | admin | Totals, skip rate, ratings, daily chart data |

## Business rules
* One response per student per meal per day (database unique key) — pressing the same button twice never creates a duplicate.
* A student can switch Order ⇄ Skip until the kitchen marks the order **Cooking** (or until the cutoff time, if `MEAL_CUTOFF_ENABLED=true`).
* Past dates are read-only; planning is allowed up to `BOOKING_DAYS_AHEAD` (default 6) days ahead.
* Ratings are allowed only for meals the student ordered, on or after that day.
* Accounts can be deactivated by the admin; a deactivated user's token stops working immediately.
