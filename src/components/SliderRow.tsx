import React, { useRef } from 'react';
import { Minus, Plus } from 'lucide-react';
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
  const trackRef = useRef<HTMLDivElement>(null);
  const clamped = Math.min(1, Math.max(0, percentage));
  const pct = clamped * 100;

  const updateFromClientX = (clientX: number) => {
    if (disabled || !trackRef.current) return;
    const rect = trackRef.current.getBoundingClientRect();
    if (rect.width <= 0) return;
    const ratio = (clientX - rect.left) / rect.width;
    onChange(Math.min(1, Math.max(0, ratio)));
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (disabled) return;
    e.currentTarget.setPointerCapture(e.pointerId);
    updateFromClientX(e.clientX);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (disabled || !e.currentTarget.hasPointerCapture(e.pointerId)) return;
    updateFromClientX(e.clientX);
  };

  const stepAmount = 0.025;

  return (
    <div className="w-full space-y-2">
      <div className="flex items-center justify-between px-1">
        <span className="text-[15px] font-medium text-neutral-800 dark:text-neutral-100">
          {label}
        </span>
        <span className="text-[15px] font-normal tabular-nums text-neutral-800 dark:text-neutral-100">
          {formatKHz(frequency)}
        </span>
      </div>

      {/* Custom pill slider matching screenshot 2 */}
      <div
        className={`flex items-center gap-2.5 rounded-2xl border p-2 transition-opacity ${
          disabled ? 'opacity-45 pointer-events-none' : ''
        } border-neutral-300 bg-neutral-200/80 dark:border-[#323c47] dark:bg-[#0c1015]`}
      >
        {/* Minus Button */}
        <button
          type="button"
          disabled={disabled || clamped <= 0}
          onClick={() => onChange(Math.max(0, clamped - stepAmount))}
          aria-label={`Decrease ${label}`}
          className="w-10 h-10 shrink-0 rounded-full border border-neutral-400/70 dark:border-[#3a4552] bg-white dark:bg-[#0a0e13] text-neutral-800 dark:text-white flex items-center justify-center hover:bg-neutral-100 dark:hover:bg-[#171e26] active:scale-95 disabled:opacity-40 transition-all cursor-pointer"
        >
          <Minus className="w-4 h-4 stroke-[2.5]" />
        </button>

        {/* Track + Fill + Sky-blue block thumb */}
        <div
          ref={trackRef}
          role="slider"
          tabIndex={disabled ? -1 : 0}
          aria-label={`${label} CPU frequency slider`}
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={Math.round(pct)}
          onPointerDown={handlePointerDown}
          onPointerMove={handlePointerMove}
          onKeyDown={(e) => {
            if (disabled) return;
            if (e.key === 'ArrowLeft' || e.key === 'ArrowDown') {
              e.preventDefault();
              onChange(Math.max(0, clamped - stepAmount));
            } else if (e.key === 'ArrowRight' || e.key === 'ArrowUp') {
              e.preventDefault();
              onChange(Math.min(1, clamped + stepAmount));
            }
          }}
          className="relative flex-1 h-10 rounded-xl border border-neutral-400/60 dark:border-[#3c4856] bg-neutral-300/70 dark:bg-[#141a22] overflow-hidden touch-none select-none cursor-pointer focus:outline-none focus:ring-2 focus:ring-[#29b6f6]/50"
        >
          {/* Filled cyan-blue track */}
          <div
            className="absolute inset-y-0 left-0 bg-[#196582] dark:bg-[#165670] transition-[width] duration-75 ease-out"
            style={{
              width: `calc(${pct}% + ${(1 - clamped) * 16}px)`,
              maxWidth: '100%',
            }}
          />

          {/* Bright sky-blue rounded block thumb */}
          <div
            className="absolute top-0 bottom-0 w-8 rounded-[10px] bg-[#29b6f6] shadow-md transition-[left] duration-75 ease-out"
            style={{
              left: `calc(${pct}% - ${clamped * 32}px)`,
            }}
          />
        </div>

        {/* Plus Button */}
        <button
          type="button"
          disabled={disabled || clamped >= 1}
          onClick={() => onChange(Math.min(1, clamped + stepAmount))}
          aria-label={`Increase ${label}`}
          className="w-10 h-10 shrink-0 rounded-full border border-neutral-400/70 dark:border-[#3a4552] bg-white dark:bg-[#0a0e13] text-neutral-800 dark:text-white flex items-center justify-center hover:bg-neutral-100 dark:hover:bg-[#171e26] active:scale-95 disabled:opacity-40 transition-all cursor-pointer"
        >
          <Plus className="w-4 h-4 stroke-[2.5]" />
        </button>
      </div>
    </div>
  );
};
