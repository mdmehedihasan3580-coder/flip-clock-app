export enum AppMode {
  CLOCK = 'CLOCK',
  POMODORO = 'POMODORO',
  STOPWATCH = 'STOPWATCH',
}

export const APP_MODES: { id: AppMode; label: string }[] = [
  { id: AppMode.CLOCK, label: 'CLOCK' },
  { id: AppMode.POMODORO, label: 'POMODORO' },
  { id: AppMode.STOPWATCH, label: 'STOPWATCH' },
];

export enum OrientationMode {
  AUTO = 'AUTO',
  PORTRAIT = 'PORTRAIT',
  LANDSCAPE = 'LANDSCAPE',
}

export const ORIENTATION_MODES: { id: OrientationMode; label: string }[] = [
  { id: OrientationMode.AUTO, label: 'Auto Rotate' },
  { id: OrientationMode.PORTRAIT, label: 'Lock Portrait' },
  { id: OrientationMode.LANDSCAPE, label: 'Lock Landscape' },
];

export enum PomodoroPhase {
  FOCUS = 'FOCUS',
  BREAK = 'BREAK',
}

export interface ClockSettings {
  digitColorHex: string;
  backgroundColorHex: string;
  showCardBacking: boolean;
  flipAnimationEnabled: boolean;
  is24Hour: boolean;
  showSeconds: boolean;
  leadingZeroHour: boolean;
  pomodoroFocusMinutes: number;
  pomodoroBreakMinutes: number;
  soundAlertEnabled: boolean;
  vibrationAlertEnabled: boolean;
  keepScreenOn: boolean;
  immersiveFullscreen: boolean;
  orientationMode: OrientationMode;
  showFloatingColorButton: boolean;
}

export const DEFAULT_CLOCK_SETTINGS: ClockSettings = {
  digitColorHex: '#EBEBEB',
  backgroundColorHex: '#000000',
  showCardBacking: false,
  flipAnimationEnabled: true,
  is24Hour: false,
  showSeconds: true,
  leadingZeroHour: false,
  pomodoroFocusMinutes: 25,
  pomodoroBreakMinutes: 5,
  soundAlertEnabled: true,
  vibrationAlertEnabled: true,
  keepScreenOn: true,
  immersiveFullscreen: true,
  orientationMode: OrientationMode.AUTO,
  showFloatingColorButton: true,
};

export const DIGIT_COLOR_PRESETS: { name: string; hex: string }[] = [
  { name: 'Classic', hex: '#EBEBEB' },
  { name: 'Pure White', hex: '#FFFFFF' },
  { name: 'Cyan', hex: '#00E5FF' },
  { name: 'Amber', hex: '#FFB300' },
  { name: 'Mint', hex: '#00E676' },
  { name: 'Coral', hex: '#FF5252' },
  { name: 'Violet', hex: '#B388FF' },
];

export const BACKGROUND_PRESETS: { name: string; hex: string }[] = [
  { name: 'Pure OLED Black', hex: '#000000' },
  { name: 'Deep Charcoal', hex: '#0D0F14' },
  { name: 'Midnight Slate', hex: '#081018' },
];

const STORAGE_KEY = 'flip_clock_prefs_v1';

export function loadClockSettings(): ClockSettings {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return DEFAULT_CLOCK_SETTINGS;
    const parsed = JSON.parse(raw) as Partial<ClockSettings>;
    const orientation =
      parsed.orientationMode &&
      Object.values(OrientationMode).includes(parsed.orientationMode)
        ? parsed.orientationMode
        : OrientationMode.AUTO;

    return {
      digitColorHex:
        typeof parsed.digitColorHex === 'string' && /^#[0-9A-Fa-f]{6}$/.test(parsed.digitColorHex)
          ? parsed.digitColorHex.toUpperCase()
          : DEFAULT_CLOCK_SETTINGS.digitColorHex,
      backgroundColorHex:
        typeof parsed.backgroundColorHex === 'string' &&
        /^#[0-9A-Fa-f]{6}$/.test(parsed.backgroundColorHex)
          ? parsed.backgroundColorHex.toUpperCase()
          : DEFAULT_CLOCK_SETTINGS.backgroundColorHex,
      showCardBacking: Boolean(parsed.showCardBacking ?? DEFAULT_CLOCK_SETTINGS.showCardBacking),
      flipAnimationEnabled: Boolean(
        parsed.flipAnimationEnabled ?? DEFAULT_CLOCK_SETTINGS.flipAnimationEnabled
      ),
      is24Hour: Boolean(parsed.is24Hour ?? DEFAULT_CLOCK_SETTINGS.is24Hour),
      showSeconds: Boolean(parsed.showSeconds ?? DEFAULT_CLOCK_SETTINGS.showSeconds),
      leadingZeroHour: Boolean(parsed.leadingZeroHour ?? DEFAULT_CLOCK_SETTINGS.leadingZeroHour),
      pomodoroFocusMinutes: Math.min(
        90,
        Math.max(1, Number(parsed.pomodoroFocusMinutes ?? DEFAULT_CLOCK_SETTINGS.pomodoroFocusMinutes))
      ),
      pomodoroBreakMinutes: Math.min(
        30,
        Math.max(1, Number(parsed.pomodoroBreakMinutes ?? DEFAULT_CLOCK_SETTINGS.pomodoroBreakMinutes))
      ),
      soundAlertEnabled: Boolean(
        parsed.soundAlertEnabled ?? DEFAULT_CLOCK_SETTINGS.soundAlertEnabled
      ),
      vibrationAlertEnabled: Boolean(
        parsed.vibrationAlertEnabled ?? DEFAULT_CLOCK_SETTINGS.vibrationAlertEnabled
      ),
      keepScreenOn: Boolean(parsed.keepScreenOn ?? DEFAULT_CLOCK_SETTINGS.keepScreenOn),
      immersiveFullscreen: Boolean(
        parsed.immersiveFullscreen ?? DEFAULT_CLOCK_SETTINGS.immersiveFullscreen
      ),
      orientationMode: orientation,
      showFloatingColorButton: Boolean(
        parsed.showFloatingColorButton ?? DEFAULT_CLOCK_SETTINGS.showFloatingColorButton
      ),
    };
  } catch {
    return DEFAULT_CLOCK_SETTINGS;
  }
}

export function saveClockSettings(settings: ClockSettings): void {
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(settings));
  } catch {
    // Ignore storage quota / private mode failures
  }
}

export function hexToRgb(hex: string): { r: number; g: number; b: number } {
  const clean = hex.replace('#', '');
  const num = parseInt(clean.length === 6 ? clean : 'EBEBEB', 16);
  return {
    r: (num >> 16) & 255,
    g: (num >> 8) & 255,
    b: num & 255,
  };
}

export function rgbToHex(r: number, g: number, b: number): string {
  const clamp = (v: number) => Math.max(0, Math.min(255, Math.round(v)));
  return (
    '#' +
    [clamp(r), clamp(g), clamp(b)]
      .map((c) => c.toString(16).padStart(2, '0'))
      .join('')
      .toUpperCase()
  );
}
