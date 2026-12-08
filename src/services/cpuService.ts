import { CPUInfoState, GpuInfoState, PolicyDetail, calcCurrentPercent, formatGHzCluster } from '../models/cpuInfo';

const FIRST_LAUNCH_KEY = 'cpuspeed:firstlaunch';
const WHATS_NEW_KEY = 'cpuspeed:1.0.9';
const THEME_KEY = 'cpuspeed:theme';
const CPU_STATE_KEY = 'cpuspeed:simulated_state_v3';

export interface DeviceProfile {
  id: string;
  label: string;
  minFrequency: number | null;
  maxFrequency: number | null;
  defaultCurrMin: number | null;
  defaultCurrMax: number | null;
  clusters: Array<{ count: number; freqKHz: number }>;
  gpu: GpuInfoState;
}

export const DEVICE_PROFILES: DeviceProfile[] = [
  {
    id: 'sd8g2',
    label: 'Snapdragon 8 Gen 2 (Rooted Android)',
    minFrequency: 307200,
    maxFrequency: 3187200,
    defaultCurrMin: 3187200,
    defaultCurrMax: 3187200,
    clusters: [
      { count: 3, freqKHz: 2020000 },
      { count: 4, freqKHz: 2800000 },
      { count: 1, freqKHz: 3190000 },
    ],
    gpu: {
      supported: true,
      name: 'Adreno (kgsl-3d0)',
      minFrequency: 220000,
      maxFrequency: 680000,
      currFrequency: 680000,
      availableFrequencies: [220000, 315000, 415000, 525000, 591000, 680000],
    },
  },
  {
    id: 'sd865',
    label: 'Snapdragon 865 (Rooted Android)',
    minFrequency: 300000,
    maxFrequency: 2841600,
    defaultCurrMin: 300000,
    defaultCurrMax: 2419200,
    clusters: [
      { count: 4, freqKHz: 1800000 },
      { count: 3, freqKHz: 2420000 },
      { count: 1, freqKHz: 2840000 },
    ],
    gpu: {
      supported: true,
      name: 'Adreno (kgsl-3d0)',
      minFrequency: 305000,
      maxFrequency: 587000,
      currFrequency: 587000,
      availableFrequencies: [305000, 400000, 490000, 587000],
    },
  },
  {
    id: 'helio_g90t',
    label: 'MediaTek Helio G90T (Rooted Android)',
    minFrequency: 500000,
    maxFrequency: 2050000,
    defaultCurrMin: 500000,
    defaultCurrMax: 2050000,
    clusters: [
      { count: 6, freqKHz: 2000000 },
      { count: 2, freqKHz: 2050000 },
    ],
    gpu: {
      supported: true,
      name: 'MediaTek GPU',
      minFrequency: 300000,
      maxFrequency: 800000,
      currFrequency: 800000,
      availableFrequencies: [300000, 450000, 620000, 800000],
    },
  },
  {
    id: 'unknown',
    label: 'Unrooted / Unsupported Device',
    minFrequency: null,
    maxFrequency: null,
    defaultCurrMin: null,
    defaultCurrMax: null,
    clusters: [],
    gpu: {
      supported: false,
      name: '',
      minFrequency: null,
      maxFrequency: null,
      currFrequency: null,
      availableFrequencies: [],
    },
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
      // ignore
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
      // ignore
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
      // ignore
    }
  },
};

