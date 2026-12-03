import type { Charger } from '../api/types';

const CONNECTOR_LABELS: Record<Charger['connectorType'], string> = {
  TYPE_2: 'Type 2',
  CCS: 'CCS',
  CHADEMO: 'CHAdeMO',
};

interface ChargerPickerProps {
  chargers: Charger[];
  selectedId: number | null;
  onSelect: (id: number) => void;
}

export function ChargerPicker({ chargers, selectedId, onSelect }: ChargerPickerProps) {
  return (
    <fieldset className="charger-picker">
      <legend className="field__label">Choose a charger</legend>
      <div className="charger-picker__options">
        {chargers.map((charger) => {
          const isPrivate = charger.access === 'PRIVATE';
          const selected = charger.id === selectedId;
          const className = [
            'charger-option',
            selected ? 'charger-option--selected' : '',
            isPrivate ? 'charger-option--disabled' : '',
          ]
            .filter(Boolean)
            .join(' ');

          return (
            <label key={charger.id} className={className}>
              <input
                type="radio"
                name="charger"
                value={charger.id}
                checked={selected}
                disabled={isPrivate}
                onChange={() => onSelect(charger.id)}
              />
              <span className="charger-option__name">{charger.name}</span>
              <span className="charger-option__meta">{charger.city}</span>
              <span className="charger-option__meta">
                {charger.powerKw} kW {charger.currentType} · {CONNECTOR_LABELS[charger.connectorType]}
              </span>
              {isPrivate && <span className="charger-option__private">Private, not bookable</span>}
            </label>
          );
        })}
      </div>
    </fieldset>
  );
}
