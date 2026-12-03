import { useChargers } from './hooks/useChargers';

function App() {
  const { chargers, loading, error } = useChargers();

  return (
    <main>
      <h1>EV Charging</h1>
      {loading && <p>Loading chargers…</p>}
      {error && <p role="alert">{error}</p>}
      <ul>
        {chargers.map((charger) => (
          <li key={charger.id}>
            {charger.name}, {charger.city} ({charger.powerKw} kW {charger.currentType})
          </li>
        ))}
      </ul>
    </main>
  );
}

export default App;
