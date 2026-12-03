import { useChargers } from '../hooks/useChargers';

export function ReservationsPage() {
  const { chargers, loading, error } = useChargers();

  return (
    <section className="page">
      <h1 className="page__title">Reservations</h1>
      <p className="page__lead">Book a charger and manage your reservations.</p>
      {loading && <p>Loading chargers…</p>}
      {error && <p role="alert">{error}</p>}
      <ul>
        {chargers.map((charger) => (
          <li key={charger.id}>
            {charger.name}, {charger.city} ({charger.powerKw} kW {charger.currentType})
          </li>
        ))}
      </ul>
    </section>
  );
}
