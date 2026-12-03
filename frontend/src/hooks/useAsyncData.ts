import { useCallback, useEffect, useState } from 'react';
import { ApiError } from '../api/client';

export interface AsyncData<T> {
  data: T | null;
  loading: boolean;
  error: string | null;
  reload: () => void;
}

interface State<T> {
  data: T | null;
  loading: boolean;
  error: string | null;
}

export function toErrorMessage(error: unknown): string {
  return error instanceof ApiError ? error.message : 'Something went wrong. Please try again.';
}

export function useAsyncData<T>(fetcher: () => Promise<T>): AsyncData<T> {
  const [state, setState] = useState<State<T>>({ data: null, loading: true, error: null });
  const [version, setVersion] = useState(0);

  useEffect(() => {
    let active = true;

    fetcher()
      .then((data) => {
        if (active) {
          setState({ data, loading: false, error: null });
        }
      })
      .catch((error: unknown) => {
        if (active) {
          setState({ data: null, loading: false, error: toErrorMessage(error) });
        }
      });

    return () => {
      active = false;
    };
  }, [fetcher, version]);

  const reload = useCallback(() => {
    setState((previous) => ({ ...previous, loading: true, error: null }));
    setVersion((value) => value + 1);
  }, []);

  return { ...state, reload };
}
