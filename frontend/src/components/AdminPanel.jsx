import { useEffect, useState } from "react";
import { getAdminUsers } from "../api.js";

export default function AdminPanel() {
  const [users, setUsers] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    getAdminUsers().then(setUsers).catch((err) => setError(err.message));
  }, []);

  return (
    <div className="panel">
      <h2>Admin: All Users (ADMIN role required)</h2>
      {error && <p style={{ color: "#b3261e", fontSize: 13 }}>{error}</p>}
      {users && (
        <table className="admin-table">
          <thead>
            <tr>
              <th>User ID</th>
              <th>Email</th>
              <th>Name</th>
              <th>Role</th>
              <th>Balance</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.userId}>
                <td>{u.userId}</td>
                <td>{u.email}</td>
                <td>{u.fullName}</td>
                <td>{u.role}</td>
                <td>{Number(u.walletBalance).toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <p style={{ fontSize: 11.5, color: "#6b7688", marginTop: 10, marginBottom: 0 }}>
        This panel only renders successfully for an ADMIN-role token — the backend
        rejects it with 403 for a regular USER token, enforced by @PreAuthorize
        before this data is ever computed.
      </p>
    </div>
  );
}
