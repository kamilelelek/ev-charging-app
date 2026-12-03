import { ApiError } from '../api/client';
import { toErrorMessage } from '../hooks/useAsyncData';
import { MAX_DAYS_AHEAD } from './time';

export const TOO_FAR_AHEAD_MESSAGE = `You can book a charger at most ${MAX_DAYS_AHEAD} days ahead. Choose an earlier date.`;

export function createReservationErrorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    const detail = error.message.toLowerCase();
    if (error.status === 409 && detail.includes('private')) {
      return 'This charger is private and cannot be booked.';
    }
    if (error.status === 409) {
      return 'This charger is already booked at the selected time. Choose another time or another charger.';
    }
    if (error.status === 400 && detail.includes('too far ahead')) {
      return TOO_FAR_AHEAD_MESSAGE;
    }
    if (error.status === 400 && detail.includes('past')) {
      return 'The selected start time is in the past. Choose a time in the future.';
    }
    if (error.status === 404) {
      return 'The selected charger no longer exists. Refresh the page and choose another one.';
    }
  }
  return toErrorMessage(error);
}

export function cancelReservationErrorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    const detail = error.message.toLowerCase();
    if (error.status === 409 && detail.includes('already cancelled')) {
      return 'This reservation has already been cancelled.';
    }
    if (error.status === 409) {
      return 'This reservation has already started and can no longer be cancelled.';
    }
    if (error.status === 404) {
      return 'This reservation could not be found.';
    }
  }
  return toErrorMessage(error);
}
