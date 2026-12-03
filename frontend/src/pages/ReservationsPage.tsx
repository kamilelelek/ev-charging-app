import { ErrorMessage, Loader } from '../components/StatusMessage';
import { useChargers } from '../hooks/useChargers';

export function ReservationsPage() {
  const { data: chargers, loading, error, reload } = useChargers();

  return (
    <section className="page">
      <h1 className="page__title">Reservations</h1>
      <p className="page__lead">Book a charger and manage your reservations.</p>
      {loading && <Loader label="Loading chargers…" />}
      {error && <ErrorMessage message={error} onRetry={reload} />}
      <ul>
        {chargers?.map((charger) => (
          <li key={charger.id}>
            {charger.name}, {charger.city} ({charger.powerKw} kW {charger.currentType})
          </li>
        ))}
      </ul>
    </section>
  );
}
