import { useEffect, useRef, useState } from 'react';
import {
  MoreVertical,
  Save,
  Sun,
  Moon,
  RefreshCw,
  Share2,
  MessageSquare,
  Info,
  Cpu,
} from 'lucide-react';
import { CPUInfoState, calcFrequency } from './models/cpuInfo';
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
    return true;
  });

  const [menuOpen, setMenuOpen] = useState(false);
  const [showProfilePicker, setShowProfilePicker] = useState(false);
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
    setMinPercentage(Math.min(nextPct, maxPercentage));
  };

  const handleChangeMaxSlider = (nextPct: number) => {
    setMaxPercentage(Math.max(nextPct, minPercentage));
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

  return (
    <div className="min-h-screen flex flex-col bg-[#fafafa] dark:bg-[#303030] text-neutral-900 dark:text-neutral-100 transition-colors">
      {/* Minimal AppBar matching screenshot 1 */}
      <header className="sticky top-0 z-30 bg-[#008577] dark:bg-[#212121] text-white shadow-md">
        <div className="w-full px-5 h-14 flex items-center justify-between">
          <h1 className="text-[20px] font-medium tracking-wide">CPUSpeed</h1>

          <div className="relative" ref={menuRef}>
            <button
              type="button"
              onClick={() => setMenuOpen((prev) => !prev)}
              aria-label="More options"
              className="p-2 -mr-2 rounded-full hover:bg-white/10 transition-colors cursor-pointer"
            >
              <MoreVertical className="w-5 h-5" />
            </button>

            {menuOpen && (
              <div className="absolute right-0 mt-1 w-48 rounded bg-white dark:bg-[#424242] text-neutral-800 dark:text-neutral-100 shadow-xl py-1 z-40">
                <button
                  type="button"
                  onClick={() => {
                    setMenuOpen(false);
                    setDarkMode((prev) => !prev);
                  }}
                  className="w-full px-4 py-2.5 text-left text-sm flex items-center gap-3 hover:bg-neutral-100 dark:hover:bg-white/10 cursor-pointer"
                >
                  {darkMode ? (
                    <Sun className="w-4 h-4 text-neutral-400" />
                  ) : (
                    <Moon className="w-4 h-4 text-neutral-500" />
                  )}
                  {darkMode ? 'Light Theme' : 'Dark Theme'}
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setMenuOpen(false);
                    loadCPUInfo(
                      isAndroidNative() ? undefined : cpuInfo?.deviceProfile
                    );
                  }}
                  className="w-full px-4 py-2.5 text-left text-sm flex items-center gap-3 hover:bg-neutral-100 dark:hover:bg-white/10 cursor-pointer"
                >
                  <RefreshCw className="w-4 h-4 text-neutral-500 dark:text-neutral-400" />
                  Refresh
                </button>
                {!isAndroidNative() && (
                  <button
                    type="button"
                    onClick={() => {
                      setMenuOpen(false);
                      setShowProfilePicker(true);
                    }}
                    className="w-full px-4 py-2.5 text-left text-sm flex items-center gap-3 hover:bg-neutral-100 dark:hover:bg-white/10 cursor-pointer"
                  >
                    <Cpu className="w-4 h-4 text-neutral-500 dark:text-neutral-400" />
                    Device Profile
                  </button>
                )}
                <button
                  type="button"
                  onClick={handleShare}
                  className="w-full px-4 py-2.5 text-left text-sm flex items-center gap-3 hover:bg-neutral-100 dark:hover:bg-white/10 cursor-pointer"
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
                  className="w-full px-4 py-2.5 text-left text-sm flex items-center gap-3 hover:bg-neutral-100 dark:hover:bg-white/10 cursor-pointer"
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
                  className="w-full px-4 py-2.5 text-left text-sm flex items-center gap-3 hover:bg-neutral-100 dark:hover:bg-white/10 cursor-pointer"
                >
                  <Info className="w-4 h-4 text-neutral-500 dark:text-neutral-400" />
                  About
                </button>
              </div>
            )}
          </div>
        </div>
      </header>

      {/* Centered Body matching screenshot 1 */}
      <main className="flex-1 w-full max-w-md mx-auto px-5 pb-24 flex flex-col items-center justify-center">
        {loading ? (
          <div className="text-sm text-neutral-500 dark:text-neutral-300">
            Loading CPU info...
          </div>
        ) : (
          <div className="w-full space-y-5">
            {/* Max first, then Min — matching screenshot 1 */}
            <SliderRow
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
              label="Min"
              percentage={minPercentage}
              frequency={selectedMinFreq}
              minFreq={cpuInfo?.minFrequency ?? null}
              maxFreq={cpuInfo?.maxFrequency ?? null}
              availableFrequencies={cpuInfo?.availableFrequencies}
              disabled={isUnavailable}
              onChange={handleChangeMinSlider}
            />

            {/* Centered cluster frequency summary matching screenshot 1 */}
            <div className="pt-2 text-center space-y-0.5 text-[15px] leading-snug text-neutral-700 dark:text-neutral-200 tabular-nums">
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

      {/* Bottom Centered Pink Save FAB matching screenshot 1 */}
      <div className="fixed bottom-6 left-1/2 -translate-x-1/2 z-30">
        <button
          type="button"
          onClick={handleUpdateSpeed}
          disabled={isUnavailable || loading || applying}
          aria-label="Save CPU speed"
          title="Save CPU speed"
          className="w-14 h-14 rounded-full bg-[#e91e63] hover:bg-[#d81b60] active:scale-95 text-white shadow-[0_6px_16px_rgba(0,0,0,0.45)] flex items-center justify-center disabled:opacity-45 transition-all cursor-pointer disabled:cursor-not-allowed"
        >
          <Save className="w-6 h-6" />
        </button>
      </div>

      {/* Material SnackBar */}
      {snackbar && (
        <div className="fixed bottom-24 left-1/2 -translate-x-1/2 z-40 w-[calc(100%-2rem)] max-w-md">
          <div className="flex items-center justify-between gap-4 rounded bg-[#323232] text-white px-4 py-3 text-sm shadow-lg">
            <span>{snackbar}</span>
            <button
              type="button"
              onClick={() => setSnackbar(null)}
              className="text-xs font-semibold uppercase tracking-wide text-[#e91e63] hover:opacity-80 cursor-pointer shrink-0"
            >
              Dismiss
            </button>
          </div>
        </div>
      )}

      {/* Simulated Device Profile Modal (web mode only) */}
      {showProfilePicker && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/55 p-4"
          onClick={() => setShowProfilePicker(false)}
        >
          <div
            className="w-full max-w-sm rounded bg-white dark:bg-[#2b2b2b] text-neutral-900 dark:text-neutral-100 shadow-2xl p-5 space-y-3"
            onClick={(e) => e.stopPropagation()}
          >
            <h2 className="text-base font-medium">Simulated Device Profile</h2>
            <div className="space-y-1.5">
              {DEVICE_PROFILES.map((p) => (
                <button
                  key={p.id}
                  type="button"
                  onClick={() => {
                    setShowProfilePicker(false);
                    loadCPUInfo(p.id);
                  }}
                  className={`w-full text-left px-3 py-2.5 rounded text-sm transition-colors cursor-pointer ${
                    cpuInfo?.deviceProfile === p.id
                      ? 'bg-[#e91e63]/15 text-[#e91e63] font-medium'
                      : 'hover:bg-neutral-100 dark:hover:bg-white/10'
                  }`}
                >
                  {p.label}
                </button>
              ))}
            </div>
            <div className="flex justify-end pt-1">
              <button
                type="button"
                onClick={() => setShowProfilePicker(false)}
                className="px-4 py-1.5 text-sm font-medium uppercase text-[#e91e63] cursor-pointer"
              >
                Close
              </button>
            </div>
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
