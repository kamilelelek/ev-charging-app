import { getChargers } from '../api/chargers';
import type { Charger } from '../api/types';
import { useAsyncData, type AsyncData } from './useAsyncData';

export function useChargers(): AsyncData<Charger[]> {
  return useAsyncData(getChargers);
}
