export type Region = 'ENGLAND' | 'SCOTLAND' | 'WALES';
export type ConnectorType = 'TYPE_2' | 'CCS' | 'CHADEMO';
export type CurrentType = 'AC' | 'DC';
export type ChargerAccess = 'PUBLIC' | 'PRIVATE';
export type ReservationStatus = 'ACTIVE' | 'CANCELLED';

export interface Charger {
  id: number;
  name: string;
  city: string;
  region: Region;
  latitude: number;
  longitude: number;
  connectorType: ConnectorType;
  currentType: CurrentType;
  powerKw: number;
  access: ChargerAccess;
}

export interface FuelShare {
  fuel: string;
  percentage: number;
}

export interface DailyMix {
  date: string;
  averageFuelMix: FuelShare[];
  cleanEnergyPercentage: number;
}

export interface ChargingWindow {
  start: string;
  end: string;
  cleanEnergyPercentage: number;
}

export interface Reservation {
  id: number;
  chargerId: number;
  start: string;
  end: string;
  status: ReservationStatus;
}

export interface CreateReservationRequest {
  chargerId: number;
  start: string;
  hours: number;
}

export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
}
