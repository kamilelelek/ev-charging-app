import { describe, expect, it } from 'vitest';
import type { Charger, Reservation } from '../api/types';
import { buildReservationIcs, reservationIcsFileName } from './ics';

const reservation: Reservation = {
  id: 42,
  chargerId: 1,
  start: '2026-07-04T09:00:00Z',
  end: '2026-07-04T11:00:00Z',
  status: 'ACTIVE',
};

const charger: Charger = {
  id: 1,
  name: "London King's Cross",
  city: 'London',
  region: 'ENGLAND',
  latitude: 51.53,
  longitude: -0.12,
  connectorType: 'TYPE_2',
  currentType: 'AC',
  powerKw: 22,
  access: 'PUBLIC',
};

describe('buildReservationIcs', () => {
  it('describes the reservation as a calendar event in UTC', () => {
    // when
    const ics = buildReservationIcs(reservation, charger, new Date('2026-07-01T12:00:00Z'));

    // then
    const lines = ics.split('\r\n');
    expect(lines[0]).toBe('BEGIN:VCALENDAR');
    expect(lines).toContain('UID:reservation-42@ev-charging');
    expect(lines).toContain('DTSTAMP:20260701T120000Z');
    expect(lines).toContain('DTSTART:20260704T090000Z');
    expect(lines).toContain('DTEND:20260704T110000Z');
    expect(lines).toContain("SUMMARY:EV charging at London King's Cross");
    expect(lines.at(-2)).toBe('END:VCALENDAR');
  });

  it('escapes characters that have a special meaning in calendar files', () => {
    // given
    const chargerWithSpecialName = { ...charger, name: 'Bay 1; Level\\2' };

    // when
    const ics = buildReservationIcs(reservation, chargerWithSpecialName);

    // then
    expect(ics).toContain('LOCATION:Bay 1\\; Level\\\\2\\, London');
    expect(ics).toContain('DESCRIPTION:Reservation #42. 22 kW AC\\, TYPE_2');
  });

  it('still produces an event when the charger details are unknown', () => {
    // when
    const ics = buildReservationIcs(reservation, undefined);

    // then
    expect(ics).toContain('SUMMARY:EV charging at Charger 1');
  });

  it('names the file after the reservation', () => {
    // when
    const fileName = reservationIcsFileName(reservation);

    // then
    expect(fileName).toBe('ev-charging-reservation-42.ics');
  });
});
