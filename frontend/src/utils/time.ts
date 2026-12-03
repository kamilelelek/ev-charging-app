export const UK_TIME_ZONE = 'Europe/London';

const RELATIVE_DAY_LABELS = ['Today', 'Tomorrow', 'Day after tomorrow'];

const calendarDateFormat = new Intl.DateTimeFormat('en-GB', {
  weekday: 'short',
  day: 'numeric',
  month: 'short',
  timeZone: 'UTC',
});

export function formatCalendarDate(isoDate: string): string {
  return calendarDateFormat.format(new Date(`${isoDate}T00:00:00Z`));
}

export function relativeDayLabel(index: number): string {
  return RELATIVE_DAY_LABELS[index] ?? '';
}
