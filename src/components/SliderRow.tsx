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

export const SliderRow: React.FC<SliderRowProps> = React.memo(({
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
  const thumbRef = useRef<HTMLDivElement>(null);
  const fillRef = useRef<HTMLDivElement>(null);

  const [trackWidth, setTrackWidth] = useState(0);
  const trackWidthRef = useRef(0);
  const draggingRef = useRef(false);
  const dragBoundsRef = useRef<{ left: number; width: number } | null>(null);
  const rafIdRef = useRef<number | null>(null);
  const pendingRatioRef = useRef<number | null>(null);

  const holdTimerRef = useRef<number | null>(null);
  const holdIntervalRef = useRef<number | null>(null);
  const latestPctRef = useRef(percentage);
  const onChangeRef = useRef(onChange);
  onChangeRef.current = onChange;

  const clamped = Math.min(1, Math.max(0, percentage));
  if (!draggingRef.current) {
    latestPctRef.current = clamped;
  }
  const visualRatio = draggingRef.current ? latestPctRef.current : clamped;
  const pct = visualRatio * 100;

  useEffect(() => {
    const el = trackRef.current;
    if (!el) return;
    const updateWidth = () => {
      const w = el.clientWidth;
      trackWidthRef.current = w;
      setTrackWidth(w);
    };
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

  useEffect(() => {
    return () => {
      stopHold();
      if (rafIdRef.current != null) {
        cancelAnimationFrame(rafIdRef.current);
        rafIdRef.current = null;
      }
    };
  }, []);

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
      onChangeRef.current(Math.min(1, Math.max(0, (nextFreq - minFreq) / (maxFreq - minFreq))));
      return;
    }
    const step = getStepAmount();
    const next = Math.min(1, Math.max(0, latestPctRef.current + direction * step));
    onChangeRef.current(next);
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

  const computeRatio = (clientX: number, left: number, width: number) => {
    const usable = Math.max(1, width - THUMB_WIDTH);
    const ratio = (clientX - left - THUMB_WIDTH / 2) / usable;
    return Math.min(1, Math.max(0, ratio));
  };

  const applyVisualDirect = (ratio: number, width: number) => {
    const usable = Math.max(0, width - THUMB_WIDTH);
    const thumbX = ratio * usable;
    const fillScale = width > 0 ? Math.min(1, (thumbX + THUMB_WIDTH * 0.7) / width) : ratio;
    if (thumbRef.current) {
      thumbRef.current.style.transform = `translate3d(${thumbX}px, 0, 0)`;
    }
    if (fillRef.current) {
      fillRef.current.style.transform = `scaleX(${fillScale})`;
    }
  };

  const flushPendingChange = () => {
    if (rafIdRef.current != null) {
      cancelAnimationFrame(rafIdRef.current);
      rafIdRef.current = null;
    }
    if (pendingRatioRef.current != null) {
      const ratio = pendingRatioRef.current;
      pendingRatioRef.current = null;
      onChangeRef.current(ratio);
    }
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (disabled || !trackRef.current) return;
    e.preventDefault();
    e.stopPropagation();
    try {
      e.currentTarget.setPointerCapture(e.pointerId);
    } catch {
      // ignore if unsupported
    }

    const rect = trackRef.current.getBoundingClientRect();
    trackWidthRef.current = rect.width;
    dragBoundsRef.current = { left: rect.left, width: rect.width };
    draggingRef.current = true;

    const ratio = computeRatio(e.clientX, rect.left, rect.width);
    latestPctRef.current = ratio;
    pendingRatioRef.current = null;
    if (rafIdRef.current != null) {
      cancelAnimationFrame(rafIdRef.current);
      rafIdRef.current = null;
    }
    applyVisualDirect(ratio, rect.width);
    onChangeRef.current(ratio);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (disabled || !draggingRef.current || !dragBoundsRef.current) return;
    e.preventDefault();
    e.stopPropagation();

    const { left, width } = dragBoundsRef.current;
    const ratio = computeRatio(e.clientX, left, width);
    latestPctRef.current = ratio;
    applyVisualDirect(ratio, width);

    pendingRatioRef.current = ratio;
    if (rafIdRef.current == null) {
      rafIdRef.current = requestAnimationFrame(() => {
        rafIdRef.current = null;
        if (pendingRatioRef.current != null) {
          const next = pendingRatioRef.current;
          pendingRatioRef.current = null;
          onChangeRef.current(next);
        }
      });
    }
  };

  const handlePointerEnd = (e: React.PointerEvent<HTMLDivElement>) => {
    try {
      if (e.currentTarget.hasPointerCapture(e.pointerId)) {
        e.currentTarget.releasePointerCapture(e.pointerId);
      }
    } catch {
      // ignore
    }
    if (!draggingRef.current) return;
    draggingRef.current = false;
    dragBoundsRef.current = null;
    flushPendingChange();
  };

  const effectiveWidth = trackWidth > 0 ? trackWidth : trackWidthRef.current;
  const usableTrack = Math.max(0, effectiveWidth - THUMB_WIDTH);
  const thumbX = visualRatio * usableTrack;
  const fillScale =
    effectiveWidth > 0
      ? Math.min(1, (thumbX + THUMB_WIDTH * 0.7) / effectiveWidth)
      : visualRatio;

  return (
    <div className="w-full space-y-2 select-none touch-none">
      <div className="flex items-center justify-between px-1">
        <span className="text-[15px] font-medium text-neutral-100">
          {label}
        </span>
        <span className="text-[15px] font-normal tabular-nums text-neutral-100">
          {formatValue ? formatValue(frequency) : formatKHz(frequency)}
        </span>
      </div>

      {/* Custom pill slider locked against vertical page scroll */}
      <div
        className={`flex items-center gap-2.5 rounded-2xl border p-2 touch-none border-[#323c47] bg-[#0c1015] ${
          disabled ? 'opacity-45 pointer-events-none' : ''
        }`}
      >
        {/* Minus Button (supports tap + press-and-hold) */}
        <button
          type="button"
          disabled={disabled || visualRatio <= 0}
          onPointerDown={(e) => {
            e.preventDefault();
            e.stopPropagation();
            startHold(-1);
          }}
          onPointerUp={stopHold}
          onPointerLeave={stopHold}
          onPointerCancel={stopHold}
          aria-label={`Decrease ${label}`}
          className="w-11 h-11 shrink-0 rounded-full border border-[#3a4552] bg-[#0a0e13] text-white flex items-center justify-center hover:bg-[#171e26] disabled:opacity-40 cursor-pointer touch-none"
        >
          <Minus className="w-4 h-4 stroke-[2.5]" />
        </button>

        {/* Track + GPU-composited Fill & Thumb */}
        <div
          ref={trackRef}
          role="slider"
          tabIndex={disabled ? -1 : 0}
          aria-label={`${label} frequency slider`}
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={Math.round(pct)}
          onPointerDown={handlePointerDown}
          onPointerMove={handlePointerMove}
          onPointerUp={handlePointerEnd}
          onPointerCancel={handlePointerEnd}
          onContextMenu={(e) => e.preventDefault()}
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
          className="relative flex-1 h-11 rounded-xl border border-[#3c4856] bg-[#141a22] overflow-hidden touch-none select-none cursor-pointer focus:outline-none focus:ring-2 focus:ring-[#29b6f6]/50"
        >
          {/* GPU-composited cyan-blue fill */}
          <div
            ref={fillRef}
            className="absolute inset-0 bg-[#165670] origin-left will-change-transform"
            style={{
              transform: `scaleX(${fillScale})`,
            }}
          />

          {/* Bright sky-blue rounded block thumb */}
          <div
            ref={thumbRef}
            className="absolute top-0 bottom-0 left-0 rounded-[10px] bg-[#29b6f6] will-change-transform"
            style={{
              width: `${THUMB_WIDTH}px`,
              transform: `translate3d(${thumbX}px, 0, 0)`,
            }}
          />
        </div>

        {/* Plus Button (supports tap + press-and-hold) */}
        <button
          type="button"
          disabled={disabled || visualRatio >= 1}
          onPointerDown={(e) => {
            e.preventDefault();
            e.stopPropagation();
            startHold(1);
          }}
          onPointerUp={stopHold}
          onPointerLeave={stopHold}
          onPointerCancel={stopHold}
          aria-label={`Increase ${label}`}
          className="w-11 h-11 shrink-0 rounded-full border border-[#3a4552] bg-[#0a0e13] text-white flex items-center justify-center hover:bg-[#171e26] disabled:opacity-40 cursor-pointer touch-none"
        >
          <Plus className="w-4 h-4 stroke-[2.5]" />
        </button>
      </div>
    </div>
  );
});

SliderRow.displayName = 'SliderRow';
