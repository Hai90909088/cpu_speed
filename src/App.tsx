import { useCallback, useEffect, useRef, useState } from 'react';
import { Save, MoreVertical, Cpu, RefreshCw } from 'lucide-react';
import {
  CPUInfoState,
  calcCurrentPercent,
  calcFrequency,
  formatGpuMHz,
} from './models/cpuInfo';
import {
  getCPUInfo,
  getInitialCPUInfoSync,
  scanCPUCores,
  setCPUSpeed,
} from './services/cpuService';
import { SliderRow } from './components/SliderRow';

export function App() {
  const initialInfoRef = useRef<CPUInfoState | null | undefined>(undefined);
  if (initialInfoRef.current === undefined) {
    initialInfoRef.current = getInitialCPUInfoSync();
  }
  const initialInfo = initialInfoRef.current;
  const initialGpuPct = initialInfo?.gpu?.supported
    ? calcCurrentPercent(
        initialInfo.gpu.minFrequency,
        initialInfo.gpu.maxFrequency,
        initialInfo.gpu.currFrequency
      )
    : 1;

  const [cpuInfo, setCpuInfo] = useState<CPUInfoState | null>(initialInfo);
  const [minPercentage, setMinPercentage] = useState(
    initialInfo?.minPercentage ?? 0
  );
  const [maxPercentage, setMaxPercentage] = useState(
    initialInfo?.maxPercentage ?? 1
  );
  const [gpuPercentage, setGpuPercentage] = useState(initialGpuPct);

  const [menuOpen, setMenuOpen] = useState(false);
  const [showScanModal, setShowScanModal] = useState(false);
  const [scanning, setScanning] = useState(false);
  const [toastText, setToastText] = useState<string | null>(null);

  const minPctRef = useRef(initialInfo?.minPercentage ?? 0);
  const maxPctRef = useRef(initialInfo?.maxPercentage ?? 1);
  const gpuPctRef = useRef(initialGpuPct);
  const applyingRef = useRef(false);
  const refreshingRef = useRef(false);
  const cpuInfoRef = useRef<CPUInfoState | null>(initialInfo);
  const toastTimerRef = useRef<number | null>(null);
  const menuRef = useRef<HTMLDivElement>(null);
  const savePointerRef = useRef<{ x: number; y: number } | null>(null);
  const suppressClickRef = useRef(false);

  cpuInfoRef.current = cpuInfo;

  const showToast = (text: string) => {
    setToastText(text);
    if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToastText(null), 1500);
  };

  useEffect(() => {
    const handleOutside = (e: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
        setMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutside);
    return () => {
      document.removeEventListener('mousedown', handleOutside);
      if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
    };
  }, []);

  const syncSliders = (info: CPUInfoState) => {
    minPctRef.current = info.minPercentage;
    maxPctRef.current = info.maxPercentage;
    setMinPercentage(info.minPercentage);
    setMaxPercentage(info.maxPercentage);
    if (info.gpu?.supported) {
      const gPct = calcCurrentPercent(
        info.gpu.minFrequency,
        info.gpu.maxFrequency,
        info.gpu.currFrequency
      );
      gpuPctRef.current = gPct;
      setGpuPercentage(gPct);
    }
  };

  useEffect(() => {
    if (!initialInfoRef.current || initialInfoRef.current.maxFrequency == null) {
      getCPUInfo().then((info) => {
        setCpuInfo(info);
        syncSliders(info);
      });
    }
  }, []);

  useEffect(() => {
    const handleVisible = async () => {
      if (document.visibilityState !== 'visible' || refreshingRef.current) return;
      const cur = cpuInfoRef.current;
      if (!cur || cur.maxFrequency == null || !cur.gpu?.supported) {
        refreshingRef.current = true;
        try {
          const refreshed = await getCPUInfo();
          setCpuInfo(refreshed);
          syncSliders(refreshed);
        } finally {
          refreshingRef.current = false;
        }
      }
    };
    document.addEventListener('visibilitychange', handleVisible);
    return () => document.removeEventListener('visibilitychange', handleVisible);
  }, []);

  const handleScanCores = async () => {
    setMenuOpen(false);
    setShowScanModal(true);
    setScanning(true);
    try {
      const info = await scanCPUCores();
      setCpuInfo(info);
      syncSliders(info);
    } finally {
      setScanning(false);
    }
  };

  const selectedMinFreq = cpuInfo ? calcFrequency(cpuInfo, minPercentage) : null;
  const selectedMaxFreq = cpuInfo ? calcFrequency(cpuInfo, maxPercentage) : null;
  const selectedGpuFreq = cpuInfo?.gpu?.supported
    ? calcFrequency(cpuInfo.gpu, gpuPercentage, 10000)
    : null;

  // Coupled sliders: pushing Min above Max drags Max up; pulling Max below Min drags Min down
  const handleChangeMinSlider = useCallback((nextPct: number) => {
    if (!Number.isFinite(nextPct)) return;
    const clamped = Math.min(1, Math.max(0, nextPct));
    minPctRef.current = clamped;
    setMinPercentage(clamped);
    if (clamped > maxPctRef.current) {
      maxPctRef.current = clamped;
      setMaxPercentage(clamped);
    }
  }, []);

  const handleChangeMaxSlider = useCallback((nextPct: number) => {
    if (!Number.isFinite(nextPct)) return;
    const clamped = Math.min(1, Math.max(0, nextPct));
    maxPctRef.current = clamped;
    setMaxPercentage(clamped);
    if (clamped < minPctRef.current) {
      minPctRef.current = clamped;
      setMinPercentage(clamped);
    }
  }, []);

  const handleChangeGpuSlider = useCallback((nextPct: number) => {
    if (!Number.isFinite(nextPct)) return;
    const clamped = Math.min(1, Math.max(0, nextPct));
    gpuPctRef.current = clamped;
    setGpuPercentage(clamped);
  }, []);

  const handleUpdateSpeed = async () => {
    if (applyingRef.current || !cpuInfo) {
      return;
    }
    const targetMin = calcFrequency(cpuInfo, minPctRef.current);
    const targetMax = calcFrequency(cpuInfo, maxPctRef.current);
    if (targetMin == null || targetMax == null) {
      return;
    }
    const targetGpu = cpuInfo.gpu?.supported
      ? calcFrequency(cpuInfo.gpu, gpuPctRef.current, 10000)
      : null;
    applyingRef.current = true;
    try {
      const res = await setCPUSpeed(cpuInfo, targetMin, targetMax, targetGpu);
      setCpuInfo(res.state);
      if (res.success) {
        showToast('Đã lưu');
      } else {
        showToast('Chưa có quyền Root');
      }
    } finally {
      applyingRef.current = false;
    }
  };

  const isUnavailable =
    !cpuInfo || cpuInfo.minFrequency == null || cpuInfo.maxFrequency == null;

  return (
    <div className="fixed inset-0 h-dvh w-full overflow-hidden overscroll-none flex flex-col bg-[#303030] text-neutral-100 select-none touch-none">
      {/* AppBar with 3-dot menu on top-right */}
      <header className="shrink-0 z-30 bg-[#212121] text-white shadow-md">
        <div className="w-full px-5 h-14 flex items-center justify-between">
          <h1 className="text-[20px] font-medium tracking-wide">CPUSpeed</h1>

          <div className="relative" ref={menuRef}>
            <button
              type="button"
              onClick={() => setMenuOpen((prev) => !prev)}
              aria-label="Menu"
              className="p-2 -mr-2 rounded-full hover:bg-white/10 cursor-pointer touch-manipulation"
            >
              <MoreVertical className="w-5 h-5" />
            </button>

            {menuOpen && (
              <div className="absolute right-0 mt-1 w-56 rounded bg-[#424242] text-neutral-100 shadow-xl py-1 z-40">
                <button
                  type="button"
                  onClick={handleScanCores}
                  className="w-full px-4 py-3 text-left text-sm flex items-center gap-3 hover:bg-white/10 cursor-pointer touch-manipulation"
                >
                  <Cpu className="w-4 h-4 text-[#29b6f6] shrink-0" />
                  <span>Tự tìm các nhân CPU</span>
                </button>
              </div>
            )}
          </div>
        </div>
      </header>

      {/* Centered Body */}
      <main className="flex-1 w-full max-w-md mx-auto px-5 pb-24 flex flex-col items-center justify-center overflow-hidden">
          <div className="w-full space-y-4">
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

            {cpuInfo?.gpu?.supported && (
              <SliderRow
                key="slider-gpu"
                label="GPU"
                percentage={gpuPercentage}
                frequency={selectedGpuFreq}
                minFreq={cpuInfo.gpu.minFrequency}
                maxFreq={cpuInfo.gpu.maxFrequency}
                availableFrequencies={cpuInfo.gpu.availableFrequencies}
                disabled={isUnavailable}
                formatValue={formatGpuMHz}
                onChange={handleChangeGpuSlider}
              />
            )}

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
      </main>

      {/* Raised & Enlarged Pink Save FAB */}
      <div className="fixed bottom-12 left-1/2 -translate-x-1/2 z-30">
        <button
          type="button"
          onPointerDown={(e) => {
            if (isUnavailable || applyingRef.current) return;
            savePointerRef.current = { x: e.clientX, y: e.clientY };
          }}
          onPointerUp={(e) => {
            const start = savePointerRef.current;
            savePointerRef.current = null;
            if (!start || isUnavailable || applyingRef.current) return;
            const dx = e.clientX - start.x;
            const dy = e.clientY - start.y;
            if (dx * dx + dy * dy <= 28 * 28) {
              suppressClickRef.current = true;
              window.setTimeout(() => {
                suppressClickRef.current = false;
              }, 350);
              handleUpdateSpeed();
            }
          }}
          onPointerCancel={() => {
            savePointerRef.current = null;
          }}
          onClick={() => {
            if (suppressClickRef.current) {
              suppressClickRef.current = false;
              return;
            }
            handleUpdateSpeed();
          }}
          disabled={isUnavailable}
          aria-label="Save CPU speed"
          title="Save CPU speed"
          className="w-16 h-16 rounded-full bg-[#e91e63] text-white shadow-[0_8px_20px_rgba(0,0,0,0.48)] flex items-center justify-center disabled:opacity-45 cursor-pointer disabled:cursor-not-allowed touch-manipulation select-none"
        >
          <Save className="w-7 h-7" />
        </button>
      </div>

      {/* Small floating notification */}
      {toastText && (
        <div className="fixed bottom-32 left-1/2 -translate-x-1/2 z-40 pointer-events-none px-3 py-1 rounded-full bg-black/75 text-neutral-100 text-[12px] leading-tight shadow-md whitespace-nowrap">
          {toastText}
        </div>
      )}

      {/* Auto-detect CPU Cores Modal */}
      {showScanModal && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setShowScanModal(false)}
        >
          <div
            className="w-full max-w-sm rounded-lg bg-[#2b2b2b] text-neutral-100 shadow-2xl p-5 space-y-4"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Cpu className="w-5 h-5 text-[#29b6f6]" />
                <h2 className="text-base font-medium">Nhân CPU đã tìm thấy</h2>
              </div>
              <span className="text-xs text-neutral-400">
                {cpuInfo?.logicalCores ?? 0} nhân
              </span>
            </div>

            {!scanning && cpuInfo?.maxFrequency != null && (
              <div className="rounded bg-[#1f1f1f] border border-[#29b6f6]/40 px-3 py-2 flex items-center justify-between text-xs tabular-nums">
                <span className="text-neutral-300">Xung tối đa chip:</span>
                <span className="font-semibold text-[#29b6f6]">
                  {cpuInfo.maxFrequency} KHz ({(cpuInfo.maxFrequency / 1_000_000).toFixed(2)} GHz)
                </span>
              </div>
            )}

            {scanning ? (
              <div className="py-6 text-center text-sm text-neutral-300">
                Đang quét các cụm nhân CPU...
              </div>
            ) : (
              <div className="space-y-2 max-h-64 overflow-y-auto overscroll-contain touch-pan-y pr-1">
                {cpuInfo?.policies && cpuInfo.policies.length > 0 ? (
                  cpuInfo.policies.map((p) => (
                    <div
                      key={p.name}
                      className="rounded bg-[#1f1f1f] border border-neutral-700/60 px-3 py-2.5 text-xs space-y-1"
                    >
                      <div className="flex items-center justify-between font-medium text-neutral-100">
                        <span>{p.name}</span>
                        <span className="text-[#29b6f6]">
                          CPU {p.cpus || '?'}
                        </span>
                      </div>
                      <div className="text-neutral-400 tabular-nums">
                        Dải: {p.minFreq ?? '?'} - {p.maxFreq ?? '?'} KHz
                      </div>
                      <div className="text-neutral-300 tabular-nums">
                        Hiện tại: {p.currMin ?? '?'} - {p.currMax ?? '?'} KHz
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="rounded bg-[#1f1f1f] px-3 py-3 text-xs text-neutral-300 space-y-1">
                    <div>Tổng số nhân: {cpuInfo?.logicalCores ?? 0}</div>
                    {cpuInfo?.clusterLines?.map((line, i) => (
                      <div key={i}>{line}</div>
                    ))}
                  </div>
                )}

                {cpuInfo?.gpu?.supported && (
                  <div className="rounded bg-[#1f1f1f] border border-[#29b6f6]/40 px-3 py-2.5 text-xs space-y-1">
                    <div className="flex items-center justify-between font-medium text-neutral-100">
                      <span>GPU</span>
                      <span className="text-[#29b6f6]">{cpuInfo.gpu.name || 'GPU'}</span>
                    </div>
                    <div className="text-neutral-400 tabular-nums">
                      Dải: {formatGpuMHz(cpuInfo.gpu.minFrequency)} - {formatGpuMHz(cpuInfo.gpu.maxFrequency)}
                    </div>
                    <div className="text-neutral-300 tabular-nums">
                      Hiện tại: {formatGpuMHz(cpuInfo.gpu.currFrequency)}
                    </div>
                  </div>
                )}
              </div>
            )}

            <div className="flex items-center justify-end gap-2 pt-1">
              <button
                type="button"
                onClick={handleScanCores}
                disabled={scanning}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium uppercase text-[#29b6f6] hover:bg-white/5 rounded cursor-pointer"
              >
                <RefreshCw className="w-3.5 h-3.5" /> Quét lại
              </button>
              <button
                type="button"
                onClick={() => setShowScanModal(false)}
                className="px-4 py-1.5 text-xs font-medium uppercase text-[#e91e63] hover:bg-white/5 rounded cursor-pointer"
              >
                Đóng
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
