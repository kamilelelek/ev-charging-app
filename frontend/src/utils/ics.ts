import type { Charger, Reservation } from '../api/types';

const LINE_BREAK = '\r\n';

function toIcsDateTime(isoInstant: string): string {
  return new Date(isoInstant).toISOString().replace(/[-:]/g, '').replace(/\.\d{3}/, '');
}

function escapeText(value: string): string {
  return value
    .replace(/\\/g, '\\\\')
    .replace(/;/g, '\\;')
    .replace(/,/g, '\\,')
    .replace(/\r?\n/g, '\\n');
}

export function buildReservationIcs(reservation: Reservation, charger: Charger | undefined, now: Date = new Date()): string {
  const chargerName = charger?.name ?? `Charger ${reservation.chargerId}`;
  const location = charger ? `${charger.name}, ${charger.city}` : chargerName;
  const details = charger ? `${charger.powerKw} kW ${charger.currentType}, ${charger.connectorType}` : '';

  return [
    'BEGIN:VCALENDAR',
    'VERSION:2.0',
    'PRODID:-//EV Charging//Reservations//EN',
    'CALSCALE:GREGORIAN',
    'METHOD:PUBLISH',
    'BEGIN:VEVENT',
    `UID:reservation-${reservation.id}@ev-charging`,
    `DTSTAMP:${toIcsDateTime(now.toISOString())}`,
    `DTSTART:${toIcsDateTime(reservation.start)}`,
    `DTEND:${toIcsDateTime(reservation.end)}`,
    `SUMMARY:${escapeText(`EV charging at ${chargerName}`)}`,
    `LOCATION:${escapeText(location)}`,
    `DESCRIPTION:${escapeText(`Reservation #${reservation.id}. ${details}`.trim())}`,
    'END:VEVENT',
    'END:VCALENDAR',
    '',
  ].join(LINE_BREAK);
}

export function reservationIcsFileName(reservation: Reservation): string {
  return `ev-charging-reservation-${reservation.id}.ics`;
}
