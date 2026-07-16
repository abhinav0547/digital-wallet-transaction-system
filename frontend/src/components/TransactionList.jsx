export default function TransactionList({ history, refreshing, onRefresh }) {
  if (!history) return null;

  return (
    <div className="panel">
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 12 }}>
        <h2 style={{ margin: 0 }}>
          Transaction History
          <span className={`cache-badge cache-${history.servedFromCache ? "HIT" : "MISS"}`}>
            {history.servedFromCache ? "CACHE HIT" : "CACHE MISS"} · {history.queryTimeMs}ms
          </span>
        </h2>
        <button className="secondary" onClick={onRefresh} disabled={refreshing}>
          {refreshing ? "Loading..." : "Refresh"}
        </button>
      </div>

      {history.transactions.length === 0 ? (
        <div className="empty-state">No transactions yet — post one above.</div>
      ) : (
        <div className="txn-list">
          {history.transactions.map((t) => (
            <div className="txn-row" key={t.transactionId}>
              <span className={`txn-type txn-${t.type}`}>{t.type}</span>
              <span>{t.description}</span>
              <span className="txn-amount">{t.type === "DEBIT" ? "-" : "+"}{Number(t.amount).toFixed(2)}</span>
              <span className="txn-balance">bal: {Number(t.runningBalance).toFixed(2)}</span>
            </div>
          ))}
        </div>
      )}

      <p style={{ fontSize: 11.5, color: "#6b7688", marginTop: 10, marginBottom: 0 }}>
        First load after a new transaction is a cache MISS (simulated DB latency);
        hit Refresh again without posting anything new to see a cache HIT return
        almost instantly — that's the ~40% (and often far more) retrieval speedup
        from the caching layer.
      </p>
    </div>
  );
}
