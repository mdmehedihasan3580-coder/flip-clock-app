import { AlarmSound, AmbientSound, FlipSound } from '../types/clock';

let sharedAudioCtx: AudioContext | null = null;
let lastFlipSoundTimeMs = 0;

function getAudioContext(): AudioContext | null {
  try {
    const AudioCtx =
      window.AudioContext ||
      (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return null;
    if (!sharedAudioCtx || sharedAudioCtx.state === 'closed') {
      sharedAudioCtx = new AudioCtx();
    }
    if (sharedAudioCtx.state === 'suspended') {
      sharedAudioCtx.resume().catch(() => {});
    }
    return sharedAudioCtx;
  } catch {
    return null;
  }
}

/**
 * Synthesizes soft, gentle flip tactile effects (~24–38ms) across 4 presets.
 */
export function playFlipSound(
  sound: FlipSound = FlipSound.CLASSIC_LEAF,
  bypassDebounce: boolean = false
): void {
  const nowMs = performance.now();
  if (!bypassDebounce && nowMs - lastFlipSoundTimeMs < 95) return;
  lastFlipSoundTimeMs = nowMs;

  try {
    const ctx = getAudioContext();
    if (!ctx) return;

    const durationSec =
      sound === FlipSound.SOFT_TAP
        ? 0.024
        : sound === FlipSound.WOODEN_TICK
          ? 0.028
          : sound === FlipSound.PAPER_BRUSH
            ? 0.038
            : 0.03;

    const count = Math.floor(ctx.sampleRate * durationSec);
    const buffer = ctx.createBuffer(1, count, ctx.sampleRate);
    const data = buffer.getChannelData(0);

    let seed = 9876543;
    let lowPrev = 0;
    let bandPrev = 0;

    for (let i = 0; i < count; i++) {
      const t = i / ctx.sampleRate;
      seed = (seed * 1103515245 + 12345) & 0x7fffffff;
      const white = seed / 1073741824.0 - 1.0;

      lowPrev = lowPrev * 0.72 + white * 0.28;
      const hp = white - lowPrev;
      bandPrev = bandPrev * 0.55 + hp * 0.45;

      let sample = 0;
      if (sound === FlipSound.SOFT_TAP) {
        const feltThud = Math.sin(2 * Math.PI * 240 * t) * Math.exp(-t * 210);
        const cushionTap = Math.sin(2 * Math.PI * 680 * t) * Math.exp(-t * 320);
        const warmNoise = lowPrev * Math.exp(-t * 260);
        const attack = Math.min(1, i / 22);
        sample = (feltThud * 0.56 + cushionTap * 0.20 + warmNoise * 0.16) * attack * 0.42;
      } else if (sound === FlipSound.WOODEN_TICK) {
        const woodBody = Math.sin(2 * Math.PI * 540 * t) * Math.exp(-t * 195);
        const woodHarmonic = Math.sin(2 * Math.PI * 1080 * t) * Math.exp(-t * 290);
        const woodEdge = Math.sin(2 * Math.PI * 1620 * t) * Math.exp(-t * 380);
        const crispTransient = bandPrev * Math.exp(-t * 280);
        const attack = Math.min(1, i / 16);
        sample =
          (woodBody * 0.50 + woodHarmonic * 0.24 + woodEdge * 0.08 + crispTransient * 0.14) *
          attack *
          0.44;
      } else if (sound === FlipSound.PAPER_BRUSH) {
        const bell = Math.sin((Math.PI * Math.min(t, durationSec)) / durationSec);
        const breath = Math.sin(2 * Math.PI * 880 * t) * Math.exp(-t * 130);
        const fiber = Math.sin(2 * Math.PI * 1420 * t) * Math.exp(-t * 180);
        sample = (bandPrev * 0.62 * bell + breath * 0.16 + fiber * 0.08) * 0.40;
      } else {
        const casingBody = Math.sin(2 * Math.PI * 310 * t) * Math.exp(-t * 175);
        const cardSlap = Math.sin(2 * Math.PI * 1180 * t) * Math.exp(-t * 280);
        const edgeClick = Math.sin(2 * Math.PI * 2550 * t) * Math.exp(-t * 460);
        const impulseNoise = bandPrev * Math.exp(-t * 240);
        const attack = Math.min(1, i / 18);
        sample =
          (casingBody * 0.42 + cardSlap * 0.30 + edgeClick * 0.18 + impulseNoise * 0.48) *
          attack *
          0.48;
      }

      data[i] = sample;
    }

    const src = ctx.createBufferSource();
    src.buffer = buffer;
    src.connect(ctx.destination);
    src.start(ctx.currentTime);
  } catch {
    // Ignore audio errors / autoplay blocks
  }
}

export function previewFlipSound(sound: FlipSound = FlipSound.CLASSIC_LEAF): void {
  playFlipSound(sound, true);
}

export function previewAlarmSound(sound: AlarmSound = AlarmSound.CLASSIC_CHIME): void {
  playGentleAlarmChime(sound);
}

let ambientNode: { source: AudioBufferSourceNode; gain: GainNode; sound: AmbientSound } | null = null;
let previewTimeoutId: number | null = null;
let isAmbientContinuous = false;

function createSoftRainBuffer(ctx: AudioContext, durationSec: number = 4): AudioBuffer {
  const count = Math.floor(ctx.sampleRate * durationSec);
  const buffer = ctx.createBuffer(1, count, ctx.sampleRate);
  const data = buffer.getChannelData(0);

  let seed = 1357911;
  let brown = 0;
  let soft = 0;
  const raw = new Float32Array(count);

  for (let i = 0; i < count; i++) {
    seed = (seed * 1103515245 + 12345) & 0x7fffffff;
    const white = seed / 1073741824.0 - 1.0;
    brown = (brown + white * 0.045) / 1.015;
    soft = soft * 0.88 + brown * 0.12;
    const shimmer = white * 0.015;
    const t = i / ctx.sampleRate;
    const wave = 0.82 + 0.18 * Math.sin(2 * Math.PI * (t / durationSec));
    raw[i] = Math.max(-0.9, Math.min(0.9, (soft * 2.2 + shimmer) * wave));
  }

  return applyLoopCrossfade(buffer, raw, ctx.sampleRate, 0.18);
}

function createFireplaceBuffer(ctx: AudioContext, durationSec: number = 5): AudioBuffer {
  const count = Math.floor(ctx.sampleRate * durationSec);
  const buffer = ctx.createBuffer(1, count, ctx.sampleRate);
  const raw = new Float32Array(count);

  let seed = 2468135;
  let rumble = 0;
  let warm = 0;
  let crackleEnv = 0;
  let crackleFreq = 420;
  let cracklePhase = 0;

  for (let i = 0; i < count; i++) {
    seed = (seed * 1103515245 + 12345) & 0x7fffffff;
    const white = seed / 1073741824.0 - 1.0;
    const r = ((seed >> 8) & 0xffff) / 65535.0;

    // Deep warm hearth bed
    rumble = (rumble + white * 0.032) / 1.012;
    warm = warm * 0.92 + rumble * 0.08;

    // Gentle infrequent wooden ember crackles
    if (crackleEnv < 0.01 && r > 0.99935) {
      crackleEnv = 0.22 + ((seed >> 4) & 0xff) / 1100.0;
      crackleFreq = 280 + ((seed >> 12) & 0x1ff);
      cracklePhase = 0;
    }
    crackleEnv *= 0.9965;
    cracklePhase += (2 * Math.PI * crackleFreq) / ctx.sampleRate;
    const crackle = Math.sin(cracklePhase) * crackleEnv * (0.65 + white * 0.25);

    const t = i / ctx.sampleRate;
    const wave = 0.85 + 0.15 * Math.sin(2 * Math.PI * (t / durationSec));
    raw[i] = Math.max(-0.9, Math.min(0.9, (warm * 2.5 + crackle * 0.55) * wave));
  }

  return applyLoopCrossfade(buffer, raw, ctx.sampleRate, 0.2);
}

function createNightCricketsBuffer(ctx: AudioContext, durationSec: number = 5): AudioBuffer {
  const count = Math.floor(ctx.sampleRate * durationSec);
  const buffer = ctx.createBuffer(1, count, ctx.sampleRate);
  const raw = new Float32Array(count);

  let seed = 8642097;
  let nightAir = 0;

  // Soft, gentle spaced cricket pulses (non-shrill ~3050 Hz)
  const chirpStarts = [0.35, 1.35, 2.55, 3.65];

  for (let i = 0; i < count; i++) {
    seed = (seed * 1103515245 + 12345) & 0x7fffffff;
    const white = seed / 1073741824.0 - 1.0;
    nightAir = nightAir * 0.96 + white * 0.04;

    const t = i / ctx.sampleRate;
    let cricket = 0;
    for (let c = 0; c < chirpStarts.length; c++) {
      const dt = t - chirpStarts[c];
      if (dt >= 0 && dt < 0.34) {
        // 3 gentle soft syllables per chirp
        const pulse = Math.max(0, Math.sin(Math.PI * (dt / 0.11)));
        const env = Math.sin(Math.PI * (dt / 0.34));
        const freq = c % 2 === 0 ? 3020 : 3180;
        cricket += Math.sin(2 * Math.PI * freq * t) * pulse * env * 0.075;
      }
    }

    const airWave = 0.8 + 0.2 * Math.sin(2 * Math.PI * (t / durationSec));
    raw[i] = Math.max(-0.9, Math.min(0.9, nightAir * 0.95 * airWave + cricket));
  }

  return applyLoopCrossfade(buffer, raw, ctx.sampleRate, 0.2);
}

function applyLoopCrossfade(
  buffer: AudioBuffer,
  raw: Float32Array,
  sampleRate: number,
  crossSec: number
): AudioBuffer {
  const data = buffer.getChannelData(0);
  const count = raw.length;
  const cross = Math.floor(sampleRate * crossSec);
  for (let i = 0; i < count; i++) {
    if (i < cross) {
      const k = i / cross;
      const tailIdx = count - cross + i;
      data[i] = raw[i] * k + raw[tailIdx] * (1 - k);
    } else {
      data[i] = raw[i];
    }
  }
  return buffer;
}

function startAmbientLoop(sound: AmbientSound): void {
  if (ambientNode && ambientNode.sound === sound) return;
  if (ambientNode) {
    stopAmbientLoop();
  }
  try {
    const ctx = getAudioContext();
    if (!ctx) return;

    const buffer =
      sound === AmbientSound.FIREPLACE
        ? createFireplaceBuffer(ctx, 5)
        : sound === AmbientSound.NIGHT_CRICKETS
          ? createNightCricketsBuffer(ctx, 5)
          : createSoftRainBuffer(ctx, 4);

    const src = ctx.createBufferSource();
    src.buffer = buffer;
    src.loop = true;

    const filter = ctx.createBiquadFilter();
    filter.type = 'lowpass';
    const cutoff =
      sound === AmbientSound.FIREPLACE
        ? 1100
        : sound === AmbientSound.NIGHT_CRICKETS
          ? 4200
          : 580;
    filter.frequency.setValueAtTime(cutoff, ctx.currentTime);

    const gain = ctx.createGain();
    gain.gain.setValueAtTime(0.0001, ctx.currentTime);
    gain.gain.linearRampToValueAtTime(0.18, ctx.currentTime + 0.55);

    src.connect(filter);
    filter.connect(gain);
    gain.connect(ctx.destination);
    src.start(ctx.currentTime);

    ambientNode = { source: src, gain, sound };
  } catch {
    // Ignore audio errors / autoplay blocks
  }
}

function stopAmbientLoop(): void {
  if (!ambientNode) return;
  const current = ambientNode;
  ambientNode = null;
  try {
    const ctx = getAudioContext();
    if (ctx) {
      const now = ctx.currentTime;
      current.gain.gain.cancelScheduledValues(now);
      current.gain.gain.setValueAtTime(current.gain.gain.value, now);
      current.gain.gain.linearRampToValueAtTime(0.0001, now + 0.25);
      window.setTimeout(() => {
        try {
          current.source.stop();
          current.source.disconnect();
        } catch {
          // Ignore already stopped
        }
      }, 280);
    } else {
      current.source.stop();
      current.source.disconnect();
    }
  } catch {
    // Ignore cleanup failures
  }
}

export function startAmbientFocusSound(sound: AmbientSound = AmbientSound.SOFT_RAIN): void {
  isAmbientContinuous = true;
  if (previewTimeoutId !== null) {
    window.clearTimeout(previewTimeoutId);
    previewTimeoutId = null;
  }
  startAmbientLoop(sound);
}

export function stopAmbientFocusSound(): void {
  isAmbientContinuous = false;
  if (previewTimeoutId !== null) {
    window.clearTimeout(previewTimeoutId);
    previewTimeoutId = null;
  }
  stopAmbientLoop();
}

export function previewAmbientSound(sound: AmbientSound = AmbientSound.SOFT_RAIN): void {
  if (previewTimeoutId !== null) {
    window.clearTimeout(previewTimeoutId);
    previewTimeoutId = null;
  }
  startAmbientLoop(sound);
  if (!isAmbientContinuous) {
    previewTimeoutId = window.setTimeout(() => {
      if (!isAmbientContinuous) {
        stopAmbientLoop();
      }
      previewTimeoutId = null;
    }, 2400);
  }
}

export function playHourlyChime(): void {
  try {
    const ctx = getAudioContext();
    if (!ctx) return;

    const now = ctx.currentTime;
    const osc = ctx.createOscillator();
    const overtone = ctx.createOscillator();
    const overtoneGain = ctx.createGain();
    const gain = ctx.createGain();

    osc.type = 'sine';
    osc.frequency.setValueAtTime(523.25, now); // C5 warm soft bell

    overtone.type = 'sine';
    overtone.frequency.setValueAtTime(783.99, now); // Soft G5 fifth shimmer
    overtoneGain.gain.setValueAtTime(0.14, now);

    gain.gain.setValueAtTime(0.0008, now);
    gain.gain.linearRampToValueAtTime(0.16, now + 0.022);
    gain.gain.exponentialRampToValueAtTime(0.0008, now + 1.15);

    osc.connect(gain);
    overtone.connect(overtoneGain);
    overtoneGain.connect(gain);
    gain.connect(ctx.destination);

    osc.start(now);
    overtone.start(now);
    osc.stop(now + 1.2);
    overtone.stop(now + 1.2);
  } catch {
    // Ignore autoplay restrictions
  }
}

export function triggerCompletionAlert(
  playSound: boolean,
  vibrate: boolean,
  alarmSound: AlarmSound = AlarmSound.CLASSIC_CHIME
): void {
  if (vibrate && typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
    try {
      navigator.vibrate([220, 120, 220, 120, 360]);
    } catch {
      // Ignore unsupported vibration environments
    }
  }

  if (playSound) {
    playGentleAlarmChime(alarmSound);
  }
}

interface SoftNote {
  offset: number;
  duration: number;
  freq: number;
  peakGain?: number;
  attack?: number;
  harmonicRatio?: number;
  harmonicWeight?: number;
}

function getNotesForAlarmSound(sound: AlarmSound): SoftNote[] {
  switch (sound) {
    case AlarmSound.SOFT_BELL:
      return [
        { offset: 0.0, duration: 0.62, freq: 523.25, peakGain: 0.21, attack: 0.018, harmonicRatio: 1.5, harmonicWeight: 0.18 },
        { offset: 0.72, duration: 0.85, freq: 523.25, peakGain: 0.20, attack: 0.018, harmonicRatio: 1.5, harmonicWeight: 0.18 },
      ];
    case AlarmSound.WARM_HARP:
      return [
        { offset: 0.0, duration: 0.52, freq: 523.25, peakGain: 0.18, attack: 0.016, harmonicRatio: 2.0, harmonicWeight: 0.14 },
        { offset: 0.14, duration: 0.56, freq: 659.25, peakGain: 0.18, attack: 0.016, harmonicRatio: 2.0, harmonicWeight: 0.14 },
        { offset: 0.28, duration: 0.62, freq: 783.99, peakGain: 0.19, attack: 0.016, harmonicRatio: 2.0, harmonicWeight: 0.14 },
        { offset: 0.42, duration: 0.78, freq: 987.77, peakGain: 0.17, attack: 0.018, harmonicRatio: 2.0, harmonicWeight: 0.10 },
      ];
    case AlarmSound.MUSIC_BOX:
      return [
        { offset: 0.0, duration: 0.42, freq: 783.99, peakGain: 0.18, attack: 0.014, harmonicRatio: 2.0, harmonicWeight: 0.16 },
        { offset: 0.2, duration: 0.42, freq: 659.25, peakGain: 0.18, attack: 0.014, harmonicRatio: 2.0, harmonicWeight: 0.16 },
        { offset: 0.4, duration: 0.44, freq: 587.33, peakGain: 0.18, attack: 0.014, harmonicRatio: 2.0, harmonicWeight: 0.16 },
        { offset: 0.62, duration: 0.72, freq: 523.25, peakGain: 0.20, attack: 0.016, harmonicRatio: 2.0, harmonicWeight: 0.14 },
      ];
    case AlarmSound.CALM_GONG:
      return [
        { offset: 0.0, duration: 1.55, freq: 392.0, peakGain: 0.22, attack: 0.024, harmonicRatio: 1.5, harmonicWeight: 0.24 },
        { offset: 0.0, duration: 1.10, freq: 783.99, peakGain: 0.06, attack: 0.030, harmonicRatio: 1.0, harmonicWeight: 0.0 },
      ];
    case AlarmSound.CLASSIC_CHIME:
    default:
      return [
        { offset: 0.0, duration: 0.28, freq: 587.33 }, // D5
        { offset: 0.18, duration: 0.30, freq: 739.99 }, // F#5
        { offset: 0.36, duration: 0.44, freq: 880.0 }, // A5
        { offset: 0.76, duration: 0.28, freq: 587.33 }, // D5
        { offset: 0.94, duration: 0.30, freq: 739.99 }, // F#5
        { offset: 1.12, duration: 0.50, freq: 880.0 }, // A5
      ];
  }
}

function playGentleAlarmChime(sound: AlarmSound = AlarmSound.CLASSIC_CHIME): void {
  try {
    const ctx = getAudioContext();
    if (!ctx) return;

    const now = ctx.currentTime;
    const notes = getNotesForAlarmSound(sound);

    for (const note of notes) {
      const startTime = now + note.offset;
      const peakGain = note.peakGain ?? 0.22;
      const attack = note.attack ?? 0.016;
      const harmonicRatio = note.harmonicRatio ?? 2.0;
      const harmonicWeight = note.harmonicWeight ?? 0.18;

      const osc = ctx.createOscillator();
      const gain = ctx.createGain();

      osc.type = 'sine';
      osc.frequency.setValueAtTime(note.freq, startTime);

      gain.gain.setValueAtTime(0.0008, startTime);
      gain.gain.linearRampToValueAtTime(peakGain, startTime + attack);
      gain.gain.exponentialRampToValueAtTime(0.0008, startTime + note.duration);

      osc.connect(gain);
      gain.connect(ctx.destination);

      osc.start(startTime);
      osc.stop(startTime + note.duration + 0.03);

      if (harmonicWeight > 0) {
        const overtone = ctx.createOscillator();
        const overtoneGain = ctx.createGain();
        overtone.type = 'sine';
        overtone.frequency.setValueAtTime(note.freq * harmonicRatio, startTime);
        overtoneGain.gain.setValueAtTime(harmonicWeight, startTime);
        overtone.connect(overtoneGain);
        overtoneGain.connect(gain);
        overtone.start(startTime);
        overtone.stop(startTime + note.duration + 0.03);
      }
    }
  } catch {
    // Ignore autoplay restrictions
  }
}
