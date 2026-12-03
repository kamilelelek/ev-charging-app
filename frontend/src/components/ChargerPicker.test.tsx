import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import type { Charger } from '../api/types';
import { ChargerPicker } from './ChargerPicker';

function charger(id: number, name: string, access: Charger['access']): Charger {
  return {
    id,
    name,
    city: 'City',
    region: 'ENGLAND',
    latitude: 0,
    longitude: 0,
    connectorType: 'CCS',
    currentType: 'DC',
    powerKw: 50,
    access,
  };
}

describe('ChargerPicker', () => {
  it('shows private chargers but does not allow booking them', async () => {
    // given
    const onSelect = vi.fn();
    render(
      <ChargerPicker
        chargers={[charger(1, 'Cardiff Bay', 'PUBLIC'), charger(4, 'Manchester Depot', 'PRIVATE')]}
        selectedId={1}
        onSelect={onSelect}
      />,
    );

    // when
    await userEvent.click(screen.getByText('Manchester Depot'));

    // then
    const privateCharger = screen.getByRole('radio', { name: /Manchester Depot/ });
    expect(privateCharger).toBeDisabled();
    expect(screen.getByText('Private, not bookable')).toBeInTheDocument();
    expect(onSelect).not.toHaveBeenCalled();
  });
});
