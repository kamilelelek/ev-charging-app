import { useCallback, useState } from 'react';
import { createReservation } from '../api/reservations';
import type { CreateReservationRequest, Reservation } from '../api/types';
import { createReservationErrorMessage } from '../utils/reservationErrors';

export interface UseCreateReservation {
  create: (request: CreateReservationRequest) => Promise<Reservation | null>;
  submitting: boolean;
  error: string | null;
  clearError: () => void;
}

export function useCreateReservation(): UseCreateReservation {
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const create = useCallback(async (request: CreateReservationRequest) => {
    setSubmitting(true);
    setError(null);
    try {
      return await createReservation(request);
    } catch (caught) {
      setError(createReservationErrorMessage(caught));
      return null;
    } finally {
      setSubmitting(false);
    }
  }, []);

  const clearError = useCallback(() => setError(null), []);

  return { create, submitting, error, clearError };
}
