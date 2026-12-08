import { useEffect, useRef, useState } from 'react';
import {
  Cpu,
  Moon,
  Sun,
  MoreVertical,
  RefreshCw,
  Check,
  Info,
  Share2,
  MessageSquare,
} from 'lucide-react';
import {
  CPUInfoState,
  calcFrequency,
  formatKHz,
} from './models/cpuInfo';
import {
  DEVICE_PROFILES,
  appSettings,
  getCPUInfo,
  isAndroidNative,
  setCPUSpeed,
} from './services/cpuService';
import { SliderRow } from './components/SliderRow';
import {
  AboutDialog,
  FeedbackDialog,
  FirstLaunchDialog,
  LicensesDialog,
  WhatsNewDialog,
} from './components/Dialogs';

export function App() {
  const [cpuInfo, setCpuInfo] = useState<CPUInfoState | null>(null);
  const [minPercentage, setMinPercentage] = useState(0);
  const [maxPercentage, setMaxPercentage] = useState(1);
  const [loading, setLoading] = useState(true);
  const [applying, setApplying] = useState(false);

  const [darkMode, setDarkMode] = useState<boolean>(() => {
    const saved = appSettings.getSavedTheme();
    if (saved) return saved === 'dark';
    return (
      typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-color-scheme: dark)').matches
    );
  });

  const [menuOpen, setMenuOpen] = useState(false);
  const [showFirstLaunch, setShowFirstLaunch] = useState(false);
  const [showWhatsNew, setShowWhatsNew] = useState(false);
  const [showAbout, setShowAbout] = useState(false);
  const [showLicenses, setShowLicenses] = useState(false);
  const [showFeedback, setShowFeedback] = useState(false);
  const [snackbar, setSnackbar] = useState<string | null>(null);

  const menuRef = useRef<HTMLDivElement>(null);
  const snackTimerRef = useRef<number | null>(null);

  const triggerSnackbar = (msg: string) => {
    setSnackbar(msg);
    if (snackTimerRef.current) window.clearTimeout(snackTimerRef.current);
    snackTimerRef.current = window.setTimeout(() => setSnackbar(null), 4000);
  };

  useEffect(() => {
    const root = document.documentElement;
    if (darkMode) root.classList.add('dark');
    else root.classList.remove('dark');
    appSettings.setSavedTheme(darkMode ? 'dark' : 'light');
  }, [darkMode]);

  useEffect(() => {
    const handleOutsideClick = (e: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
        setMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutsideClick);
    return () => document.removeEventListener('mousedown', handleOutsideClick);
  }, []);

  const loadCPUInfo = async (profileId?: string) => {
    setLoading(true);
    const info = await getCPUInfo(profileId);
    setCpuInfo(info);
    setMinPercentage(info.minPercentage);
    setMaxPercentage(info.maxPercentage);
    setLoading(false);
  };

  useEffect(() => {
    loadCPUInfo();

    if (appSettings.isFirstLaunch()) {
      setShowFirstLaunch(true);
    } else if (appSettings.shouldShowWhatsNew()) {
      setShowWhatsNew(true);
    }
  }, []);

  const handleCloseFirstLaunch = () => {
    appSettings.markFirstLaunchDone();
    setShowFirstLaunch(false);
    if (appSettings.shouldShowWhatsNew()) {
      setShowWhatsNew(true);
    }
  };

  const handleCloseWhatsNew = () => {
    appSettings.markWhatsNewDone();
    setShowWhatsNew(false);
  };

  const selectedMinFreq = cpuInfo ? calcFrequency(cpuInfo, minPercentage) : null;
  const selectedMaxFreq = cpuInfo ? calcFrequency(cpuInfo, maxPercentage) : null;

  const handleChangeMinSlider = (nextPct: number) => {
    const clamped = Math.min(nextPct, maxPercentage);
    setMinPercentage(clamped);
  };

  const handleChangeMaxSlider = (nextPct: number) => {
    const clamped = Math.max(nextPct, minPercentage);
    setMaxPercentage(clamped);
  };

  const handleUpdateSpeed = async () => {
    if (!cpuInfo || selectedMinFreq == null || selectedMaxFreq == null) {
      triggerSnackbar('Cannot update speed: CPU info is Unknown.');
      return;
    }
    setApplying(true);
    const res = await setCPUSpeed(cpuInfo, selectedMinFreq, selectedMaxFreq);
    setCpuInfo(res.state);
    setMinPercentage(res.state.minPercentage);
    setMaxPercentage(res.state.maxPercentage);
    setApplying(false);
    triggerSnackbar(res.message);
  };

  const handleShare = async () => {
    setMenuOpen(false);
    const shareText =
      'CPUSpeed - Set CPUSpeed for some rooted android devices: https://github.com/HenryQuan/CPUSpeed';
    if (isAndroidNative() && window.AndroidCPU?.shareApp) {
      window.AndroidCPU.shareApp(shareText);
      return;
    }
    if (navigator.share) {
      try {
        await navigator.share({
          title: 'CPUSpeed',
          text: 'Set CPUSpeed for some rooted android devices',
          url: 'https://github.com/HenryQuan/CPUSpeed',
        });
        return;
      } catch {
        // fallback to clipboard
      }
    }
    try {
      await navigator.clipboard.writeText(shareText);
      triggerSnackbar('Share link copied to clipboard.');
    } catch {
      triggerSnackbar('Share: https://github.com/HenryQuan/CPUSpeed');
    }
  };

  const isUnavailable =
    !cpuInfo || cpuInfo.minFrequency == null || cpuInfo.maxFrequency == null;

  const hasUnsavedChanges =
    !isUnavailable &&
    (selectedMinFreq !== cpuInfo?.currMinFrequency ||
      selectedMaxFreq !== cpuInfo?.currMaxFrequency);

  return (
    <div className="min-h-screen flex flex-col bg-[#fafafa] dark:bg-[#121212] text-neutral-900 dark:text-neutral-100 transition-colors">
      {/* Material AppBar */}
      <header className="sticky top-0 z-30 bg-[#008577] dark:bg-[#1f1f1f] text-white shadow-md">
        <div className="max-w-xl mx-auto px-4 h-14 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <img
              src="./ic_launcher_round.png"
              alt="CPUSpeed"
              className="w-7 h-7 rounded-full"
            />
            <h1 className="text-lg font-medium tracking-wide">CPUSpeed</h1>
          </div>

          <div className="flex items-center gap-1">
            <button
              type="button"
              onClick={() => setDarkMode((prev) => !prev)}
              aria-label="Toggle dark theme"
              className="p-2 rounded-full hover:bg-white/15 transition-colors cursor-pointer"
              title={darkMode ? 'Switch to light theme' : 'Switch to dark theme'}
            >
              {darkMode ? <Sun className="w-5 h-5" /> : <Moon className="w-5 h-5" />}
            </button>

            <div className="relative" ref={menuRef}>
              <button
                type="button"
                onClick={() => setMenuOpen((prev) => !prev)}
                aria-label="More options"
                className="p-2 rounded-full hover:bg-white/15 transition-colors cursor-pointer"
              >
                <MoreVertical className="w-5 h-5" />
              </button>

              {menuOpen && (
                <div className="absolute right-0 mt-1 w-44 rounded bg-white dark:bg-[#2b2b2b] text-neutral-800 dark:text-neutral-100 shadow-lg py-1 z-40 border border-neutral-200 dark:border-neutral-700">
                  <button
                    type="button"
                    onClick={handleShare}
                    className="w-full px-4 py-2.5 text-left text-sm flex items-center gap-3 hover:bg-neutral-100 dark:hover:bg-neutral-700/60 cursor-pointer"
                  >
                    <Share2 className="w-4 h-4 text-neutral-500 dark:text-neutral-400" />
                    Share
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setMenuOpen(false);
                      setShowFeedback(true);
                    }}
                    className="w-full px-4 py-2.5 text-left text-sm flex items-center gap-3 hover:bg-neutral-100 dark:hover:bg-neutral-700/60 cursor-pointer"
                  >
                    <MessageSquare className="w-4 h-4 text-neutral-500 dark:text-neutral-400" />
                    Feedback
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setMenuOpen(false);
                      setShowAbout(true);
                    }}
                    className="w-full px-4 py-2.5 text-left text-sm flex items-center gap-3 hover:bg-neutral-100 dark:hover:bg-neutral-700/60 cursor-pointer"
                  >
                    <Info className="w-4 h-4 text-neutral-500 dark:text-neutral-400" />
                    About
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 w-full max-w-xl mx-auto px-4 py-5 space-y-4">
        {/* Device Info / Simulation notice & Device selector */}
        <div className="rounded-lg bg-white dark:bg-[#1e1e1e] shadow-sm border border-neutral-200/80 dark:border-neutral-800 p-4 space-y-3">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2 text-sm font-medium text-neutral-700 dark:text-neutral-200">
              <Cpu className="w-4 h-4 text-[#008577] dark:text-[#03dac6]" />
              <span>
                {isAndroidNative()
                  ? 'Android CPU Governor Sysfs'
                  : 'Device Profile (Simulated Root Sysfs)'}
              </span>
            </div>
            <button
              type="button"
              onClick={() =>
                loadCPUInfo(isAndroidNative() ? undefined : cpuInfo?.deviceProfile)
              }
              className="inline-flex items-center gap-1 text-xs font-medium text-[#008577] dark:text-[#03dac6] hover:underline cursor-pointer"
            >
              <RefreshCw className="w-3.5 h-3.5" /> Refresh
            </button>
          </div>

          {!isAndroidNative() && (
            <select
              value={cpuInfo?.deviceProfile ?? 'sd865'}
              onChange={(e) => loadCPUInfo(e.target.value)}
              aria-label="Select simulated Android device profile"
              className="w-full rounded border border-neutral-300 dark:border-neutral-700 bg-neutral-50 dark:bg-[#262626] px-3 py-2 text-sm text-neutral-800 dark:text-neutral-100 focus:outline-none focus:border-[#008577] dark:focus:border-[#03dac6]"
            >
              {DEVICE_PROFILES.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.label}
                </option>
              ))}
            </select>
          )}

          <p className="text-xs text-neutral-500 dark:text-neutral-400">
            {isAndroidNative() ? (
              <>
                Reading &amp; writing{' '}
                <code>/sys/devices/system/cpu/cpu0/cpufreq</code> via root (
                <strong className="text-neutral-700 dark:text-neutral-200">
                  {cpuInfo?.logicalCores ?? '...'}
                </strong>{' '}
                CPU cores detected).
              </>
            ) : (
              <>
                Web runtime cannot write to Android kernel files (
                <code>/sys/devices/system/cpu/cpu0/cpufreq</code>). Browser
                reports{' '}
                <strong className="text-neutral-700 dark:text-neutral-200">
                  {cpuInfo?.logicalCores ?? '...'}
                </strong>{' '}
                logical CPU cores; frequency changes are persisted locally.
              </>
            )}
          </p>
        </div>

        {/* Current CPU Info Card */}
        <section className="rounded-lg bg-white dark:bg-[#1e1e1e] shadow-sm border border-neutral-200/80 dark:border-neutral-800 p-5">
          <h2 className="text-xs font-semibold uppercase tracking-wider text-neutral-500 dark:text-neutral-400 mb-3">
            Current CPU Frequency
          </h2>

          {loading ? (
            <div className="py-6 text-center text-sm text-neutral-500 dark:text-neutral-400">
              Loading CPU info...
            </div>
          ) : (
            <div className="grid grid-cols-2 gap-4">
              <div className="rounded bg-neutral-50 dark:bg-[#262626] p-3.5">
                <div className="text-xs text-neutral-500 dark:text-neutral-400">
                  Min (min_curr)
                </div>
                <div className="mt-1 text-lg font-semibold tabular-nums">
                  {formatKHz(cpuInfo?.currMinFrequency ?? null)}
                </div>
                <div className="mt-1 text-xs text-neutral-400 dark:text-neutral-500">
                  HW Min: {formatKHz(cpuInfo?.minFrequency ?? null)}
                </div>
              </div>

              <div className="rounded bg-neutral-50 dark:bg-[#262626] p-3.5">
                <div className="text-xs text-neutral-500 dark:text-neutral-400">
                  Max (max_curr)
                </div>
                <div className="mt-1 text-lg font-semibold tabular-nums">
                  {formatKHz(cpuInfo?.currMaxFrequency ?? null)}
                </div>
                <div className="mt-1 text-xs text-neutral-400 dark:text-neutral-500">
                  HW Max: {formatKHz(cpuInfo?.maxFrequency ?? null)}
                </div>
              </div>
            </div>
          )}
        </section>

        {/* Frequency Sliders Card (SliderRow) */}
        <section className="rounded-lg bg-white dark:bg-[#1e1e1e] shadow-sm border border-neutral-200/80 dark:border-neutral-800 p-5">
          <h2 className="text-xs font-semibold uppercase tracking-wider text-neutral-500 dark:text-neutral-400 mb-2">
            Set Frequency Range
          </h2>

          <div className="divide-y divide-neutral-200/70 dark:divide-neutral-800">
            <SliderRow
              label="Min"
              percentage={minPercentage}
              frequency={selectedMinFreq}
              disabled={isUnavailable || loading}
              onChange={handleChangeMinSlider}
            />
            <SliderRow
              label="Max"
              percentage={maxPercentage}
              frequency={selectedMaxFreq}
              disabled={isUnavailable || loading}
              onChange={handleChangeMaxSlider}
            />
          </div>

          <div className="mt-5 flex items-center justify-end gap-3">
            <button
              type="button"
              onClick={() => {
                if (!cpuInfo) return;
                setMinPercentage(cpuInfo.minPercentage);
                setMaxPercentage(cpuInfo.maxPercentage);
              }}
              disabled={!hasUnsavedChanges || isUnavailable}
              className="px-4 py-2 rounded text-sm font-medium uppercase tracking-wide text-neutral-600 dark:text-neutral-300 hover:bg-neutral-500/10 disabled:opacity-40 transition-colors cursor-pointer disabled:cursor-not-allowed"
            >
              Reset
            </button>
            <button
              type="button"
              onClick={handleUpdateSpeed}
              disabled={isUnavailable || loading || applying}
              className="inline-flex items-center gap-2 px-5 py-2.5 rounded shadow-sm text-sm font-medium uppercase tracking-wide bg-[#008577] hover:bg-[#006e63] dark:bg-[#03dac6] dark:hover:bg-[#00c4b4] text-white dark:text-black disabled:opacity-40 transition-colors cursor-pointer disabled:cursor-not-allowed"
            >
              <Check className="w-4 h-4" />
              {applying ? 'Applying...' : 'Apply'}
            </button>
          </div>
        </section>
      </main>

      {/* Material SnackBar */}
      {snackbar && (
        <div className="fixed bottom-4 left-1/2 -translate-x-1/2 z-40 w-[calc(100%-2rem)] max-w-md">
          <div className="flex items-center justify-between gap-4 rounded bg-[#323232] text-white px-4 py-3 text-sm shadow-lg">
            <span>{snackbar}</span>
            <button
              type="button"
              onClick={() => setSnackbar(null)}
              className="text-xs font-semibold uppercase tracking-wide text-[#03dac6] hover:opacity-80 cursor-pointer shrink-0"
            >
              Dismiss
            </button>
          </div>
        </div>
      )}

      {/* Dialogs */}
      <FirstLaunchDialog
        open={showFirstLaunch}
        onClose={handleCloseFirstLaunch}
      />
      <WhatsNewDialog open={showWhatsNew} onClose={handleCloseWhatsNew} />
      <AboutDialog
        open={showAbout}
        onClose={() => setShowAbout(false)}
        onOpenLicenses={() => {
          setShowAbout(false);
          setShowLicenses(true);
        }}
      />
      <LicensesDialog
        open={showLicenses}
        onClose={() => setShowLicenses(false)}
      />
      <FeedbackDialog
        open={showFeedback}
        onClose={() => setShowFeedback(false)}
        onSubmit={() => {
          triggerSnackbar('Thank you for your feedback!');
        }}
      />
    </div>
  );
}

export default App;
