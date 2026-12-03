import { useEffect, useState } from 'react';
import { getChargers } from '../api/chargers';
import { ApiError } from '../api/client';
import type { Charger } from '../api/types';

interface ChargersState {
  chargers: Charger[];
  loading: boolean;
  error: string | null;
}

export function useChargers(): ChargersState {
  const [state, setState] = useState<ChargersState>({ chargers: [], loading: true, error: null });

  useEffect(() => {
    let active = true;

    getChargers()
      .then((chargers) => {
        if (active) {
          setState({ chargers, loading: false, error: null });
        }
      })
      .catch((error: unknown) => {
        if (active) {
          const message = error instanceof ApiError ? error.message : 'Unexpected error.';
          setState({ chargers: [], loading: false, error: message });
        }
      });

    return () => {
      active = false;
    };
  }, []);

  return state;
}
