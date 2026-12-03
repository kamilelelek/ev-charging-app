import { request } from './client';
import { clientTokenHeader } from './clientToken';
import type { CreateReservationRequest, Reservation } from './types';

export function createReservation(body: CreateReservationRequest): Promise<Reservation> {
  return request<Reservation>('/api/reservations', {
    method: 'POST',
    body,
    headers: clientTokenHeader(),
  });
}

export function getChargerReservations(chargerId: number, from: string, to: string): Promise<Reservation[]> {
  const params = new URLSearchParams({ chargerId: String(chargerId), from, to });
  return request<Reservation[]>(`/api/reservations?${params}`);
}

export function getMyReservations(): Promise<Reservation[]> {
  return request<Reservation[]>('/api/reservations/mine', {
    headers: clientTokenHeader(),
  });
}

export function cancelReservation(id: number): Promise<Reservation> {
  return request<Reservation>(`/api/reservations/${id}/cancel`, {
    method: 'POST',
    headers: clientTokenHeader(),
  });
}
