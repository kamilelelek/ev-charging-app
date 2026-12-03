import { describe, expect, it } from 'vitest';
import type { DailyMix } from '../api/types';
import { findCleanestDay } from './energy';

function day(date: string, cleanEnergyPercentage: number): DailyMix {
  return { date, averageFuelMix: [], cleanEnergyPercentage };
}

describe('findCleanestDay', () => {
  it('picks the day with the highest share of clean energy', () => {
    // given
    const days = [day('2026-12-03', 35.8), day('2026-12-04', 52.0), day('2026-12-05', 42.8)];

    // when
    const cleanest = findCleanestDay(days);

    // then
    expect(cleanest?.date).toBe('2026-12-04');
  });

  it('returns null when there is no data', () => {
    // when
    const cleanest = findCleanestDay([]);

    // then
    expect(cleanest).toBeNull();
  });
});
