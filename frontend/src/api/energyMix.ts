import { request } from './client';
import type { ChargingWindow, DailyMix } from './types';

export function getEnergyMix(): Promise<DailyMix[]> {
  return request<DailyMix[]>('/api/energy-mix');
}

export function getChargingWindow(hours: number): Promise<ChargingWindow> {
  const params = new URLSearchParams({ hours: String(hours) });
  return request<ChargingWindow>(`/api/charging-window?${params}`);
}
