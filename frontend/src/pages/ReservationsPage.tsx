import { useMemo, useState } from 'react';
import type { Reservation } from '../api/types';
import { ChargerCalendar } from '../components/ChargerCalendar';
import { ChargerPicker } from '../components/ChargerPicker';
import { MyReservations } from '../components/MyReservations';
import { ReservationForm } from '../components/ReservationForm';
import { ErrorMessage, Loader } from '../components/StatusMessage';
import { useChargerReservations } from '../hooks/useChargerReservations';
import { useChargers } from '../hooks/useChargers';
import { useCreateReservation } from '../hooks/useCreateReservation';
import { useMyReservations } from '../hooks/useMyReservations';
import { downloadTextFile } from '../utils/download';
import { buildReservationIcs, reservationIcsFileName } from '../utils/ics';
import { TOO_FAR_AHEAD_MESSAGE } from '../utils/reservationErrors';
import {
  MAX_DAYS_AHEAD,
  formatUkDateTime,
  isInFuture,
  lastBookableUkDay,
  nextFullHourUkSlot,
  ukSlotToUtcIso,
  utcToUkSlot,
  type UkSlot,
} from '../utils/time';

const DEFAULT_HOURS = 2;

interface CalendarRange {
  from: string;
  to: string;
}

export function ReservationsPage() {
  const chargers = useChargers();
  const myReservations = useMyReservations();
  const { create, submitting, error: createError, clearError } = useCreateReservation();

  const [selectedChargerId, setSelectedChargerId] = useState<number | null>(null);
  const [slot, setSlot] = useState<UkSlot>(() => nextFullHourUkSlot());
  const [hours, setHours] = useState(DEFAULT_HOURS);
  const [range, setRange] = useState<CalendarRange | null>(null);
  const [formError, setFormError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);

  const bookableChargers = (chargers.data ?? []).filter((charger) => charger.access === 'PUBLIC');
  const chargerId = selectedChargerId ?? bookableChargers[0]?.id ?? null;

  const calendar = useChargerReservations(chargerId, range?.from ?? null, range?.to ?? null);

  const ownReservationIds = useMemo(
    () => new Set((myReservations.data ?? []).map((reservation) => reservation.id)),
    [myReservations.data],
  );

  const resetMessages = () => {
    setFormError(null);
    setSuccessMessage(null);
    clearError();
  };

  const handleSlotChange = (next: UkSlot) => {
    resetMessages();
    setSlot(next);
  };

  const handleSubmit = async () => {
    resetMessages();
    if (chargerId === null) {
      setFormError('Choose a charger first.');
      return;
    }
    const start = ukSlotToUtcIso(slot);
    if (!isInFuture(start)) {
      setFormError('The selected start time is in the past. Choose a time in the future.');
      return;
    }
    if (slot.date > lastBookableUkDay()) {
      setFormError(TOO_FAR_AHEAD_MESSAGE);
      return;
    }
    const reservation = await create({ chargerId, start, hours });
    if (reservation) {
      setSuccessMessage(
        `Booked from ${formatUkDateTime(reservation.start)} to ${formatUkDateTime(reservation.end)} (UK time).`,
      );
      calendar.reload();
      myReservations.reload();
    }
  };

  const handleCancel = async (id: number) => {
    resetMessages();
    if (await myReservations.cancel(id)) {
      calendar.reload();
    }
  };

  const handleAddToCalendar = (reservation: Reservation) => {
    const charger = chargers.data?.find((item) => item.id === reservation.chargerId);
    downloadTextFile(
      reservationIcsFileName(reservation),
      buildReservationIcs(reservation, charger),
      'text/calendar;charset=utf-8',
    );
  };

  const submitError = formError ?? createError;

  return (
    <section className="page">
      <h1 className="page__title">Reservations</h1>
      <p className="page__lead">
        Book a charger up to {MAX_DAYS_AHEAD} days ahead and manage your reservations. All times are in UK time.
      </p>

      {chargers.loading && <Loader label="Loading chargers…" />}
      {chargers.error && <ErrorMessage message={chargers.error} onRetry={chargers.reload} />}

      {chargers.data && (
        <div className="reservations-layout">
          <div className="card reservations-layout__form">
            <h2 className="card__title">New reservation</h2>
            <ChargerPicker
              chargers={chargers.data}
              selectedId={chargerId}
              onSelect={(id) => {
                resetMessages();
                setSelectedChargerId(id);
              }}
            />
            <ReservationForm
              slot={slot}
              hours={hours}
              onSlotChange={handleSlotChange}
              onHoursChange={(value) => {
                resetMessages();
                setHours(value);
              }}
              onSubmit={handleSubmit}
              submitting={submitting}
              disabled={chargerId === null}
            />
            {submitError && <ErrorMessage message={submitError} />}
            {successMessage && (
              <div className="status status--success" role="status">
                {successMessage}
              </div>
            )}
          </div>

          <div className="card reservations-layout__calendar">
            <h2 className="card__title">Availability</h2>
            <p className="note note--top">Click a free hour to use it as the start time.</p>
            {calendar.error && <ErrorMessage message={calendar.error} onRetry={calendar.reload} />}
            <ChargerCalendar
              reservations={calendar.data ?? []}
              ownReservationIds={ownReservationIds}
              onRangeChange={(from, to) => setRange({ from, to })}
              onSlotClick={(start) => handleSlotChange(utcToUkSlot(start))}
            />
          </div>

          <div className="card reservations-layout__list">
            <h2 className="card__title">My reservations</h2>
            {myReservations.loading && <Loader label="Loading your reservations…" />}
            {myReservations.error && <ErrorMessage message={myReservations.error} onRetry={myReservations.reload} />}
            {myReservations.cancelError && <ErrorMessage message={myReservations.cancelError} />}
            {myReservations.data && (
              <MyReservations
                reservations={myReservations.data}
                chargers={chargers.data}
                cancellingId={myReservations.cancellingId}
                onCancel={handleCancel}
                onAddToCalendar={handleAddToCalendar}
              />
            )}
          </div>
        </div>
      )}
    </section>
  );
}
