export default function WalletCard({ summary }) {
  return (
    <div className="panel">
      <h2>Wallet Balance</h2>
      <div className="balance-row">
        <div>
          <span className="balance-amount">{Number(summary.balance).toFixed(2)}</span>
          <span className="balance-currency">{summary.currency}</span>
        </div>
      </div>
      <div className="account-number">Account: {summary.maskedAccountNumber} (encrypted at rest, AES-256-GCM)</div>
    </div>
  );
}
