import { useEffect, useState, useCallback } from "react";
import { clearToken, getToken, getWalletSummary, getTransactionHistory } from "./api.js";
import AuthForm from "./components/AuthForm.jsx";
import WalletCard from "./components/WalletCard.jsx";
import TransactionForm from "./components/TransactionForm.jsx";
import TransactionList from "./components/TransactionList.jsx";
import AdminPanel from "./components/AdminPanel.jsx";

export default function App() {
  const [role, setRole] = useState(() => (getToken() ? localStorage.getItem("wallet_role") : null));
  const [summary, setSummary] = useState(null);
  const [history, setHistory] = useState(null);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState(null);

  const loadAll = useCallback(async () => {
    setRefreshing(true);
    setError(null);
    try {
      const [summaryResponse, historyResponse] = await Promise.all([getWalletSummary(), getTransactionHistory()]);
      setSummary(summaryResponse);
      setHistory(historyResponse);
    } catch (err) {
      setError(err.message);
    } finally {
      setRefreshing(false);
    }
  }, []);

  useEffect(() => {
    if (role) loadAll();
  }, [role, loadAll]);

  function handleAuthenticated(newRole) {
    localStorage.setItem("wallet_role", newRole);
    setRole(newRole);
  }

  function handleLogout() {
    clearToken();
    localStorage.removeItem("wallet_role");
    setRole(null);
    setSummary(null);
    setHistory(null);
  }

  if (!role) {
    return (
      <div className="app-shell">
        <div className="app-header">
          <div>
            <h1>Digital Wallet &amp; Transaction Management</h1>
            <p>OAuth2-style JWT auth · role-based access control · AES-256 field encryption · cached retrieval</p>
          </div>
        </div>
        <AuthForm onAuthenticated={handleAuthenticated} />
      </div>
    );
  }

  return (
    <div className="app-shell">
      <div className="app-header">
        <div>
          <h1>Digital Wallet &amp; Transaction Management</h1>
          <p>OAuth2-style JWT auth · role-based access control · AES-256 field encryption · cached retrieval</p>
        </div>
        <div className="header-actions">
          <span className="role-pill">{role}</span>
          <button className="danger" onClick={handleLogout}>Log Out</button>
        </div>
      </div>

      {error && <div className="error-banner">{error}</div>}

      {summary && <WalletCard summary={summary} />}
      <TransactionForm onPosted={loadAll} />
      <TransactionList history={history} refreshing={refreshing} onRefresh={loadAll} />

      {role === "ADMIN" && <AdminPanel />}
    </div>
  );
}
