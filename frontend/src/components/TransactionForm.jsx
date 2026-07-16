import { useState } from "react";
import { postTransaction } from "../api.js";

export default function TransactionForm({ onPosted }) {
  const [type, setType] = useState("CREDIT");
  const [amount, setAmount] = useState("50.00");
  const [description, setDescription] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      await postTransaction({ type, amount: parseFloat(amount), description: description || `${type} transaction` });
      setDescription("");
      onPosted();
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="panel">
      <h2>New Transaction</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-row">
          <div className="field">
            <label>Type</label>
            <select value={type} onChange={(e) => setType(e.target.value)}>
              <option value="CREDIT">Deposit (credit)</option>
              <option value="DEBIT">Withdraw (debit)</option>
            </select>
          </div>
          <div className="field">
            <label>Amount</label>
            <input type="number" step="0.01" min="0.01" value={amount} onChange={(e) => setAmount(e.target.value)} required />
          </div>
          <div className="field" style={{ flex: 2 }}>
            <label>Description (optional)</label>
            <input type="text" value={description} onChange={(e) => setDescription(e.target.value)} placeholder="e.g. Paycheck deposit" />
          </div>
          <button type="submit" disabled={submitting}>{submitting ? "Posting..." : "Post"}</button>
        </div>
        {error && <p style={{ color: "#b3261e", fontSize: 13, marginTop: 8 }}>{error}</p>}
      </form>
    </div>
  );
}
