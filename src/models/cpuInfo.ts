export interface PolicyDetail {
  name: string;
  path: string;
  cpus: string;
  minFreq: number | null;
  maxFreq: number | null;
  currMin: number | null;
  currMax: number | null;
}

export interface GpuInfoState {
  supported: boolean;
  name: string;
  minFrequency: number | null;
  maxFrequency: number | null;
  currFrequency: number | null;
  availableFrequencies?: number[];
}

export interface CPUInfoState {
  minFrequency: number | null;
  maxFrequency: number | null;
  currMinFrequency: number | null;
  currMaxFrequency: number | null;
  minPercentage: number;
  maxPercentage: number;
  logicalCores: number;
  deviceProfile: string;
  clusterLines: string[];
  availableFrequencies?: number[];
  policies?: PolicyDetail[];
  gpu?: GpuInfoState;
}

export function diffFrequency(info: Pick<CPUInfoState, 'minFrequency' | 'maxFrequency'>): number {
  if (info.minFrequency == null || info.maxFrequency == null) return 0;
  return Math.max(0, info.maxFrequency - info.minFrequency);
}

export function calcFrequency(
  info: Pick<CPUInfoState, 'minFrequency' | 'maxFrequency' | 'availableFrequencies'>,
  percentage: number,
  stepKHz = 50000
): number | null {
  if (info.minFrequency == null || info.maxFrequency == null) return null;
  const clamped = Math.min(1, Math.max(0, percentage));
  if (clamped <= 0.001) return info.minFrequency;
  if (clamped >= 0.999) return info.maxFrequency;

  const target = info.minFrequency + diffFrequency(info) * clamped;

  if (info.availableFrequencies && info.availableFrequencies.length >= 2) {
    let closest = info.availableFrequencies[0];
    let bestDist = Math.abs(target - closest);
    for (let i = 1; i < info.availableFrequencies.length; i++) {
      const f = info.availableFrequencies[i];
      const d = Math.abs(target - f);
      if (d < bestDist) {
        bestDist = d;
        closest = f;
      }
    }
    return Math.min(info.maxFrequency, Math.max(info.minFrequency, closest));
  }

  const snapped = Math.round(target / stepKHz) * stepKHz;
  return Math.min(info.maxFrequency, Math.max(info.minFrequency, snapped));
}

export function calcCurrentPercent(
  minFreq: number | null,
  maxFreq: number | null,
  currentFreq: number | null
): number {
  if (minFreq == null || maxFreq == null || currentFreq == null) return 0;
  const diff = maxFreq - minFreq;
  if (diff <= 0) return 0;
  return Math.min(1, Math.max(0, (currentFreq - minFreq) / diff));
}

export function formatKHz(freq: number | null): string {
  if (freq == null || Number.isNaN(freq)) return 'Unknown';
  return `${freq} KHz`;
}

export function formatGpuMHz(freqKHz: number | null): string {
  if (freqKHz == null || Number.isNaN(freqKHz)) return 'Unknown';
  return `${Math.round(freqKHz / 1000)} MHz`;
}

export function formatGHzCluster(count: number, freqKHz: number): string {
  const ghz = (freqKHz / 1_000_000).toFixed(2).replace('.', ',');
  return `${count} x ${ghz} GHz`;
}
