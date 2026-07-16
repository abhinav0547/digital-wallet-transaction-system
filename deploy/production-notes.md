# Production Security Notes

This demo hardcodes two secrets in `application.yml` so the project runs with
zero setup: the JWT signing secret and the AES encryption key. That is
**only acceptable for a local demo.** Before this touches real user data:

## 1. Move both secrets to AWS Secrets Manager

```yaml
wallet:
  jwt:
    secret: ${JWT_SIGNING_SECRET}   # injected via ECS task definition secrets
  encryption:
    aes-key-base64: ${WALLET_AES_KEY}
```

Reference them from Secrets Manager the same way
`deploy/ecs-task-definition.json` in the RAG Knowledge Assistant project
does — as `secrets` entries on the container definition, never as plain
`environment` variables and never committed to a config file.

## 2. Use AWS KMS for the encryption key, not a static AES key

The demo's `EncryptionService` uses a single static AES-256 key for
simplicity. In production, encrypt the data key itself with a KMS Customer
Master Key (envelope encryption), and rotate the data key on a schedule.
This also gives you centralized audit logging of every decrypt operation via
CloudTrail — important for anything handling account numbers.

## 3. Replace the in-memory repositories

`UserRepository`, `WalletRepository`, and `TransactionRepository` are
`ConcurrentHashMap`-backed for this demo — data doesn't survive a restart.
Swap for Spring Data JPA over Postgres/RDS; none of the service-layer code
changes, since everything only depends on the repository interfaces'
method signatures.

## 4. Rate-limit the auth endpoints

`/api/auth/login` and `/api/auth/register` are public by necessity — add
rate limiting (e.g., API Gateway throttling, or a Bucket4j-based filter) to
protect against credential-stuffing and account-enumeration attacks.

## 5. Add refresh tokens

The demo issues a single 60-minute access token. Production systems
typically pair a short-lived access token (5-15 min) with a longer-lived,
revocable refresh token stored server-side, so a compromised access token
has a much smaller blast-radius window.