interface AndroidCPUBridge {
  getCPUInfo: () => string;
  scanCPUCores?: () => string;
  setSpeed: (minFreq: number, maxFreq: number) => string;
  setSpeedWithGpu?: (minFreq: number, maxFreq: number, gpuFreq: number) => string;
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

function buildSimulatedClusterLines(
  profile: DeviceProfile,
  currMin: number | null,
  currMax: number | null
): string[] {
  if (profile.clusters.length === 0) return [];
  return profile.clusters.map((c) => {
    const capped =
      currMax != null && currMin != null
        ? Math.min(currMax, Math.max(currMin, c.freqKHz))
        : c.freqKHz;
    return formatGHzCluster(c.count, capped);
  });
}

function parseNativePayload(raw: string, fallbackCores: number): CPUInfoState {
  const parsed = JSON.parse(raw) as {
    minFrequency: number | null;
    maxFrequency: number | null;
    currMinFrequency: number | null;
    currMaxFrequency: number | null;
    cores?: number;
    clusterLines?: string[];
    availableFrequencies?: number[];
    policies?: PolicyDetail[];
    gpu?: GpuInfoState;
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
    logicalCores: parsed.cores ?? fallbackCores,
    deviceProfile: 'android_native',
    clusterLines: Array.isArray(parsed.clusterLines) ? parsed.clusterLines : [],
    availableFrequencies: Array.isArray(parsed.availableFrequencies)
      ? parsed.availableFrequencies
      : undefined,
    policies: Array.isArray(parsed.policies) ? parsed.policies : undefined,
    gpu: parsed.gpu,
  };
}

export async function scanCPUCores(): Promise<CPUInfoState> {
  const logicalCores =
    typeof navigator !== 'undefined' && navigator.hardwareConcurrency
      ? navigator.hardwareConcurrency
      : 8;

  if (isAndroidNative()) {
    try {
      const raw = window.AndroidCPU!.scanCPUCores
        ? window.AndroidCPU!.scanCPUCores()
        : window.AndroidCPU!.getCPUInfo();
      return parseNativePayload(raw, logicalCores);
    } catch {
      // fall through
    }
  }

  const info = await getCPUInfo();
  const profile =
    DEVICE_PROFILES.find((p) => p.id === info.deviceProfile) ?? DEVICE_PROFILES[0];
  let coreOffset = 0;
  const policies: PolicyDetail[] = profile.clusters.map((c) => {
    const indices: number[] = [];
    for (let i = 0; i < c.count; i++) {
      indices.push(coreOffset + i);
    }
    const name = `policy${coreOffset}`;
    coreOffset += c.count;
    return {
      name,
      path: `/sys/devices/system/cpu/cpufreq/${name}`,
      cpus: indices.join(' '),
      minFreq: profile.minFrequency,
      maxFreq: c.freqKHz,
      currMin: info.currMinFrequency,
      currMax: info.currMaxFrequency != null ? Math.min(c.freqKHz, info.currMaxFrequency) : c.freqKHz,
    };
  });
  return {
    ...info,
    policies,
  };
}

export async function getCPUInfo(profileId?: string): Promise<CPUInfoState> {
  const logicalCores =
    typeof navigator !== 'undefined' && navigator.hardwareConcurrency
      ? navigator.hardwareConcurrency
      : 8;

  if (isAndroidNative() && !profileId) {
    try {
      const raw = window.AndroidCPU!.getCPUInfo();
      return parseNativePayload(raw, logicalCores);
    } catch {
      // fallback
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
    // fallback
  }

  const profile =
    DEVICE_PROFILES.find((p) => p.id === (profileId ?? 'sd8g2')) ?? DEVICE_PROFILES[0];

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
    clusterLines: buildSimulatedClusterLines(
      profile,
      profile.defaultCurrMin,
      profile.defaultCurrMax
    ),
    gpu: profile.gpu,
  };

  try {
    localStorage.setItem(CPU_STATE_KEY, JSON.stringify(state));
  } catch {
    // ignore
  }

  return state;
}

export async function setCPUSpeed(
  current: CPUInfoState,
  newMinFreq: number,
  newMaxFreq: number,
  newGpuFreq?: number | null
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

  let clampedGpu: number | null = null;
  if (
    newGpuFreq != null &&
    current.gpu?.supported &&
    current.gpu.minFrequency != null &&
    current.gpu.maxFrequency != null
  ) {
    clampedGpu = Math.min(
      current.gpu.maxFrequency,
      Math.max(current.gpu.minFrequency, newGpuFreq)
    );
  }

  if (isAndroidNative()) {
    try {
      const bridge = window.AndroidCPU!;
      const raw =
        bridge.setSpeedWithGpu != null
          ? bridge.setSpeedWithGpu(clampedMin, clampedMax, clampedGpu ?? -1)
          : bridge.setSpeed(clampedMin, clampedMax);
      const res = JSON.parse(raw) as {
        success: boolean;
        message?: string;
        clusterLines?: string[];
        gpuFreq?: number;
      };
      if (!res.success) {
        return {
          success: false,
          state: current,
          message: res.message || 'Failed to apply CPU frequency (root required).',
        };
      }
      const updatedClusters =
        Array.isArray(res.clusterLines) && res.clusterLines.length > 0
          ? res.clusterLines
          : current.clusterLines;
      const updatedGpu =
        current.gpu?.supported
          ? {
              ...current.gpu,
              currFrequency:
                typeof res.gpuFreq === 'number'
                  ? res.gpuFreq
                  : clampedGpu ?? current.gpu.currFrequency,
            }
          : current.gpu;
      const nextNativeState: CPUInfoState = {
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
        clusterLines: updatedClusters,
        gpu: updatedGpu,
      };
      return {
        success: true,
        state: nextNativeState,
        message: `Applied CPU speed: ${clampedMin} - ${clampedMax} KHz`,
      };
    } catch {
      return {
        success: false,
        state: current,
        message: 'Native Android bridge error while setting CPU speed.',
      };
    }
  }

  const profile =
    DEVICE_PROFILES.find((p) => p.id === current.deviceProfile) ?? DEVICE_PROFILES[0];

  const nextGpu =
    current.gpu?.supported
      ? {
          ...current.gpu,
          currFrequency: clampedGpu ?? current.gpu.currFrequency,
        }
      : current.gpu;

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
    clusterLines: buildSimulatedClusterLines(profile, clampedMin, clampedMax),
    gpu: nextGpu,
  };

  try {
    localStorage.setItem(CPU_STATE_KEY, JSON.stringify(nextState));
  } catch {
    // ignore
  }

  return {
    success: true,
    state: nextState,
    message: `Updated CPU speed: ${clampedMin} - ${clampedMax} KHz`,
  };
}
