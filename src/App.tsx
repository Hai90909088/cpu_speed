import { useEffect, useRef, useState } from 'react';
import { Save, Check } from 'lucide-react';
import { CPUInfoState, calcFrequency } from './models/cpuInfo';
import {
  getCPUInfo,
  setCPUSpeed,
} from './services/cpuService';
import { SliderRow } from './components/SliderRow';

export function App() {
  const [cpuInfo, setCpuInfo] = useState<CPUInfoState | null>(null);
  const [minPercentage, setMinPercentage] = useState(0);
  const [maxPercentage, setMaxPercentage] = useState(1);
  const [loading, setLoading] = useState(true);
  const [applying, setApplying] = useState(false);
  const [savedFlash, setSavedFlash] = useState(false);

  const applyingRef = useRef(false);
  const saveTimerRef = useRef<number | null>(null);

  useEffect(() => {
    document.documentElement.classList.add('dark');
    return () => {
      if (saveTimerRef.current) window.clearTimeout(saveTimerRef.current);
    };
  }, []);

  const loadCPUInfo = async () => {
    setLoading(true);
    const info = await getCPUInfo();
    setCpuInfo(info);
    setMinPercentage(info.minPercentage);
    setMaxPercentage(info.maxPercentage);
    setLoading(false);
  };

  useEffect(() => {
    loadCPUInfo();
  }, []);

  const selectedMinFreq = cpuInfo ? calcFrequency(cpuInfo, minPercentage) : null;
  const selectedMaxFreq = cpuInfo ? calcFrequency(cpuInfo, maxPercentage) : null;

  const handleChangeMinSlider = (nextPct: number) => {
    setMinPercentage((prev) => {
      const clamped = Math.min(nextPct, maxPercentage);
      return Number.isFinite(clamped) ? clamped : prev;
    });
  };

  const handleChangeMaxSlider = (nextPct: number) => {
    setMaxPercentage((prev) => {
      const clamped = Math.max(nextPct, minPercentage);
      return Number.isFinite(clamped) ? clamped : prev;
    });
  };

  const handleUpdateSpeed = async () => {
    if (applyingRef.current || !cpuInfo || selectedMinFreq == null || selectedMaxFreq == null) {
      return;
    }
    applyingRef.current = true;
    setApplying(true);
    try {
      const res = await setCPUSpeed(cpuInfo, selectedMinFreq, selectedMaxFreq);
      setCpuInfo(res.state);
      if (res.success) {
        setSavedFlash(true);
        if (saveTimerRef.current) window.clearTimeout(saveTimerRef.current);
        saveTimerRef.current = window.setTimeout(() => setSavedFlash(false), 900);
      }
    } finally {
      applyingRef.current = false;
      setApplying(false);
    }
  };

  const isUnavailable =
    !cpuInfo || cpuInfo.minFrequency == null || cpuInfo.maxFrequency == null;

  return (
    <div className="min-h-screen flex flex-col bg-[#303030] text-neutral-100">
      {/* Clean AppBar without overflow menu */}
      <header className="sticky top-0 z-30 bg-[#212121] text-white shadow-md">
        <div className="w-full px-5 h-14 flex items-center">
          <h1 className="text-[20px] font-medium tracking-wide">CPUSpeed</h1>
        </div>
      </header>

      {/* Centered Body */}
      <main className="flex-1 w-full max-w-md mx-auto px-5 pb-32 flex flex-col items-center justify-center">
        {loading ? (
          <div className="text-sm text-neutral-300">
            Loading CPU info...
          </div>
        ) : (
          <div className="w-full space-y-5">
            <SliderRow
              key="slider-max"
              label="Max"
              percentage={maxPercentage}
              frequency={selectedMaxFreq}
              minFreq={cpuInfo?.minFrequency ?? null}
              maxFreq={cpuInfo?.maxFrequency ?? null}
              availableFrequencies={cpuInfo?.availableFrequencies}
              disabled={isUnavailable}
              onChange={handleChangeMaxSlider}
            />

            <SliderRow
              key="slider-min"
              label="Min"
              percentage={minPercentage}
              frequency={selectedMinFreq}
              minFreq={cpuInfo?.minFrequency ?? null}
              maxFreq={cpuInfo?.maxFrequency ?? null}
              availableFrequencies={cpuInfo?.availableFrequencies}
              disabled={isUnavailable}
              onChange={handleChangeMinSlider}
            />

            <div className="pt-2 text-center space-y-0.5 text-[15px] leading-snug text-neutral-200 tabular-nums">
              {cpuInfo && cpuInfo.clusterLines.length > 0 ? (
                cpuInfo.clusterLines.map((line, idx) => (
                  <div key={`${line}-${idx}`}>{line}</div>
                ))
              ) : (
                <div>
                  {cpuInfo?.logicalCores ?? 8} cores (Unknown frequency)
                </div>
              )}
            </div>
          </div>
        )}
      </main>

      {/* Raised & Slightly Enlarged Pink Save FAB */}
      <div className="fixed bottom-12 left-1/2 -translate-x-1/2 z-30">
        <button
          type="button"
          onClick={handleUpdateSpeed}
          disabled={isUnavailable || loading || applying}
          aria-label="Save CPU speed"
          title="Save CPU speed"
          className="w-16 h-16 rounded-full bg-[#e91e63] hover:bg-[#d81b60] active:scale-95 text-white shadow-[0_8px_20px_rgba(0,0,0,0.48)] flex items-center justify-center disabled:opacity-45 transition-all cursor-pointer disabled:cursor-not-allowed touch-manipulation select-none"
        >
          {savedFlash ? (
            <Check className="w-7 h-7" />
          ) : (
            <Save className="w-7 h-7" />
          )}
        </button>
      </div>
    </div>
  );
}

export default App;
