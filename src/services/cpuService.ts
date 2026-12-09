import { CPUInfoState, GpuInfoState, PolicyDetail, calcCurrentPercent, formatGHzCluster } from '../models/cpuInfo';

const CPU_STATE_KEY = 'cpuspeed:simulated_state_v3';

const DEFAULT_FALLBACK_PROFILE = {
  id: 'sd8g2',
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
  } as GpuInfoState,
};

interface AndroidCPUBridge {
  getCPUInfo: () => string;
  getPreloadedCPUInfo?: () => string;
  scanCPUCores?: () => string;
  setSpeed: (minFreq: number, maxFreq: number) => string;
  setSpeedWithGpu?: (minFreq: number, maxFreq: number, gpuFreq: number) => string;
  callAsync?: (requestId: string, action: string, payloadJson: string) => void;
}

declare global {
  interface Window {
    AndroidCPU?: AndroidCPUBridge;
    __onAndroidCpuResult?: (requestId: string, responseJson: string) => void;
  }
}

export function isAndroidNative(): boolean {
  return typeof window !== 'undefined' && typeof window.AndroidCPU !== 'undefined';
}

export function getInitialCPUInfoSync(): CPUInfoState | null {
  const logicalCores =
    typeof navigator !== 'undefined' && navigator.hardwareConcurrency
      ? navigator.hardwareConcurrency
      : 8;

  if (isAndroidNative()) {
    try {
      const raw = window.AndroidCPU!.getPreloadedCPUInfo?.();
      if (raw && raw.length > 2) {
        return parseNativePayload(raw, logicalCores);
      }
    } catch {
      // fall through
    }
    return null;
  }

  try {
    const raw = localStorage.getItem(CPU_STATE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as CPUInfoState;
      return { ...parsed, logicalCores };
    }
  } catch {
    // ignore
  }
  return null;
}

const pendingNativeRequests = new Map<string, (responseJson: string) => void>();
let nativeReqCounter = 0;

if (typeof window !== 'undefined') {
  window.__onAndroidCpuResult = (requestId: string, responseJson: string) => {
    const resolver = pendingNativeRequests.get(requestId);
    if (resolver) {
      pendingNativeRequests.delete(requestId);
      resolver(responseJson);
    }
  };
}

function invokeNativeAsync(
  action: 'getCPUInfo' | 'scanCPUCores' | 'setSpeedWithGpu',
  payload?: Record<string, number>
): Promise<string> {
  const bridge = window.AndroidCPU!;
  if (typeof bridge.callAsync !== 'function') {
    if (action === 'getCPUInfo') return Promise.resolve(bridge.getCPUInfo());
    if (action === 'scanCPUCores') {
      return Promise.resolve(
        bridge.scanCPUCores ? bridge.scanCPUCores() : bridge.getCPUInfo()
      );
    }
    const minFreq = payload?.minFreq ?? 0;
    const maxFreq = payload?.maxFreq ?? 0;
    const gpuFreq = payload?.gpuFreq ?? -1;
    return Promise.resolve(
      bridge.setSpeedWithGpu
        ? bridge.setSpeedWithGpu(minFreq, maxFreq, gpuFreq)
        : bridge.setSpeed(minFreq, maxFreq)
    );
  }

  return new Promise<string>((resolve, reject) => {
    const reqId = `req_${++nativeReqCounter}_${Date.now()}`;
    const timer = window.setTimeout(() => {
      if (pendingNativeRequests.has(reqId)) {
        pendingNativeRequests.delete(reqId);
        reject(new Error('Native bridge timeout'));
      }
    }, 6000);

    pendingNativeRequests.set(reqId, (responseJson: string) => {
      window.clearTimeout(timer);
      resolve(responseJson);
    });

    try {
      bridge.callAsync!(reqId, action, payload ? JSON.stringify(payload) : '{}');
    } catch (err) {
      window.clearTimeout(timer);
      pendingNativeRequests.delete(reqId);
      reject(err);
    }
  });
}

function buildSimulatedClusterLines(
  currMin: number | null,
  currMax: number | null
): string[] {
  return DEFAULT_FALLBACK_PROFILE.clusters.map((c) => {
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
      const raw = await invokeNativeAsync('scanCPUCores');
      return parseNativePayload(raw, logicalCores);
    } catch {
      // fall through
    }
  }

  const info = await getCPUInfo();
  let coreOffset = 0;
  const policies: PolicyDetail[] = DEFAULT_FALLBACK_PROFILE.clusters.map((c) => {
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
      minFreq: DEFAULT_FALLBACK_PROFILE.minFrequency,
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

export async function getCPUInfo(): Promise<CPUInfoState> {
  const logicalCores =
    typeof navigator !== 'undefined' && navigator.hardwareConcurrency
      ? navigator.hardwareConcurrency
      : 8;

  if (isAndroidNative()) {
    try {
      const raw = await invokeNativeAsync('getCPUInfo');
      return parseNativePayload(raw, logicalCores);
    } catch {
      // fallback
    }
  }

  try {
    const raw = localStorage.getItem(CPU_STATE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as CPUInfoState;
      return {
        ...parsed,
        logicalCores,
      };
    }
  } catch {
    // fallback
  }

  const state: CPUInfoState = {
    minFrequency: DEFAULT_FALLBACK_PROFILE.minFrequency,
    maxFrequency: DEFAULT_FALLBACK_PROFILE.maxFrequency,
    currMinFrequency: DEFAULT_FALLBACK_PROFILE.defaultCurrMin,
    currMaxFrequency: DEFAULT_FALLBACK_PROFILE.defaultCurrMax,
    minPercentage: calcCurrentPercent(
      DEFAULT_FALLBACK_PROFILE.minFrequency,
      DEFAULT_FALLBACK_PROFILE.maxFrequency,
      DEFAULT_FALLBACK_PROFILE.defaultCurrMin
    ),
    maxPercentage: calcCurrentPercent(
      DEFAULT_FALLBACK_PROFILE.minFrequency,
      DEFAULT_FALLBACK_PROFILE.maxFrequency,
      DEFAULT_FALLBACK_PROFILE.defaultCurrMax
    ),
    logicalCores,
    deviceProfile: DEFAULT_FALLBACK_PROFILE.id,
    clusterLines: buildSimulatedClusterLines(
      DEFAULT_FALLBACK_PROFILE.defaultCurrMin,
      DEFAULT_FALLBACK_PROFILE.defaultCurrMax
    ),
    gpu: DEFAULT_FALLBACK_PROFILE.gpu,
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
      const raw = await invokeNativeAsync('setSpeedWithGpu', {
        minFreq: clampedMin,
        maxFreq: clampedMax,
        gpuFreq: clampedGpu ?? -1,
      });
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
    clusterLines: buildSimulatedClusterLines(clampedMin, clampedMax),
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
