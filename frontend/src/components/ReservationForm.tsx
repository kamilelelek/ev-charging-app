import type { FormEvent } from 'react';
import { formatHour, lastBookableUkDay, todayInUk, type UkSlot } from '../utils/time';
import { HoursPicker } from './HoursPicker';

const HOURS_OF_DAY = Array.from({ length: 24 }, (_, hour) => hour);

interface ReservationFormProps {
  slot: UkSlot;
  hours: number;
  onSlotChange: (slot: UkSlot) => void;
  onHoursChange: (hours: number) => void;
  onSubmit: () => void;
  submitting: boolean;
  disabled: boolean;
}

export function ReservationForm({
  slot,
  hours,
  onSlotChange,
  onHoursChange,
  onSubmit,
  submitting,
  disabled,
}: ReservationFormProps) {
  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit();
  };

  return (
    <form className="reservation-form" onSubmit={handleSubmit}>
      <div className="reservation-form__row">
        <label className="field">
          <span className="field__label">Date</span>
          <input
            className="field__input"
            type="date"
            required
            min={todayInUk()}
            max={lastBookableUkDay()}
            value={slot.date}
            onChange={(event) => onSlotChange({ ...slot, date: event.target.value })}
          />
        </label>
        <label className="field">
          <span className="field__label">Start (UK time)</span>
          <select
            className="field__input"
            value={slot.hour}
            onChange={(event) => onSlotChange({ ...slot, hour: Number(event.target.value) })}
          >
            {HOURS_OF_DAY.map((hour) => (
              <option key={hour} value={hour}>
                {formatHour(hour)}
              </option>
            ))}
          </select>
        </label>
      </div>
      <HoursPicker name="reservation-hours" legend="Duration" value={hours} onChange={onHoursChange} />
      <button type="submit" className="button" disabled={disabled || submitting}>
        {submitting ? 'Booking…' : 'Book charger'}
      </button>
    </form>
  );
}
