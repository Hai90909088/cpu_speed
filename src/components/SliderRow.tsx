import React, { useEffect, useRef, useState } from 'react';
import { Minus, Plus } from 'lucide-react';
import { formatKHz } from '../models/cpuInfo';

interface SliderRowProps {
  label: string;
  percentage: number;
  frequency: number | null;
  minFreq: number | null;
  maxFreq: number | null;
  availableFrequencies?: number[];
  disabled?: boolean;
  formatValue?: (freq: number | null) => string;
  onChange: (nextPercentage: number) => void;
}

const THUMB_WIDTH = 34;

export const SliderRow: React.FC<SliderRowProps> = ({
  label,
  percentage,
  frequency,
  minFreq,
  maxFreq,
  availableFrequencies,
  disabled = false,
  formatValue,
  onChange,
}) => {
  const trackRef = useRef<HTMLDivElement>(null);
  const [isDragging, setIsDragging] = useState(false);
  const [trackWidth, setTrackWidth] = useState(0);
  const holdTimerRef = useRef<number | null>(null);
  const holdIntervalRef = useRef<number | null>(null);
  const latestPctRef = useRef(percentage);

  const clamped = Math.min(1, Math.max(0, percentage));
  latestPctRef.current = clamped;
  const pct = clamped * 100;

  useEffect(() => {
    const el = trackRef.current;
    if (!el) return;
    const updateWidth = () => setTrackWidth(el.clientWidth);
    updateWidth();

    if (typeof ResizeObserver !== 'undefined') {
      const ro = new ResizeObserver(updateWidth);
      ro.observe(el);
      return () => ro.disconnect();
    }
    window.addEventListener('resize', updateWidth);
    return () => window.removeEventListener('resize', updateWidth);
  }, []);

  const stopHold = () => {
    if (holdTimerRef.current) {
      window.clearTimeout(holdTimerRef.current);
      holdTimerRef.current = null;
    }
    if (holdIntervalRef.current) {
      window.clearInterval(holdIntervalRef.current);
      holdIntervalRef.current = null;
    }
  };

  useEffect(() => stopHold, []);

  // Exact percentage step corresponding to next/prev hardware frequency or ~50,000 KHz
  const getStepAmount = () => {
    if (minFreq != null && maxFreq != null && maxFreq > minFreq) {
      return Math.min(0.1, Math.max(0.01, 50000 / (maxFreq - minFreq)));
    }
    return 0.025;
  };

  const nudge = (direction: -1 | 1) => {
    if (disabled) return;
    if (
      availableFrequencies &&
      availableFrequencies.length >= 2 &&
      minFreq != null &&
      maxFreq != null &&
      maxFreq > minFreq &&
      frequency != null
    ) {
      let idx = availableFrequencies.findIndex((f) => f >= frequency);
      if (idx === -1) idx = availableFrequencies.length - 1;
      const nextIdx = Math.min(
        availableFrequencies.length - 1,
        Math.max(0, idx + direction)
      );
      const nextFreq = availableFrequencies[nextIdx];
      onChange(Math.min(1, Math.max(0, (nextFreq - minFreq) / (maxFreq - minFreq))));
      return;
    }
    const step = getStepAmount();
    const next = Math.min(1, Math.max(0, latestPctRef.current + direction * step));
    onChange(next);
  };

  const startHold = (direction: -1 | 1) => {
    if (disabled) return;
    stopHold();
    nudge(direction);
    holdTimerRef.current = window.setTimeout(() => {
      holdIntervalRef.current = window.setInterval(() => {
        nudge(direction);
      }, 75);
    }, 320);
  };

  const updateFromClientX = (clientX: number) => {
    if (disabled || !trackRef.current) return;
    const rect = trackRef.current.getBoundingClientRect();
    const usable = Math.max(1, rect.width - THUMB_WIDTH);
    const ratio = (clientX - rect.left - THUMB_WIDTH / 2) / usable;
    onChange(Math.min(1, Math.max(0, ratio)));
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (disabled) return;
    e.preventDefault();
    e.currentTarget.setPointerCapture(e.pointerId);
    setIsDragging(true);
    updateFromClientX(e.clientX);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (disabled || !isDragging) return;
    if (e.currentTarget.hasPointerCapture(e.pointerId)) {
      e.preventDefault();
      updateFromClientX(e.clientX);
    }
  };

  const handlePointerEnd = (e: React.PointerEvent<HTMLDivElement>) => {
    if (e.currentTarget.hasPointerCapture(e.pointerId)) {
      e.currentTarget.releasePointerCapture(e.pointerId);
    }
    setIsDragging(false);
  };

  const usableTrack = Math.max(0, trackWidth - THUMB_WIDTH);
  const thumbX = clamped * usableTrack;
  const fillWidth = thumbX + THUMB_WIDTH * 0.7;

  return (
    <div className="w-full space-y-2 select-none">
      <div className="flex items-center justify-between px-1">
        <span className="text-[15px] font-medium text-neutral-800 dark:text-neutral-100">
          {label}
        </span>
        <span className="text-[15px] font-normal tabular-nums text-neutral-800 dark:text-neutral-100">
          {formatValue ? formatValue(frequency) : formatKHz(frequency)}
        </span>
      </div>

      {/* Custom pill slider optimized for smooth mobile dragging */}
      <div
        className={`flex items-center gap-2.5 rounded-2xl border p-2 transition-opacity ${
          disabled ? 'opacity-45 pointer-events-none' : ''
        } border-neutral-300 bg-neutral-200/80 dark:border-[#323c47] dark:bg-[#0c1015]`}
      >
        {/* Minus Button (supports tap + press-and-hold) */}
        <button
          type="button"
          disabled={disabled || clamped <= 0}
          onPointerDown={(e) => {
            e.preventDefault();
            startHold(-1);
          }}
          onPointerUp={stopHold}
          onPointerLeave={stopHold}
          onPointerCancel={stopHold}
          aria-label={`Decrease ${label}`}
          className="w-11 h-11 shrink-0 rounded-full border border-neutral-400/70 dark:border-[#3a4552] bg-white dark:bg-[#0a0e13] text-neutral-800 dark:text-white flex items-center justify-center hover:bg-neutral-100 dark:hover:bg-[#171e26] active:scale-95 disabled:opacity-40 transition-transform cursor-pointer touch-manipulation"
        >
          <Minus className="w-4 h-4 stroke-[2.5]" />
        </button>

        {/* Track + GPU-accelerated Fill & Thumb */}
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
          onPointerUp={handlePointerEnd}
          onPointerCancel={handlePointerEnd}
          onKeyDown={(e) => {
            if (disabled) return;
            if (e.key === 'ArrowLeft' || e.key === 'ArrowDown') {
              e.preventDefault();
              nudge(-1);
            } else if (e.key === 'ArrowRight' || e.key === 'ArrowUp') {
              e.preventDefault();
              nudge(1);
            }
          }}
          className="relative flex-1 h-11 rounded-xl border border-neutral-400/60 dark:border-[#3c4856] bg-neutral-300/70 dark:bg-[#141a22] overflow-hidden touch-none select-none cursor-pointer focus:outline-none focus:ring-2 focus:ring-[#29b6f6]/50"
        >
          {/* Filled cyan-blue track */}
          <div
            className={`absolute inset-y-0 left-0 bg-[#196582] dark:bg-[#165670] will-change-transform ${
              isDragging ? '' : 'transition-[width] duration-100 ease-out'
            }`}
            style={{
              width: trackWidth > 0 ? `${Math.min(trackWidth, fillWidth)}px` : `${pct}%`,
            }}
          />

          {/* Bright sky-blue rounded block thumb */}
          <div
            className={`absolute top-0 bottom-0 rounded-[10px] bg-[#29b6f6] shadow-md will-change-transform ${
              isDragging ? 'scale-[1.03]' : 'transition-transform duration-100 ease-out'
            }`}
            style={{
              width: `${THUMB_WIDTH}px`,
              transform:
                trackWidth > 0
                  ? `translate3d(${thumbX}px, 0, 0)`
                  : `translate3d(0, 0, 0)`,
              left: trackWidth > 0 ? 0 : `calc(${pct}% - ${clamped * THUMB_WIDTH}px)`,
            }}
          />
        </div>

        {/* Plus Button (supports tap + press-and-hold) */}
        <button
          type="button"
          disabled={disabled || clamped >= 1}
          onPointerDown={(e) => {
            e.preventDefault();
            startHold(1);
          }}
          onPointerUp={stopHold}
          onPointerLeave={stopHold}
          onPointerCancel={stopHold}
          aria-label={`Increase ${label}`}
          className="w-11 h-11 shrink-0 rounded-full border border-neutral-400/70 dark:border-[#3a4552] bg-white dark:bg-[#0a0e13] text-neutral-800 dark:text-white flex items-center justify-center hover:bg-neutral-100 dark:hover:bg-[#171e26] active:scale-95 disabled:opacity-40 transition-transform cursor-pointer touch-manipulation"
        >
          <Plus className="w-4 h-4 stroke-[2.5]" />
        </button>
      </div>
    </div>
  );
};
