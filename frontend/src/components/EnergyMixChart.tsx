import { Bar, BarChart, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import type { DailyMix } from '../api/types';
import { FUEL_COLORS, FUEL_ORDER, formatPercent, fuelLabel } from '../utils/energy';
import { formatCalendarDate } from '../utils/time';

interface EnergyMixChartProps {
  days: DailyMix[];
}

type ChartRow = Record<string, string | number>;

const AXIS_COLOR = '#63696b';
const LINE_COLOR = '#e3e6e4';

function toChartRows(days: DailyMix[]): ChartRow[] {
  return days.map((day) => {
    const row: ChartRow = { day: formatCalendarDate(day.date) };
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
      <ResponsiveContainer width="100%" height={230}>
        <BarChart data={rows} layout="vertical" barSize={28} margin={{ top: 4, right: 8, bottom: 4, left: 0 }}>
          <XAxis
            type="number"
            domain={[0, 100]}
            ticks={[0, 25, 50, 75, 100]}
            unit="%"
            tick={{ fill: AXIS_COLOR }}
            axisLine={{ stroke: LINE_COLOR }}
            tickLine={false}
          />
          <YAxis
            type="category"
            dataKey="day"
            width={90}
            tick={{ fill: '#15191a' }}
            axisLine={false}
            tickLine={false}
          />
          <Tooltip
            cursor={{ fill: '#f7f8f7' }}
            itemSorter={(item) => FUEL_ORDER.indexOf(String(item.dataKey))}
            itemStyle={{ color: '#15191a', padding: 0 }}
            formatter={(value, name) => [formatPercent(Number(value)), fuelLabel(String(name))]}
            contentStyle={{ border: `1px solid ${LINE_COLOR}`, borderRadius: 6, boxShadow: 'none', fontSize: 13 }}
          />
          <Legend
            itemSorter={null}
            iconType="square"
            iconSize={10}
            formatter={(value) => <span style={{ color: '#15191a' }}>{fuelLabel(String(value))}</span>}
          />
          {fuels.map((fuel) => (
            <Bar key={fuel} dataKey={fuel} stackId="mix" fill={FUEL_COLORS[fuel] ?? '#c4c9c6'} stroke="#ffffff" strokeWidth={1} />
          ))}
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}
