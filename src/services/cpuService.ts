import { CPUInfoState, calcCurrentPercent } from '../models/cpuInfo';

const FIRST_LAUNCH_KEY = 'cpuspeed:firstlaunch';
const WHATS_NEW_KEY = 'cpuspeed:1.0.9';
const THEME_KEY = 'cpuspeed:theme';
const CPU_STATE_KEY = 'cpuspeed:simulated_state';

export interface DeviceProfile {
  id: string;
  label: string;
  minFrequency: number | null;
  maxFrequency: number | null;
  defaultCurrMin: number | null;
  defaultCurrMax: number | null;
}

export const DEVICE_PROFILES: DeviceProfile[] = [
  {
    id: 'sd865',
    label: 'Snapdragon 865 (Rooted Android)',
    minFrequency: 300000,
    maxFrequency: 2841600,
    defaultCurrMin: 300000,
    defaultCurrMax: 2419200,
  },
  {
    id: 'sd730g',
    label: 'Snapdragon 730G (Rooted Android)',
    minFrequency: 300000,
    maxFrequency: 2208000,
    defaultCurrMin: 576000,
    defaultCurrMax: 1804800,
  },
  {
    id: 'helio_g90t',
    label: 'MediaTek Helio G90T (Rooted Android)',
    minFrequency: 500000,
    maxFrequency: 2050000,
    defaultCurrMin: 500000,
    defaultCurrMax: 2050000,
  },
  {
    id: 'unknown',
    label: 'Unrooted / Unsupported Device',
    minFrequency: null,
    maxFrequency: null,
    defaultCurrMin: null,
    defaultCurrMax: null,
  },
];

export const appSettings = {
  isFirstLaunch(): boolean {
    try {
      return localStorage.getItem(FIRST_LAUNCH_KEY) !== 'false';
    } catch {
      return true;
    }
  },
  markFirstLaunchDone(): void {
    try {
      localStorage.setItem(FIRST_LAUNCH_KEY, 'false');
    } catch {
      // ignore storage failure
    }
  },
  shouldShowWhatsNew(): boolean {
    try {
      return localStorage.getItem(WHATS_NEW_KEY) !== 'false';
    } catch {
      return true;
    }
  },
  markWhatsNewDone(): void {
    try {
      localStorage.setItem(WHATS_NEW_KEY, 'false');
    } catch {
      // ignore storage failure
    }
  },
  getSavedTheme(): 'light' | 'dark' | null {
    try {
      const val = localStorage.getItem(THEME_KEY);
      return val === 'light' || val === 'dark' ? val : null;
    } catch {
      return null;
    }
  },
  setSavedTheme(theme: 'light' | 'dark'): void {
    try {
      localStorage.setItem(THEME_KEY, theme);
    } catch {
      // ignore storage failure
    }
  },
};

interface AndroidCPUBridge {
  getCPUInfo: () => string;
  setSpeed: (minFreq: number, maxFreq: number) => string;
  shareApp?: (text: string) => void;
}

declare global {
  interface Window {
    AndroidCPU?: AndroidCPUBridge;
  }
}

export function isAndroidNative(): boolean {
  return typeof window !== 'undefined' && typeof window.AndroidCPU !== 'undefined';
}

