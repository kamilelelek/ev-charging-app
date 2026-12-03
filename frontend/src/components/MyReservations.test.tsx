import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import type { Charger, Reservation } from '../api/types';
import { MyReservations } from './MyReservations';

const chargers: Charger[] = [
  {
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
  },
];

const reservations: Reservation[] = [
  { id: 1, chargerId: 1, start: '2026-12-03T08:00:00Z', end: '2026-12-03T10:00:00Z', status: 'ACTIVE' },
  { id: 2, chargerId: 1, start: '2026-12-04T12:00:00Z', end: '2026-12-04T14:00:00Z', status: 'ACTIVE' },
  { id: 3, chargerId: 1, start: '2026-12-05T12:00:00Z', end: '2026-12-05T13:00:00Z', status: 'CANCELLED' },
];

describe('MyReservations', () => {
  beforeEach(() => {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date('2026-12-03T12:00:00Z'));
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('offers cancelling only for active reservations that have not started yet', () => {
    // when
    render(<MyReservations reservations={reservations} chargers={chargers} cancellingId={null} onCancel={vi.fn()} onAddToCalendar={vi.fn()} />);

    // then
    expect(screen.getAllByRole('button', { name: 'Cancel' })).toHaveLength(1);
    expect(screen.getAllByRole('button', { name: 'Add to calendar' })).toHaveLength(1);
    expect(screen.getByText('Started or finished')).toBeInTheDocument();
    expect(screen.getByText('Upcoming')).toBeInTheDocument();
    expect(screen.getByText('Cancelled')).toBeInTheDocument();
  });

  it('cancels the selected reservation', async () => {
    // given
    const onCancel = vi.fn();
    render(<MyReservations reservations={reservations} chargers={chargers} cancellingId={null} onCancel={onCancel} onAddToCalendar={vi.fn()} />);

    // when
    await userEvent.click(screen.getByRole('button', { name: 'Cancel' }));

    // then
    expect(onCancel).toHaveBeenCalledWith(2);
  });

  it('shows reservation times in UK time with the charger name', () => {
    // when
    render(<MyReservations reservations={[reservations[1]]} chargers={chargers} cancellingId={null} onCancel={vi.fn()} onAddToCalendar={vi.fn()} />);

    // then
    expect(screen.getByText("London King's Cross")).toBeInTheDocument();
    expect(screen.getByText('Fri 4 Dec, 12:00 – Fri 4 Dec, 14:00')).toBeInTheDocument();
  });

  it('exports the selected reservation to a calendar', async () => {
    // given
    const onAddToCalendar = vi.fn();
    render(
      <MyReservations
        reservations={reservations}
        chargers={chargers}
        cancellingId={null}
        onCancel={vi.fn()}
        onAddToCalendar={onAddToCalendar}
      />,
    );

    // when
    await userEvent.click(screen.getByRole('button', { name: 'Add to calendar' }));

    // then
    expect(onAddToCalendar).toHaveBeenCalledWith(reservations[1]);
  });
});
