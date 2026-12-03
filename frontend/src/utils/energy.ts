import type { DailyMix } from '../api/types';

export const CLEAN_FUELS = ['wind', 'hydro', 'nuclear', 'biomass', 'solar'];
const OTHER_FUELS = ['other', 'imports', 'gas', 'coal'];

export const FUEL_ORDER = [...CLEAN_FUELS, ...OTHER_FUELS];

export const FUEL_COLORS: Record<string, string> = {
  wind: '#0f5c38',
  hydro: '#1b7a4c',
  nuclear: '#3d9467',
  biomass: '#74b48b',
  solar: '#b4d9bf',
  imports: '#c4c9c6',
  gas: '#8e9592',
  coal: '#4d5350',
  other: '#dfe2e0',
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
