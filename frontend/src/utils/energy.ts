import type { DailyMix } from '../api/types';

export const CLEAN_FUELS = ['wind', 'solar', 'hydro', 'nuclear', 'biomass'];
const OTHER_FUELS = ['imports', 'gas', 'coal', 'other'];

export const FUEL_ORDER = [...CLEAN_FUELS, ...OTHER_FUELS];

export const FUEL_COLORS: Record<string, string> = {
  wind: '#2f9e6e',
  solar: '#e8b931',
  hydro: '#3a86c8',
  nuclear: '#8a63d2',
  biomass: '#7fae4f',
  imports: '#9aa7b3',
  gas: '#e07b39',
  coal: '#5a5a5a',
  other: '#c2c7cc',
};

export function isCleanFuel(fuel: string): boolean {
  return CLEAN_FUELS.includes(fuel);
}

export function fuelLabel(fuel: string): string {
  return fuel.charAt(0).toUpperCase() + fuel.slice(1);
}

export function formatPercent(value: number): string {
  return `${value.toFixed(1)}%`;
}

export function findCleanestDay(days: DailyMix[]): DailyMix | null {
  return days.reduce<DailyMix | null>(
    (best, day) => (best === null || day.cleanEnergyPercentage > best.cleanEnergyPercentage ? day : best),
    null,
  );
}
