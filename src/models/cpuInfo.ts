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
}

export function diffFrequency(info: Pick<CPUInfoState, 'minFrequency' | 'maxFrequency'>): number {
  if (info.minFrequency == null || info.maxFrequency == null) return 0;
  return Math.max(0, info.maxFrequency - info.minFrequency);
}

export function calcFrequency(
  info: Pick<CPUInfoState, 'minFrequency' | 'maxFrequency'>,
  percentage: number,
  stepKHz = 50000
): number | null {
  if (info.minFrequency == null || info.maxFrequency == null) return null;
  const clamped = Math.min(1, Math.max(0, percentage));
  const raw = info.minFrequency + diffFrequency(info) * clamped;
  const snapped = Math.round(raw / stepKHz) * stepKHz;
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

export function formatGHzCluster(count: number, freqKHz: number): string {
  const ghz = (freqKHz / 1_000_000).toFixed(2).replace('.', ',');
  return `${count} x ${ghz} GHz`;
}
