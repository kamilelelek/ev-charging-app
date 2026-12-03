import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { lastBookableUkDay, todayInUk } from '../utils/time';
import { ReservationForm } from './ReservationForm';

function renderForm(overrides: Partial<Parameters<typeof ReservationForm>[0]> = {}) {
  const props = {
    slot: { date: todayInUk(), hour: 10 },
    hours: 2,
    onSlotChange: vi.fn(),
    onHoursChange: vi.fn(),
    onSubmit: vi.fn(),
    submitting: false,
    disabled: false,
    ...overrides,
  };
  render(<ReservationForm {...props} />);
  return props;
}

describe('ReservationForm', () => {
  it('submits without reloading the page', async () => {
    // given
    const props = renderForm();
    const submitEvent = vi.fn((event: SubmitEvent) => event.defaultPrevented);
    document.addEventListener('submit', submitEvent);

    // when
    await userEvent.click(screen.getByRole('button', { name: 'Book charger' }));

    // then
    expect(props.onSubmit).toHaveBeenCalledOnce();
    expect(submitEvent).toHaveReturnedWith(true);
    document.removeEventListener('submit', submitEvent);
  });

  it('changes the start hour and the duration', async () => {
    // given
    const props = renderForm();

    // when
    await userEvent.selectOptions(screen.getByLabelText('Start (UK time)'), '14');
    await userEvent.click(screen.getByLabelText('4 h'));

    // then
    expect(props.onSlotChange).toHaveBeenCalledWith({ date: todayInUk(), hour: 14 });
    expect(props.onHoursChange).toHaveBeenCalledWith(4);
  });

  it('blocks a second submit while the reservation is being saved', () => {
    // when
    renderForm({ submitting: true });

    // then
    expect(screen.getByRole('button', { name: 'Booking…' })).toBeDisabled();
  });

  it('lets the user pick only dates from today up to the last bookable day', () => {
    // when
    renderForm();

    // then
    const dateInput = screen.getByLabelText('Date');
    expect(dateInput).toHaveAttribute('min', todayInUk());
    expect(dateInput).toHaveAttribute('max', lastBookableUkDay());
  });
});
