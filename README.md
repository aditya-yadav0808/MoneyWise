# MoneyWise

React (Vite) frontend, Spring Boot backend, DynamoDB.

## Run locally
    docker compose up --build                 # DynamoDB Local :8000 + API :8080
    cd Frontend/money-manager
    npm install && npm run dev                # http://localhost:5173

Demo: user@demo.com / User@123, admin@demo.com / Admin@123
The local database is in memory, so restarting it clears the data.

Without Docker for the backend: start DynamoDB Local, set JWT_SECRET, DYNAMODB_ENDPOINT=http://localhost:8000,
DYNAMODB_CREATE_TABLE=true, SEED_DEMO=true, then run `./mvnw spring-boot:run` (JDK 25).

## API (all under /api, Bearer token except auth and config)
| Endpoint | Purpose |
|---|---|
| POST /auth/register, /auth/login | returns token and user |
| GET /config, /bootstrap | settings; all data for the signed-in user |
| PATCH /me, POST /me/password, PUT /me/notifications | profile |
| POST, PUT, DELETE /transactions, /budgets, /savings-goals, /recurring-transactions | records (role user) |
| POST, PUT, DELETE /categories | admin: global, user: own (delete is user only) |
| PATCH /admin/users/{id}, PUT /admin/config | admin |

## DynamoDB single-table design (keys pk, sk)
| pk | sk |
|---|---|
| USER#id | PROFILE, TX#id, BUD#id, CAT#id, GOAL#id, REC#id |
| EMAIL#email | LOCK (unique email) |
| GLOBAL | CAT#id, CONFIG, AUDIT#time#id |

## AWS
`cd infra && terraform init && terraform apply`, attach the IAM policy to the server role, and set
JWT_SECRET, AWS_REGION, CORS_ORIGINS. Leave DYNAMODB_ENDPOINT, DYNAMODB_CREATE_TABLE and SEED_DEMO unset.
Serve over HTTPS.

## Not included
Forgot password sends no email. Admin screens use table scans, fine for small data.
Tokens stay valid until expiry (deactivated users are still blocked). No login rate limiting.
