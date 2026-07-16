import { useState } from "react";
import { login, register, saveToken } from "../api.js";

export default function AuthForm({ onAuthenticated }) {
  const [mode, setMode] = useState("login");
  const [email, setEmail] = useState("demo@vertexhire.dev");
  const [password, setPassword] = useState("Demo123!");
  const [fullName, setFullName] = useState("");
  const [currency, setCurrency] = useState("USD");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      const response = mode === "login"
        ? await login({ email, password })
        : await register({ email, password, fullName, currency });
      saveToken(response.accessToken);
      onAuthenticated(response.role);
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="auth-shell">
      <div className="panel">
        <h2>{mode === "login" ? "Log in" : "Create an account"}</h2>

        <div className="auth-tabs">
          <div className={`auth-tab ${mode === "login" ? "active" : ""}`} onClick={() => setMode("login")}>Log In</div>
          <div className={`auth-tab ${mode === "register" ? "active" : ""}`} onClick={() => setMode("register")}>Register</div>
        </div>

        <form onSubmit={handleSubmit}>
          {mode === "register" && (
            <div className="field">
              <label>Full name</label>
              <input type="text" value={fullName} onChange={(e) => setFullName(e.target.value)} required />
            </div>
          )}
          <div className="field">
            <label>Email</label>
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </div>
          <div className="field">
            <label>Password</label>
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={8} />
          </div>
          {mode === "register" && (
            <div className="field">
              <label>Currency</label>
              <input type="text" maxLength={3} value={currency} onChange={(e) => setCurrency(e.target.value.toUpperCase())} required />
            </div>
          )}

          {error && <p style={{ color: "#b3261e", fontSize: 13 }}>{error}</p>}

          <button type="submit" disabled={submitting} style={{ width: "100%", marginTop: 6 }}>
            {submitting ? "Please wait..." : mode === "login" ? "Log In" : "Create Account"}
          </button>
        </form>

        <div className="demo-hint">
          Demo accounts (seeded on startup):<br />
          USER: demo@vertexhire.dev / Demo123!<br />
          ADMIN: admin@vertexhire.dev / Admin123!
        </div>
      </div>
    </div>
  );
}
