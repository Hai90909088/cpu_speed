import React from 'react';
import { formatKHz } from '../models/cpuInfo';

interface SliderRowProps {
  label: string;
  percentage: number;
  frequency: number | null;
  disabled?: boolean;
  onChange: (nextPercentage: number) => void;
}

export const SliderRow: React.FC<SliderRowProps> = ({
  label,
  percentage,
  frequency,
  disabled = false,
  onChange,
}) => {
  const pctDisplay = Math.round(percentage * 100);

  return (
    <div className="py-3">
      <div className="flex items-center justify-between mb-2">
        <span className="text-sm font-medium text-neutral-700 dark:text-neutral-200">
          {label}
        </span>
        <span className="text-sm font-semibold tabular-nums text-[#008577] dark:text-[#03dac6]">
          {formatKHz(frequency)}
        </span>
      </div>
      <div className="flex items-center gap-3">
        <input
          type="range"
          min={0}
          max={1000}
          value={Math.round(percentage * 1000)}
          disabled={disabled}
          aria-label={`${label} CPU frequency slider`}
          onChange={(e) => onChange(Number(e.target.value) / 1000)}
          style={{
            background: disabled
              ? undefined
              : `linear-gradient(to right, var(--slider-fill, #008577) 0%, var(--slider-fill, #008577) ${pctDisplay}%, rgba(128,128,128,0.28) ${pctDisplay}%, rgba(128,128,128,0.28) 100%)`,
          }}
          className="material-slider w-full disabled:opacity-40 disabled:cursor-not-allowed [--slider-fill:#008577] dark:[--slider-fill:#03dac6]"
        />
        <span className="w-11 text-right text-xs tabular-nums text-neutral-500 dark:text-neutral-400">
          {pctDisplay}%
        </span>
      </div>
    </div>
  );
};
