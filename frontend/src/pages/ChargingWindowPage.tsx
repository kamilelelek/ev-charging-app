import { useState, type FormEvent } from 'react';
import { ChargingWindowResult } from '../components/ChargingWindowResult';
import { HoursPicker } from '../components/HoursPicker';
import { ErrorMessage, Loader } from '../components/StatusMessage';
import { useChargingWindow } from '../hooks/useChargingWindow';

const DEFAULT_HOURS = 3;

export function ChargingWindowPage() {
  const [hours, setHours] = useState(DEFAULT_HOURS);
  const { result, loading, error, find } = useChargingWindow();

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    find(hours);
  };

  return (
    <section className="page">
      <h1 className="page__title">Best charging window</h1>
      <p className="page__lead">Find the cleanest time to charge your car in the next two days.</p>

      <form className="card form" onSubmit={handleSubmit}>
        <HoursPicker name="charging-hours" legend="How long do you need to charge?" value={hours} onChange={setHours} />
        <button type="submit" className="button" disabled={loading}>
          {loading ? 'Searching…' : 'Find the best time'}
        </button>
      </form>

      {loading && <Loader label="Looking for the cleanest window…" />}
      {error && <ErrorMessage message={error} onRetry={() => find(hours)} />}
      {result && <ChargingWindowResult chargingWindow={result} />}
    </section>
  );
}