export async function getCPUInfo(profileId?: string): Promise<CPUInfoState> {
  const logicalCores =
    typeof navigator !== 'undefined' && navigator.hardwareConcurrency
      ? navigator.hardwareConcurrency
      : 8;

  if (isAndroidNative() && !profileId) {
    try {
      const raw = window.AndroidCPU!.getCPUInfo();
      const parsed = JSON.parse(raw) as {
        minFrequency: number | null;
        maxFrequency: number | null;
        currMinFrequency: number | null;
        currMaxFrequency: number | null;
        cores?: number;
      };
      return {
        minFrequency: parsed.minFrequency,
        maxFrequency: parsed.maxFrequency,
        currMinFrequency: parsed.currMinFrequency,
        currMaxFrequency: parsed.currMaxFrequency,
        minPercentage: calcCurrentPercent(
          parsed.minFrequency,
          parsed.maxFrequency,
          parsed.currMinFrequency
        ),
        maxPercentage: calcCurrentPercent(
          parsed.minFrequency,
          parsed.maxFrequency,
          parsed.currMaxFrequency
        ),
        logicalCores: parsed.cores ?? logicalCores,
        deviceProfile: 'android_native',
      };
    } catch {
      // fall through to unavailable state if native bridge returns invalid JSON
    }
  }

  try {
    const raw = localStorage.getItem(CPU_STATE_KEY);
    if (raw && !profileId) {
      const parsed = JSON.parse(raw) as CPUInfoState;
      return {
        ...parsed,
        logicalCores,
      };
    }
  } catch {
    // fallback to profile
  }

  const profile =
    DEVICE_PROFILES.find((p) => p.id === (profileId ?? 'sd865')) ?? DEVICE_PROFILES[0];

  const state: CPUInfoState = {
    minFrequency: profile.minFrequency,
    maxFrequency: profile.maxFrequency,
    currMinFrequency: profile.defaultCurrMin,
    currMaxFrequency: profile.defaultCurrMax,
    minPercentage: calcCurrentPercent(
      profile.minFrequency,
      profile.maxFrequency,
      profile.defaultCurrMin
    ),
    maxPercentage: calcCurrentPercent(
      profile.minFrequency,
      profile.maxFrequency,
      profile.defaultCurrMax
    ),
    logicalCores,
    deviceProfile: profile.id,
  };

  try {
    localStorage.setItem(CPU_STATE_KEY, JSON.stringify(state));
  } catch {
    // ignore storage failure
  }

  return state;
}

export async function setCPUSpeed(
  current: CPUInfoState,
  newMinFreq: number,
  newMaxFreq: number
): Promise<{ success: boolean; state: CPUInfoState; message: string }> {
  if (current.minFrequency == null || current.maxFrequency == null) {
    return {
      success: false,
      state: current,
      message: 'Failed to update CPUSpeed: root cpufreq interface unavailable.',
    };
  }

  const clampedMin = Math.max(
    current.minFrequency,
    Math.min(newMinFreq, newMaxFreq)
  );
  const clampedMax = Math.min(
    current.maxFrequency,
    Math.max(newMaxFreq, clampedMin)
  );

  if (isAndroidNative()) {
    try {
      const raw = window.AndroidCPU!.setSpeed(clampedMin, clampedMax);
      const res = JSON.parse(raw) as { success: boolean; message?: string };
      if (!res.success) {
        return {
          success: false,
          state: current,
          message: res.message || 'Failed to apply CPU frequency (root required).',
        };
      }
    } catch {
      return {
        success: false,
        state: current,
        message: 'Native Android bridge error while setting CPU speed.',
      };
    }
  }

  const nextState: CPUInfoState = {
    ...current,
    currMinFrequency: clampedMin,
    currMaxFrequency: clampedMax,
    minPercentage: calcCurrentPercent(
      current.minFrequency,
      current.maxFrequency,
      clampedMin
    ),
    maxPercentage: calcCurrentPercent(
      current.minFrequency,
      current.maxFrequency,
      clampedMax
    ),
  };

  try {
    localStorage.setItem(CPU_STATE_KEY, JSON.stringify(nextState));
  } catch {
    // ignore storage failure
  }

  return {
    success: true,
    state: nextState,
    message: isAndroidNative()
      ? `Applied CPU speed: ${clampedMin.toLocaleString()} - ${clampedMax.toLocaleString()} KHz`
      : `Updated CPU speed: ${clampedMin.toLocaleString()} - ${clampedMax.toLocaleString()} KHz (simulated)`,
  };
}
