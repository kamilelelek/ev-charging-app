import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError } from '../api/client';
import { getChargingWindow } from '../api/energyMix';
import { ChargingWindowPage } from './ChargingWindowPage';

vi.mock('../api/energyMix', () => ({
  getChargingWindow: vi.fn(),
}));

const getChargingWindowMock = vi.mocked(getChargingWindow);

describe('ChargingWindowPage', () => {
  beforeEach(() => {
    getChargingWindowMock.mockReset();
  });

  it('finds the window for the chosen duration and shows it in UK time', async () => {
    // given
    getChargingWindowMock.mockResolvedValue({
      start: '2026-07-04T18:00:00Z',
      end: '2026-07-04T23:00:00Z',
      cleanEnergyPercentage: 49.8,
    });
    render(<ChargingWindowPage />);

    // when
    await userEvent.click(screen.getByLabelText('5 h'));
    await userEvent.click(screen.getByRole('button', { name: 'Find the best time' }));

    // then
    expect(getChargingWindowMock).toHaveBeenCalledWith(5);
    expect(await screen.findByText('Cleanest 5-hour window')).toBeInTheDocument();
    expect(screen.getByText('Sat 4 Jul, 19:00')).toBeInTheDocument();
    expect(screen.getByText('Sun 5 Jul, 00:00')).toBeInTheDocument();
    expect(screen.getByText('49.8%')).toBeInTheDocument();
  });

  it('explains the problem when the forecast is not available', async () => {
    // given
    getChargingWindowMock.mockRejectedValue(new ApiError(503, 'Forecast contains 4 intervals, at least 6 required'));
    render(<ChargingWindowPage />);

    // when
    await userEvent.click(screen.getByRole('button', { name: 'Find the best time' }));

    // then
    expect(await screen.findByRole('alert')).toHaveTextContent('Forecast contains 4 intervals');
    expect(screen.getByRole('button', { name: 'Try again' })).toBeInTheDocument();
  });
});
