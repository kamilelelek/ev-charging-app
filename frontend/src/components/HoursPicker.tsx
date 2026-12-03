const HOUR_OPTIONS = [1, 2, 3, 4, 5, 6];

interface HoursPickerProps {
  value: number;
  onChange: (hours: number) => void;
  name: string;
  legend: string;
}

export function HoursPicker({ value, onChange, name, legend }: HoursPickerProps) {
  return (
    <fieldset className="hours-picker">
      <legend className="field__label">{legend}</legend>
      <div className="hours-picker__options">
        {HOUR_OPTIONS.map((hours) => (
          <label
            key={hours}
            className={hours === value ? 'hours-picker__option hours-picker__option--selected' : 'hours-picker__option'}
          >
            <input
              type="radio"
              name={name}
              value={hours}
              checked={hours === value}
              onChange={() => onChange(hours)}
            />
            {hours} h
          </label>
        ))}
      </div>
    </fieldset>
  );
}
