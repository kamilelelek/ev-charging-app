import { useCallback, useState } from 'react';
import { cancelReservation, getMyReservations } from '../api/reservations';
import type { Reservation } from '../api/types';
import { cancelReservationErrorMessage } from '../utils/reservationErrors';
import { useAsyncData, type AsyncData } from './useAsyncData';

export interface UseMyReservations extends AsyncData<Reservation[]> {
  cancel: (id: number) => Promise<boolean>;
  cancellingId: number | null;
  cancelError: string | null;
}

export function useMyReservations(): UseMyReservations {
  const reservations = useAsyncData(getMyReservations);
  const { reload } = reservations;
  const [cancellingId, setCancellingId] = useState<number | null>(null);
  const [cancelError, setCancelError] = useState<string | null>(null);

  const cancel = useCallback(
    async (id: number) => {
      setCancellingId(id);
      setCancelError(null);
      try {
        await cancelReservation(id);
        reload();
        return true;
      } catch (error) {
        setCancelError(cancelReservationErrorMessage(error));
        return false;
      } finally {
        setCancellingId(null);
      }
    },
    [reload],
  );

  return { ...reservations, cancel, cancellingId, cancelError };
}
