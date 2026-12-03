import type { ChargingWindow } from '../api/types';
import { formatPercent } from '../utils/energy';
import { formatUkDateTime, hoursBetween } from '../utils/time';

interface ChargingWindowResultProps {
  chargingWindow: ChargingWindow;
}

export function ChargingWindowResult({ chargingWindow }: ChargingWindowResultProps) {
  const hours = hoursBetween(chargingWindow.start, chargingWindow.end);

  return (
    <div className="card result" aria-live="polite">
      <h2 className="card__title">Cleanest {hours}-hour window</h2>
      <dl className="result__grid">
        <div>
          <dt>Start</dt>
          <dd>{formatUkDateTime(chargingWindow.start)}</dd>
        </div>
        <div>
          <dt>End</dt>
          <dd>{formatUkDateTime(chargingWindow.end)}</dd>
        </div>
        <div>
          <dt>Clean energy</dt>
          <dd className="result__highlight">{formatPercent(chargingWindow.cleanEnergyPercentage)}</dd>
        </div>
      </dl>
      <p className="note">Times are shown in UK time (Europe/London).</p>
    </div>
  );
}
