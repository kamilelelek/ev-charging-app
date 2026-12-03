import { describe, expect, it } from 'vitest';
import { formatUkDateTime, nextFullHourUkSlot, ukSlotToUtcIso, utcToUkSlot } from './time';

describe('UK time conversion', () => {
  it.each([
    { slot: { date: '2026-12-04', hour: 10 }, expected: '2026-12-04T10:00:00Z', season: 'winter (GMT)' },
    { slot: { date: '2026-07-01', hour: 10 }, expected: '2026-07-01T09:00:00Z', season: 'summer (BST)' },
    { slot: { date: '2026-07-02', hour: 0 }, expected: '2026-07-01T23:00:00Z', season: 'UK midnight in summer' },
  ])('converts a UK slot to UTC in $season', ({ slot, expected }) => {
    // when
    const utc = ukSlotToUtcIso(slot);

    // then
    expect(utc).toBe(expected);
  });

  it('maps a UTC instant to the UK date when it is already the next day in the UK', () => {
    // given
    const instant = new Date('2026-07-01T23:30:00Z');

    // when
    const slot = utcToUkSlot(instant);

    // then
    expect(slot).toEqual({ date: '2026-07-02', hour: 0 });
  });

  it('suggests the next full UK hour as the default start', () => {
    // given
    const now = new Date('2026-12-03T19:20:00Z');

    // when
    const slot = nextFullHourUkSlot(now);

    // then
    expect(slot).toEqual({ date: '2026-12-03', hour: 20 });
  });

  it('formats instants in UK time regardless of the browser time zone', () => {
    // when
    const formatted = formatUkDateTime('2026-07-01T09:00:00Z');

    // then
    expect(formatted).toContain('10:00');
  });
});
