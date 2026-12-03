import { request } from './client';
import type { Charger } from './types';

export function getChargers(): Promise<Charger[]> {
  return request<Charger[]>('/api/chargers');
}
