import { AlertCircle, LoaderCircle } from "lucide-react";

export function LoadingState({ label = "Loading your data…" }) {
  return <div className="loading-state" role="status"><LoaderCircle className="spinner" size={20} />{label}</div>;
}

export function ErrorState({ message, onRetry }) {
  return (
    <div className="error-state" role="alert">
      <AlertCircle size={19} />
      <div><strong>Something needs attention</strong><p>{message}</p></div>
      {onRetry && <button className="text-button" onClick={onRetry}>Try again</button>}
    </div>
  );
}

export function EmptyState({ title, message }) {
  return <div className="empty-state"><div className="empty-state-art">✳</div><strong>{title}</strong><p>{message}</p></div>;
}
