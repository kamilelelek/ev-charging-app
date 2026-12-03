import { useCallback } from 'react';
import { getChargerReservations } from '../api/reservations';
import type { Reservation } from '../api/types';
import { useAsyncData, type AsyncData } from './useAsyncData';

export function useChargerReservations(
  chargerId: number | null,
  from: string | null,
  to: string | null,
): AsyncData<Reservation[]> {
  const fetcher = useCallback(
    () => (chargerId !== null && from && to ? getChargerReservations(chargerId, from, to) : Promise.resolve([])),
    [chargerId, from, to],
  );
  return useAsyncData(fetcher);
}
