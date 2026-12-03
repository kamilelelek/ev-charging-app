interface ErrorMessageProps {
  message: string;
  onRetry?: () => void;
}

export function ErrorMessage({ message, onRetry }: ErrorMessageProps) {
  return (
    <div className="status status--error" role="alert">
      <span>{message}</span>
      {onRetry && (
        <button type="button" className="button button--secondary" onClick={onRetry}>
          Try again
        </button>
      )}
    </div>
  );
}

interface LoaderProps {
  label: string;
}

export function Loader({ label }: LoaderProps) {
  return (
    <div className="status" role="status">
      {label}
    </div>
  );
}
