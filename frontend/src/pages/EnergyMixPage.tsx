import { DaySummaryCards } from '../components/DaySummaryCards';
import { EnergyMixChart } from '../components/EnergyMixChart';
import { ErrorMessage, Loader } from '../components/StatusMessage';
import { useEnergyMix } from '../hooks/useEnergyMix';
import { CLEAN_FUELS, findCleanestDay, fuelLabel } from '../utils/energy';

export function EnergyMixPage() {
  const { data: days, loading, error, reload } = useEnergyMix();
  const cleanestDay = days ? findCleanestDay(days) : null;

  return (
    <section className="page">
      <h1 className="page__title">UK energy mix</h1>
      <p className="page__lead">How green is the electricity in Great Britain today, tomorrow and the day after.</p>

      {loading && <Loader label="Loading the energy mix…" />}
      {error && <ErrorMessage message={error} onRetry={reload} />}

      {days && days.length > 0 && (
        <>
          <DaySummaryCards days={days} cleanestDate={cleanestDay?.date ?? null} />
          <div className="card">
            <h2 className="card__title">Average generation mix per day</h2>
            <EnergyMixChart days={days} />
            <p className="note">
              Clean energy: {CLEAN_FUELS.map(fuelLabel).join(', ')}. Values are averages of half-hourly
              intervals for each UK day. The forecast for the last day may cover only part of the day.
            </p>
          </div>
        </>
      )}

      {days && days.length === 0 && <p className="note">No energy mix data is available right now.</p>}
    </section>
  );
}
