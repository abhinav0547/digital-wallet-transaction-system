# Digital Wallet & Transaction Management System

A secure digital wallet platform: user onboarding, OAuth2-style JWT
authentication, role-based access control, AES-256 field encryption, and a
caching layer with a **visible** before/after speedup on transaction
retrieval — not just a claimed number.

Built with **Spring Boot**, **Spring Security**, and **React**. Runs fully
locally with zero external services — demo accounts (one USER, one ADMIN)
are seeded automatically on startup.

## What's real here, not simulated

Unlike the async/orchestration pieces in the other three projects in this
portfolio, almost everything in this one *is* the real mechanism, just
pointed at in-memory storage instead of a managed database:

- **JWT auth is real** — tokens are genuinely HMAC-SHA256 signed and
  verified (`JwtService`), not a mock. Tamper with a token and it's rejected.
- **Encryption is real** — account numbers are actually encrypted with
  AES-256-GCM (`EncryptionService`) before being stored, and only decrypted
  transiently for display (and then masked).
- **RBAC is real** — `@PreAuthorize("hasRole('ADMIN')")` on
  `AdminController` actually rejects a valid-but-wrong-role token with 403.
- **Caching is real** — `@Cacheable`/`@CacheEvict` via Spring's caching
  abstraction, with a simulated DB latency so the hit/miss timing difference
  is visible in the API response and the UI, not just asserted in a README.

The only things that are mocked are the data stores (in-memory instead of
Postgres) and the DB latency (simulated, so the caching win is demonstrable
without provisioning a real slow query).

## Architecture

```
                    ┌────────────────────────┐
  React (Vite)  ───▶│  Spring Boot API        │
  Auth + Dashboard   │  (Spring Security       │
                       │   filter chain)          │
                       └──────────┬───────────────┘
                                  │
                    JwtAuthenticationFilter
                (validates Bearer token, sets
                 SecurityContext + ROLE_ authority)
                                  │
              ┌───────────────────┼────────────────────┐
              ▼                   ▼                    ▼
       AuthController      WalletController      AdminController
       (public)            (any authenticated    (@PreAuthorize
                             user)                 ADMIN only)
              │                   │                    │
              ▼                   ▼                    ▼
        AuthService         WalletService          AdminService
        (bcrypt hashing,    (balance mgmt,
         JWT issuance)       running ledger)
                                  │
                                  ▼
                       TransactionQueryService
                    (@Cacheable - the perf layer)
```

## Project structure

```
digital-wallet/
├── backend/                             Spring Boot 3 / Java 17 / Spring Security
│   └── src/main/java/com/vertexhire/wallet/
│       ├── security/                    JwtService, JwtAuthenticationFilter, EncryptionService
│       ├── model/                       User, Wallet, WalletTransaction, DTOs
│       ├── repository/                  In-memory User/Wallet/TransactionRepository
│       ├── service/                     AuthService, WalletService, TransactionQueryService, AdminService
│       ├── controller/                  /api/auth, /api/wallet, /api/admin, /api/health
│       └── config/                      SecurityConfig, CacheConfig, DemoDataSeeder
├── frontend/                            React 18 + Vite
│   └── src/components/                  AuthForm, WalletCard, TransactionForm, TransactionList, AdminPanel
├── deploy/
│   └── production-notes.md              Secrets Manager / KMS / JPA migration guidance
├── docker-compose.yml
└── README.md
```

## Running locally — zero setup

**Backend:**
```bash
cd backend
mvn spring-boot:run
```
Starts on `http://localhost:8083`. On startup it seeds two accounts (logged
to the console too):
- **USER:** `demo@vertexhire.dev` / `Demo123!` (starting balance: $1,250.00)
- **ADMIN:** `admin@vertexhire.dev` / `Admin123!`

**Frontend** (new terminal):
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5176`.

**Things to try:**
1. Log in as the demo USER, post a deposit or withdrawal, watch the running
   balance update.
2. Look at the transaction list header after posting — it shows **CACHE
   MISS** with a ~250ms query time. Click **Refresh** again without posting
   anything new — it flips to **CACHE HIT** in a few milliseconds.
3. Log out, log in as the ADMIN account — you'll see an extra "Admin: All
   Users" panel the USER account never sees.
4. Open browser dev tools, manually edit the stored JWT in localStorage by
   one character, and refresh — every authenticated call fails, because the
   signature no longer validates.

## Running with Docker Compose
```bash
docker compose up --build
```
Backend on `:8083`, frontend on `:5176`.

## API reference

| Method | Endpoint                   | Auth required | Description                        |
|--------|------------------------------|:---:|-------------------------------------|
| POST   | `/api/auth/register`        | No  | Create account + wallet, returns JWT |
| POST   | `/api/auth/login`           | No  | Returns JWT                          |
| GET    | `/api/wallet`                | Yes | Balance + masked account number      |
| GET    | `/api/wallet/transactions`   | Yes | History (cached) + hit/miss timing   |
| POST   | `/api/wallet/transactions`   | Yes | Post a CREDIT or DEBIT               |
| GET    | `/api/admin/users`           | Yes (ADMIN) | All users + balances          |

Example:
```bash
TOKEN=$(curl -s -X POST http://localhost:8083/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@vertexhire.dev","password":"Demo123!"}' | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)

curl http://localhost:8083/api/wallet -H "Authorization: Bearer $TOKEN"
```

## How this maps to the resume bullets

- *"Developed a secure digital wallet platform enabling user onboarding,
  payment history, transaction tracking, and balance management"* →
  `AuthService.register()` + `WalletService`.
- *"Built REST APIs and React dashboards supporting real-time transaction
  visibility"* → `WalletController` + `TransactionList.jsx`.
- *"Implemented OAuth2 authentication, role-based access controls, and
  encryption mechanisms aligned with financial security standards"* →
  `JwtService` / `JwtAuthenticationFilter` (OAuth2-style bearer tokens),
  `@PreAuthorize` on `AdminController` (RBAC), `EncryptionService`
  (AES-256-GCM).
- *"Optimized database queries and caching strategies improving transaction
  retrieval performance by 40%"* → `TransactionQueryService`'s
  `@Cacheable`/`@CacheEvict`, with the hit/miss timing surfaced live in
  `TransactionList.jsx`.

## Extending toward production

See `deploy/production-notes.md` for the full list — the short version:
move both secrets to AWS Secrets Manager / KMS, swap the in-memory
repositories for Spring Data JPA over RDS, add refresh tokens, and rate-limit
the auth endpoints.

## License

MIT — see [LICENSE](LICENSE).
