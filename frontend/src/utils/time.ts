import { DateTime } from 'luxon';

export const UK_TIME_ZONE = 'Europe/London';
export const MAX_DAYS_AHEAD = 7;

const calendarDateFormat = new Intl.DateTimeFormat('en-GB', {
  weekday: 'short',
  day: 'numeric',
  month: 'short',
  timeZone: 'UTC',
});

export function formatCalendarDate(isoDate: string): string {
  return calendarDateFormat.format(new Date(`${isoDate}T00:00:00Z`));
}

const ukDateTimeFormat = new Intl.DateTimeFormat('en-GB', {
  weekday: 'short',
  day: 'numeric',
  month: 'short',
  hour: '2-digit',
  minute: '2-digit',
  timeZone: UK_TIME_ZONE,
});

export function formatUkDateTime(isoInstant: string): string {
  return ukDateTimeFormat.format(new Date(isoInstant));
}

export function hoursBetween(startIso: string, endIso: string): number {
  return (new Date(endIso).getTime() - new Date(startIso).getTime()) / 3_600_000;
}

export interface UkSlot {
  date: string;
  hour: number;
}

export function ukSlotToUtcIso({ date, hour }: UkSlot): string {
  return DateTime.fromISO(date, { zone: UK_TIME_ZONE }).set({ hour }).toUTC().toISO({ suppressMilliseconds: true })!;
}

export function utcToUkSlot(instant: Date): UkSlot {
  const ukTime = DateTime.fromJSDate(instant, { zone: UK_TIME_ZONE });
  return { date: ukTime.toISODate()!, hour: ukTime.hour };
}

export function nextFullHourUkSlot(now: Date = new Date()): UkSlot {
  return utcToUkSlot(DateTime.fromJSDate(now).plus({ hours: 1 }).startOf('hour').toJSDate());
}

export function todayInUk(now: Date = new Date()): string {
  return utcToUkSlot(now).date;
}

export function isInFuture(isoInstant: string, now: Date = new Date()): boolean {
  return new Date(isoInstant).getTime() > now.getTime();
}

export function formatHour(hour: number): string {
  return `${String(hour).padStart(2, '0')}:00`;
}

export function lastBookableUkDay(now: Date = new Date()): string {
  return DateTime.fromJSDate(now, { zone: UK_TIME_ZONE }).plus({ days: MAX_DAYS_AHEAD }).toISODate()!;
}

export function nextIsoDate(isoDate: string): string {
  return DateTime.fromISO(isoDate, { zone: 'UTC' }).plus({ days: 1 }).toISODate()!;
}
