import { describe, expect, it } from 'vitest';
import { ApiError } from '../api/client';
import { cancelReservationErrorMessage, createReservationErrorMessage } from './reservationErrors';

describe('createReservationErrorMessage', () => {
  it.each([
    {
      error: new ApiError(409, 'Charger 1 is already reserved between 2030-01-01T10:00:00Z and 2030-01-01T12:00:00Z'),
      expected: 'already booked at the selected time',
    },
    { error: new ApiError(409, 'Charger 4 is private and cannot be reserved'), expected: 'private' },
    { error: new ApiError(400, 'Reservation start 2020-01-01T10:00:00Z is in the past'), expected: 'in the past' },
    {
      error: new ApiError(400, 'Reservation start 2030-01-09T00:00:00Z is too far ahead, the latest bookable day is 2030-01-08'),
      expected: 'at most 7 days ahead',
    },
    { error: new ApiError(400, 'hours: must be less than or equal to 6'), expected: 'hours: must be less than or equal to 6' },
    { error: new Error('boom'), expected: 'Something went wrong' },
  ])('explains "$error.message" to the user', ({ error, expected }) => {
    // when
    const message = createReservationErrorMessage(error);

    // then
    expect(message).toContain(expected);
  });
});

describe('cancelReservationErrorMessage', () => {
  it.each([
    { error: new ApiError(409, 'Reservation 3 is already cancelled'), expected: 'already been cancelled' },
    { error: new ApiError(409, 'Reservation 3 started at 2030-01-01T10:00:00Z'), expected: 'already started' },
    { error: new ApiError(404, 'Reservation 3 not found'), expected: 'could not be found' },
  ])('explains "$error.message" to the user', ({ error, expected }) => {
    // when
    const message = cancelReservationErrorMessage(error);

    // then
    expect(message).toContain(expected);
  });
});
