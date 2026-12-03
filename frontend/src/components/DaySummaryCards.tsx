import type { DailyMix } from '../api/types';
import { formatPercent } from '../utils/energy';
import { formatCalendarDate, relativeDayLabel } from '../utils/time';

interface DaySummaryCardsProps {
  days: DailyMix[];
  cleanestDate: string | null;
}

export function DaySummaryCards({ days, cleanestDate }: DaySummaryCardsProps) {
  return (
    <ul className="day-cards">
      {days.map((day, index) => {
        const cleanest = day.date === cleanestDate;
        return (
          <li key={day.date} className={cleanest ? 'day-card day-card--cleanest' : 'day-card'}>
            <span className="day-card__label">{relativeDayLabel(index)}</span>
            <span className="day-card__date">{formatCalendarDate(day.date)}</span>
            <span className="day-card__value">{formatPercent(day.cleanEnergyPercentage)}</span>
            <span className="day-card__caption">clean energy</span>
            {cleanest && <span className="day-card__flag">Cleanest day</span>}
          </li>
        );
      })}
    </ul>
  );
}
