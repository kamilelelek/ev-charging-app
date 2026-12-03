import { getEnergyMix } from '../api/energyMix';
import type { DailyMix } from '../api/types';
import { useAsyncData, type AsyncData } from './useAsyncData';

export function useEnergyMix(): AsyncData<DailyMix[]> {
  return useAsyncData(getEnergyMix);
}
