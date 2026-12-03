import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import type { DailyMix } from '../api/types';
import { FUEL_COLORS, FUEL_ORDER, formatPercent, fuelLabel } from '../utils/energy';
import { relativeDayLabel } from '../utils/time';

interface EnergyMixChartProps {
  days: DailyMix[];
}

type ChartRow = Record<string, string | number>;

function toChartRows(days: DailyMix[]): ChartRow[] {
  return days.map((day, index) => {
    const row: ChartRow = { day: relativeDayLabel(index) };
    for (const share of day.averageFuelMix) {
      row[share.fuel] = share.percentage;
    }
    return row;
  });
}

function presentFuels(days: DailyMix[]): string[] {
  const fuels = new Set(days.flatMap((day) => day.averageFuelMix.map((share) => share.fuel)));
  const known = FUEL_ORDER.filter((fuel) => fuels.has(fuel));
  const unknown = [...fuels].filter((fuel) => !FUEL_ORDER.includes(fuel));
  return [...known, ...unknown];
}

export function EnergyMixChart({ days }: EnergyMixChartProps) {
  const rows = toChartRows(days);
  const fuels = presentFuels(days);

  return (
    <div className="chart">
      <ResponsiveContainer width="100%" height={260}>
        <BarChart data={rows} layout="vertical" margin={{ top: 8, right: 16, bottom: 8, left: 8 }}>
          <CartesianGrid horizontal={false} strokeOpacity={0.3} />
          <XAxis type="number" domain={[0, 100]} ticks={[0, 25, 50, 75, 100]} unit="%" />
          <YAxis type="category" dataKey="day" width={120} />
          <Tooltip formatter={(value, name) => [formatPercent(Number(value)), fuelLabel(String(name))]} />
          <Legend itemSorter={null} formatter={(value) => fuelLabel(String(value))} />
          {fuels.map((fuel) => (
            <Bar key={fuel} dataKey={fuel} stackId="mix" fill={FUEL_COLORS[fuel] ?? '#a0a0a0'} />
          ))}
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}
