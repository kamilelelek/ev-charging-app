import { useCallback, useRef, useState } from 'react';
import { getChargingWindow } from '../api/energyMix';
import type { ChargingWindow } from '../api/types';
import { toErrorMessage } from './useAsyncData';

interface ChargingWindowState {
  result: ChargingWindow | null;
  loading: boolean;
  error: string | null;
}

export interface UseChargingWindow extends ChargingWindowState {
  find: (hours: number) => void;
}

export function useChargingWindow(): UseChargingWindow {
  const [state, setState] = useState<ChargingWindowState>({ result: null, loading: false, error: null });
  const latestRequest = useRef(0);

  const find = useCallback((hours: number) => {
    const requestId = ++latestRequest.current;
    setState({ result: null, loading: true, error: null });

    getChargingWindow(hours)
      .then((result) => {
        if (requestId === latestRequest.current) {
          setState({ result, loading: false, error: null });
        }
      })
      .catch((error: unknown) => {
        if (requestId === latestRequest.current) {
          setState({ result: null, loading: false, error: toErrorMessage(error) });
        }
      });
  }, []);

  return { ...state, find };
}
