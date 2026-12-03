import type { Charger, Reservation } from '../api/types';
import { formatUkDateTime, isInFuture } from '../utils/time';

interface MyReservationsProps {
  reservations: Reservation[];
  chargers: Charger[];
  cancellingId: number | null;
  onCancel: (id: number) => void;
  onAddToCalendar: (reservation: Reservation) => void;
}

type ReservationState = 'upcoming' | 'past' | 'cancelled';

function reservationState(reservation: Reservation): ReservationState {
  if (reservation.status === 'CANCELLED') {
    return 'cancelled';
  }
  return isInFuture(reservation.start) ? 'upcoming' : 'past';
}

const STATE_LABELS: Record<ReservationState, string> = {
  upcoming: 'Upcoming',
  past: 'Started or finished',
  cancelled: 'Cancelled',
};

export function MyReservations({
  reservations,
  chargers,
  cancellingId,
  onCancel,
  onAddToCalendar,
}: MyReservationsProps) {
  if (reservations.length === 0) {
    return <p className="note">You have no reservations yet.</p>;
  }

  const chargerNames = new Map(chargers.map((charger) => [charger.id, charger.name]));

  return (
    <ul className="reservation-list">
      {reservations.map((reservation) => {
        const state = reservationState(reservation);
        return (
          <li key={reservation.id} className={`reservation-item reservation-item--${state}`}>
            <div className="reservation-item__info">
              <span className="reservation-item__charger">
                {chargerNames.get(reservation.chargerId) ?? `Charger ${reservation.chargerId}`}
              </span>
              <span className="reservation-item__time">
                {formatUkDateTime(reservation.start)} – {formatUkDateTime(reservation.end)}
              </span>
              <span className={`status-pill status-pill--${state}`}>{STATE_LABELS[state]}</span>
            </div>
            {state === 'upcoming' && (
              <div className="reservation-item__actions">
                <button
                  type="button"
                  className="button button--secondary"
                  onClick={() => onAddToCalendar(reservation)}
                >
                  Add to calendar
                </button>
                <button
                  type="button"
                  className="button button--secondary button--danger"
                  disabled={cancellingId === reservation.id}
                  onClick={() => onCancel(reservation.id)}
                >
                  {cancellingId === reservation.id ? 'Cancelling…' : 'Cancel'}
                </button>
              </div>
            )}
          </li>
        );
      })}
    </ul>
  );
}
