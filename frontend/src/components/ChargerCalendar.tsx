import type { DatesSetArg, EventInput } from '@fullcalendar/core';
import interactionPlugin, { type DateClickArg } from '@fullcalendar/interaction';
import luxonPlugin from '@fullcalendar/luxon3';
import enGbLocale from '@fullcalendar/core/locales/en-gb';
import FullCalendar from '@fullcalendar/react';
import timeGridPlugin from '@fullcalendar/timegrid';
import type { Reservation } from '../api/types';
import { UK_TIME_ZONE, lastBookableUkDay, nextIsoDate, todayInUk } from '../utils/time';

interface ChargerCalendarProps {
  reservations: Reservation[];
  ownReservationIds: Set<number>;
  onRangeChange: (from: string, to: string) => void;
  onSlotClick: (start: Date) => void;
}

function toEvents(reservations: Reservation[], ownReservationIds: Set<number>): EventInput[] {
  return reservations.map((reservation) => {
    const own = ownReservationIds.has(reservation.id);
    return {
      id: String(reservation.id),
      start: reservation.start,
      end: reservation.end,
      title: own ? 'Your booking' : 'Booked',
      classNames: [own ? 'calendar-event--own' : 'calendar-event--busy'],
    };
  });
}

export function ChargerCalendar({ reservations, ownReservationIds, onRangeChange, onSlotClick }: ChargerCalendarProps) {
  const handleDatesSet = (arg: DatesSetArg) => {
    onRangeChange(arg.start.toISOString(), arg.end.toISOString());
  };

  const handleDateClick = (arg: DateClickArg) => {
    if (arg.date.getTime() > Date.now()) {
      onSlotClick(arg.date);
    }
  };

  return (
    <div className="calendar">
      <FullCalendar
        plugins={[timeGridPlugin, interactionPlugin, luxonPlugin]}
        initialView="timeGridWeek"
        locale={enGbLocale}
        timeZone={UK_TIME_ZONE}
        validRange={{ start: todayInUk(), end: nextIsoDate(lastBookableUkDay()) }}
        firstDay={1}
        allDaySlot={false}
        slotDuration="01:00:00"
        slotLabelFormat={{ hour: '2-digit', minute: '2-digit', hour12: false }}
        eventTimeFormat={{ hour: '2-digit', minute: '2-digit', hour12: false }}
        dayHeaderFormat={{ weekday: 'short', day: 'numeric', month: 'numeric' }}
        headerToolbar={{ left: 'prev,next today', center: 'title', right: '' }}
        nowIndicator
        height="auto"
        scrollTime="06:00:00"
        events={toEvents(reservations, ownReservationIds)}
        datesSet={handleDatesSet}
        dateClick={handleDateClick}
      />
    </div>
  );
}
