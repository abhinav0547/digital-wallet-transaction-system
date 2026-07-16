# Pushing Digital Wallet & Transaction Management System to GitHub

## 1. Unzip the project
```bash
unzip digital-wallet-transaction-system.zip -d ~/projects/digital-wallet-transaction-system
cd ~/projects/digital-wallet-transaction-system
```

## 2. Verify it runs locally (do this before pushing)
```bash
# Terminal 1
cd backend
mvn spring-boot:run

# Terminal 2
cd frontend
npm install
npm run dev
```
Open `http://localhost:5176`, log in as `demo@vertexhire.dev` / `Demo123!`,
post a transaction, confirm the cache MISS → HIT behavior on Refresh, then
log out and log in as `admin@vertexhire.dev` / `Admin123!` to confirm the
admin panel appears.

## 3. Create the GitHub repository
1. Go to [github.com/new](https://github.com/new)
2. Repository name: `digital-wallet-transaction-system`
3. Description: `Secure digital wallet platform (Spring Boot + React) with OAuth2-style JWT auth, RBAC, AES-256 field encryption, and a visible caching speedup on transaction retrieval.`
4. Visibility: **Public**
5. Do **NOT** check "Add a README" or "Add .gitignore"
6. Click **Create repository** — keep the page open for the remote URL

## 4. Push the code
```bash
git init
git add .
git commit -m "Initial commit: Digital Wallet and Transaction Management System"
git branch -M main
git remote add origin https://github.com/<your-username>/digital-wallet-transaction-system.git
git push -u origin main
```
Password prompt → use a GitHub personal access token (Settings → Developer
settings → Personal access tokens → Generate new (classic) → scope `repo`),
or `gh auth login` with the GitHub CLI.

**Before you push:** the demo secrets in `application.yml` are placeholder
values meant only for local runs (the README says this explicitly, and
`deploy/production-notes.md` covers what to do differently in production) —
they're fine to commit as-is for a portfolio repo, but don't reuse these
exact strings for anything real.

## 5. Confirm
Refresh the repo page — you should see `backend/`, `frontend/`, `deploy/`,
`docker-compose.yml`, and the README rendering on the repo home page.

## 6. Polish the repo page
- **About** (gear icon) → same description + topics: `spring-boot`,
  `spring-security`, `react`, `jwt`, `oauth2`, `rbac`, `aes-encryption`,
  `caching`, `java`, `fintech`.
- **Pin it** alongside the other three — this completes the set.
- This project's most interview-relevant demo moment is the cache MISS →
  HIT flip on the transaction list — worth highlighting specifically if you
  add a screenshot or GIF.

## 7. Link it from your resume / LinkedIn
```
https://github.com/<your-username>/digital-wallet-transaction-system
```

## 8. Making future changes
```bash
git add .
git commit -m "Describe what changed"
git push
```

---

**All four projects are now built.** Your GitHub profile should have:
1. `enterprise-rag-knowledge-assistant`
2. `agentic-incident-resolution-platform`
3. `cloud-native-payment-processing-platform`
4. `digital-wallet-transaction-system`

Pin all four on your profile page so they're the first thing a recruiter or
interviewer sees. If any of them fail to compile locally, send me the exact
error and I'll fix it — I couldn't run `mvn` myself in this environment, so
that step is worth doing for all four before you rely on them in an
interview.
