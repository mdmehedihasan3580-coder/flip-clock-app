export enum AppMode {
  POMODORO = 'POMODORO',
  CLOCK = 'CLOCK',
  STOPWATCH = 'STOPWATCH',
}

export const APP_MODES: { id: AppMode; label: string }[] = [
  { id: AppMode.POMODORO, label: 'POMODORO' },
  { id: AppMode.CLOCK, label: 'CLOCK' },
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

export enum AlarmSound {
  CLASSIC_CHIME = 'CLASSIC_CHIME',
  SOFT_BELL = 'SOFT_BELL',
  WARM_HARP = 'WARM_HARP',
  MUSIC_BOX = 'MUSIC_BOX',
  CALM_GONG = 'CALM_GONG',
}

export const ALARM_SOUNDS: { id: AlarmSound; label: string }[] = [
  { id: AlarmSound.CLASSIC_CHIME, label: 'Classic' },
  { id: AlarmSound.SOFT_BELL, label: 'Soft Bell' },
  { id: AlarmSound.WARM_HARP, label: 'Warm Harp' },
  { id: AlarmSound.MUSIC_BOX, label: 'Music Box' },
  { id: AlarmSound.CALM_GONG, label: 'Calm Bell' },
];

export enum AmbientSound {
  SOFT_RAIN = 'SOFT_RAIN',
  FIREPLACE = 'FIREPLACE',
  NIGHT_CRICKETS = 'NIGHT_CRICKETS',
}

export const AMBIENT_SOUNDS: { id: AmbientSound; label: string }[] = [
  { id: AmbientSound.SOFT_RAIN, label: 'Soft Rain' },
  { id: AmbientSound.FIREPLACE, label: 'Fireplace' },
  { id: AmbientSound.NIGHT_CRICKETS, label: 'Night Crickets' },
];

export enum FlipSound {
  CLASSIC_LEAF = 'CLASSIC_LEAF',
  SOFT_TAP = 'SOFT_TAP',
  WOODEN_TICK = 'WOODEN_TICK',
  PAPER_BRUSH = 'PAPER_BRUSH',
}

export const FLIP_SOUNDS: { id: FlipSound; label: string }[] = [
  { id: FlipSound.CLASSIC_LEAF, label: 'Classic Leaf' },
  { id: FlipSound.SOFT_TAP, label: 'Soft Tap' },
  { id: FlipSound.WOODEN_TICK, label: 'Wooden Tick' },
  { id: FlipSound.PAPER_BRUSH, label: 'Paper Brush' },
];

export enum FlipMotionMode {
  OFF = 'OFF',
  DIGIT = 'DIGIT',
  CARD = 'CARD',
}

export const FLIP_MOTION_MODES: { id: FlipMotionMode; label: string; subtitle: string }[] = [
  { id: FlipMotionMode.OFF, label: 'Off', subtitle: 'Instant digit change' },
  { id: FlipMotionMode.DIGIT, label: 'Digit', subtitle: 'Only the number flips' },
  { id: FlipMotionMode.CARD, label: 'Card', subtitle: 'Full top plate flips like a real clock' },
];

export enum ClockFont {
  CLASSIC_ITALIC = 'CLASSIC_ITALIC',
  SWISS_TALL = 'SWISS_TALL',
  MODERN_GEOMETRIC = 'MODERN_GEOMETRIC',
  NEO_GROTESK = 'NEO_GROTESK',
  STUDIO_MONO = 'STUDIO_MONO',
  EDITORIAL_SERIF = 'EDITORIAL_SERIF',
}

export interface ClockFontMeta {
  id: ClockFont;
  label: string;
  fontFamily: string;
  fontStyle: 'normal' | 'italic';
  letterSpacing: string;
  fallbackOffsetXEm: number;
  fallbackOffsetYEm: number;
}

export const CLOCK_FONTS: ClockFontMeta[] = [
  {
    id: ClockFont.CLASSIC_ITALIC,
    label: 'Flip Italic',
    fontFamily: '"Barlow Condensed", "Arial Narrow", sans-serif',
    fontStyle: 'italic',
    letterSpacing: '-0.02em',
    fallbackOffsetXEm: -0.025,
    fallbackOffsetYEm: -0.055,
  },
  {
    id: ClockFont.SWISS_TALL,
    label: 'Swiss Tall',
    fontFamily: '"Oswald", "Barlow Condensed", sans-serif',
    fontStyle: 'normal',
    letterSpacing: '0em',
    fallbackOffsetXEm: 0,
    fallbackOffsetYEm: -0.025,
  },
  {
    id: ClockFont.MODERN_GEOMETRIC,
    label: 'Modern Sans',
    fontFamily: '"Outfit", sans-serif',
    fontStyle: 'normal',
    letterSpacing: '-0.02em',
    fallbackOffsetXEm: 0,
    fallbackOffsetYEm: -0.025,
  },
  {
    id: ClockFont.NEO_GROTESK,
    label: 'Neo Grotesk',
    fontFamily: '"Space Grotesk", sans-serif',
    fontStyle: 'normal',
    letterSpacing: '-0.03em',
    fallbackOffsetXEm: 0,
    fallbackOffsetYEm: -0.025,
  },
  {
    id: ClockFont.STUDIO_MONO,
    label: 'Studio Mono',
    fontFamily: '"JetBrains Mono", monospace',
    fontStyle: 'normal',
    letterSpacing: '-0.03em',
    fallbackOffsetXEm: 0,
    fallbackOffsetYEm: -0.02,
  },
  {
    id: ClockFont.EDITORIAL_SERIF,
    label: 'Editorial',
    fontFamily: '"Playfair Display", Georgia, serif',
    fontStyle: 'normal',
    letterSpacing: '-0.01em',
    fallbackOffsetXEm: 0,
    fallbackOffsetYEm: -0.055,
  },
];

export function getClockFontMeta(font: ClockFont): ClockFontMeta {
  return CLOCK_FONTS.find((f) => f.id === font) ?? CLOCK_FONTS[0];
}

export enum FlipCardStyle {
  CLASSIC_PAIRED = 'CLASSIC_PAIRED',
  CLASSIC_SPLIT = 'CLASSIC_SPLIT',
  NORDIC_PAIRED = 'NORDIC_PAIRED',
  NORDIC_SPLIT = 'NORDIC_SPLIT',
  RETRO_PAIRED = 'RETRO_PAIRED',
  RETRO_SPLIT = 'RETRO_SPLIT',
  NEON_PAIRED = 'NEON_PAIRED',
  NEON_SPLIT = 'NEON_SPLIT',
  PINE_PAIRED = 'PINE_PAIRED',
  PINE_SPLIT = 'PINE_SPLIT',
}

export interface FlipCardStyleMeta {
  id: FlipCardStyle;
  label: string;
  subtitle: string;
  isPairedCard: boolean;
}

export const FLIP_CARD_STYLES: FlipCardStyleMeta[] = [
  {
    id: FlipCardStyle.CLASSIC_PAIRED,
    label: 'Classic Paired',
    subtitle: 'Unified OLED pair',
    isPairedCard: true,
  },
  {
    id: FlipCardStyle.CLASSIC_SPLIT,
    label: 'Classic Split',
    subtitle: 'Obsidian & steel hinges',
    isPairedCard: false,
  },
  {
    id: FlipCardStyle.NORDIC_PAIRED,
    label: 'Nordic Paired',
    subtitle: 'Warm ivory paired',
    isPairedCard: true,
  },
  {
    id: FlipCardStyle.NORDIC_SPLIT,
    label: 'Nordic Split',
    subtitle: 'Warm ivory split',
    isPairedCard: false,
  },
  {
    id: FlipCardStyle.RETRO_PAIRED,
    label: 'Retro Paired',
    subtitle: 'Cream & brass paired',
    isPairedCard: true,
  },
  {
    id: FlipCardStyle.RETRO_SPLIT,
    label: 'Retro Split',
    subtitle: 'Cream & brass split',
    isPairedCard: false,
  },
  {
    id: FlipCardStyle.NEON_PAIRED,
    label: 'Neon Paired',
    subtitle: 'Electric cyan paired',
    isPairedCard: true,
  },
  {
    id: FlipCardStyle.NEON_SPLIT,
    label: 'Neon Split',
    subtitle: 'Electric cyan split',
    isPairedCard: false,
  },
  {
    id: FlipCardStyle.PINE_PAIRED,
    label: 'Pine Paired',
    subtitle: 'Botanical sage paired',
    isPairedCard: true,
  },
  {
    id: FlipCardStyle.PINE_SPLIT,
    label: 'Pine Split',
    subtitle: 'Botanical sage split',
    isPairedCard: false,
  },
];

export function getFlipCardStyleMeta(style: FlipCardStyle): FlipCardStyleMeta {
  return FLIP_CARD_STYLES.find((s) => s.id === style) ?? FLIP_CARD_STYLES[0];
}

export enum ClockTheme {
  CLASSIC_PAIRED = 'CLASSIC_PAIRED',
  CLASSIC_DARK = 'CLASSIC_DARK',
  MINIMALIST_LIGHT = 'MINIMALIST_LIGHT',
  RETRO_VINTAGE = 'RETRO_VINTAGE',
  CYBERPUNK_NEON = 'CYBERPUNK_NEON',
  FOREST_BOTANICAL = 'FOREST_BOTANICAL',
}

export interface ClockThemeMeta {
  id: ClockTheme;
  label: string;
  subtitle: string;
  isPairedCard: boolean;
  defaultDigitColorHex: string;
  defaultBackgroundColorHex: string;
  defaultCardBacking: boolean;
  defaultFont: ClockFont;
  previewCardBg: string;
  previewSwatchGradient: string;
}

export const CLOCK_THEMES: ClockThemeMeta[] = [
  {
    id: ClockTheme.CLASSIC_PAIRED,
    label: 'Classic Paired',
    subtitle: 'Pure black OLED',
    isPairedCard: true,
    defaultDigitColorHex: '#DCDCDC',
    defaultBackgroundColorHex: '#000000',
    defaultCardBacking: true,
    defaultFont: ClockFont.SWISS_TALL,
    previewCardBg: '#1F1F1F',
    previewSwatchGradient: 'linear-gradient(160deg, #090909 0%, #000000 100%)',
  },
  {
    id: ClockTheme.CLASSIC_DARK,
    label: 'Classic Dark',
    subtitle: 'Matte obsidian',
    isPairedCard: false,
    defaultDigitColorHex: '#F2F2F5',
    defaultBackgroundColorHex: '#121214',
    defaultCardBacking: true,
    defaultFont: ClockFont.SWISS_TALL,
    previewCardBg: '#232428',
    previewSwatchGradient: 'linear-gradient(160deg, #1B1C20 0%, #0D0E10 100%)',
  },
  {
    id: ClockTheme.MINIMALIST_LIGHT,
    label: 'Minimalist Light',
    subtitle: 'Nordic paper',
    isPairedCard: false,
    defaultDigitColorHex: '#252524',
    defaultBackgroundColorHex: '#F7F5F0',
    defaultCardBacking: true,
    defaultFont: ClockFont.SWISS_TALL,
    previewCardBg: '#EDEAE2',
    previewSwatchGradient: 'linear-gradient(160deg, #FBF9F5 0%, #ECE8DF 100%)',
  },
  {
    id: ClockTheme.RETRO_VINTAGE,
    label: 'Retro Vintage',
    subtitle: 'Brass & walnut',
    isPairedCard: false,
    defaultDigitColorHex: '#3A2416',
    defaultBackgroundColorHex: '#2B1B12',
    defaultCardBacking: true,
    defaultFont: ClockFont.SWISS_TALL,
    previewCardBg: '#F2EAD6',
    previewSwatchGradient: 'linear-gradient(160deg, #3D2719 0%, #1D110A 100%)',
  },
  {
    id: ClockTheme.CYBERPUNK_NEON,
    label: 'Cyberpunk Neon',
    subtitle: 'Electric cyan',
    isPairedCard: false,
    defaultDigitColorHex: '#68EEFF',
    defaultBackgroundColorHex: '#0B0D19',
    defaultCardBacking: true,
    defaultFont: ClockFont.MODERN_GEOMETRIC,
    previewCardBg: '#111B3A',
    previewSwatchGradient: 'linear-gradient(160deg, #121738 0%, #070914 100%)',
  },
  {
    id: ClockTheme.FOREST_BOTANICAL,
    label: 'Forest Botanical',
    subtitle: 'Botanical sage',
    isPairedCard: false,
    defaultDigitColorHex: '#EDE7D5',
    defaultBackgroundColorHex: '#9EB099',
    defaultCardBacking: true,
    defaultFont: ClockFont.SWISS_TALL,
    previewCardBg: '#2E3D30',
    previewSwatchGradient: 'linear-gradient(160deg, #AFC0AA 0%, #879982 100%)',
  },
];

export interface ClockThemeAtmosphere {
  isLightCanvas: boolean;
  canvasBackground: string;
  metaTextColor: string;
  titleTextColor: string;
  subtitleTextColor: string;
  accentColor: string;
  splitSeamColor: string;
  navBg: string;
  navBorder: string;
  navActiveBg: string;
  navActiveText: string;
  navInactiveText: string;
  settingsBtnBg: string;
  settingsBtnColor: string;
  actionBtnBg: string;
  actionBtnIcon: string;
  showCenterGlow: boolean;
  centerGlowCss: string;
  isWoodGrain: boolean;
  colonDotTop: string;
  colonDotBottom: string;
  colonDotBorder: string;
  colonDotGlow: string;
}

export function resolveClockThemeAtmosphere(
  theme: ClockTheme,
  backgroundColorHex: string
): ClockThemeAtmosphere {
  const meta = getClockThemeMeta(theme);
  const hasCustomBg =
    backgroundColorHex.toUpperCase() !== meta.defaultBackgroundColorHex.toUpperCase();

  switch (theme) {
    case ClockTheme.CLASSIC_DARK:
      return {
        isLightCanvas: false,
        canvasBackground: hasCustomBg
          ? backgroundColorHex
          : 'radial-gradient(circle at 50% 35%, #1E1F24 0%, #121214 55%, #0A0A0C 100%)',
        metaTextColor: '#E5E5EA',
        titleTextColor: '#8E919A',
        subtitleTextColor: '#6D7078',
        accentColor: '#FF9F0A',
        splitSeamColor: hasCustomBg ? backgroundColorHex : '#0D0E10',
        navBg: 'rgba(26, 27, 31, 0.88)',
        navBorder: 'rgba(255, 255, 255, 0.1)',
        navActiveBg: '#34363D',
        navActiveText: '#FFFFFF',
        navInactiveText: '#8E919A',
        settingsBtnBg: 'rgba(46, 48, 56, 0.78)',
        settingsBtnColor: '#C2C5CE',
        actionBtnBg: '#F2F2F5',
        actionBtnIcon: '#121214',
        showCenterGlow: false,
        centerGlowCss: 'none',
        isWoodGrain: false,
        colonDotTop: '#E2E4EC',
        colonDotBottom: '#787D8A',
        colonDotBorder: 'rgba(255, 255, 255, 0.22)',
        colonDotGlow: '0 2px 6px rgba(0, 0, 0, 0.55)',
      };
    case ClockTheme.MINIMALIST_LIGHT:
      return {
        isLightCanvas: !hasCustomBg,
        canvasBackground: hasCustomBg
          ? backgroundColorHex
          : 'linear-gradient(180deg, #FBF9F4 0%, #F5F2EB 55%, #EAE6DC 100%)',
        metaTextColor: hasCustomBg ? '#E5E5EA' : '#2E2D2A',
        titleTextColor: hasCustomBg ? '#9A9A9A' : '#58554E',
        subtitleTextColor: hasCustomBg ? '#787878' : '#7D796F',
        accentColor: '#C26D45',
        splitSeamColor: hasCustomBg ? backgroundColorHex : '#DDD9CE',
        navBg: 'rgba(255, 253, 248, 0.9)',
        navBorder: 'rgba(37, 37, 36, 0.12)',
        navActiveBg: '#252524',
        navActiveText: '#F7F5F0',
        navInactiveText: '#767268',
        settingsBtnBg: 'rgba(37, 37, 36, 0.24)',
        settingsBtnColor: '#2E2D2A',
        actionBtnBg: '#252524',
        actionBtnIcon: '#F7F5F0',
        showCenterGlow: false,
        centerGlowCss: 'none',
        isWoodGrain: false,
        colonDotTop: hasCustomBg ? '#DCDCE0' : '#5A5851',
        colonDotBottom: hasCustomBg ? '#7E8088' : '#262522',
        colonDotBorder: hasCustomBg ? 'rgba(255,255,255,0.2)' : 'rgba(37, 37, 36, 0.18)',
        colonDotGlow: hasCustomBg
          ? '0 2px 6px rgba(0, 0, 0, 0.45)'
          : '0 2px 4px rgba(37, 37, 36, 0.16)',
      };
    case ClockTheme.RETRO_VINTAGE:
      return {
        isLightCanvas: false,
        canvasBackground: hasCustomBg
          ? backgroundColorHex
          : 'radial-gradient(circle at 50% 42%, #3D2618 0%, #2B1B12 58%, #190E08 100%)',
        metaTextColor: '#EFE3CE',
        titleTextColor: '#D6B88D',
        subtitleTextColor: '#B59467',
        accentColor: '#D69F4C',
        splitSeamColor: hasCustomBg ? backgroundColorHex : '#3B281B',
        navBg: 'rgba(38, 23, 14, 0.9)',
        navBorder: 'rgba(214, 159, 76, 0.25)',
        navActiveBg: '#C89246',
        navActiveText: '#1F120A',
        navInactiveText: '#C9B190',
        settingsBtnBg: 'rgba(214, 159, 76, 0.36)',
        settingsBtnColor: '#F0D5A8',
        actionBtnBg: '#F2EAD6',
        actionBtnIcon: '#2B1B12',
        showCenterGlow: true,
        centerGlowCss:
          'radial-gradient(circle, rgba(214,159,76,0.16) 0%, rgba(214,159,76,0) 70%)',
        isWoodGrain: !hasCustomBg,
        colonDotTop: '#F0CA82',
        colonDotBottom: '#93621E',
        colonDotBorder: 'rgba(240, 202, 130, 0.35)',
        colonDotGlow: '0 2px 8px rgba(214, 159, 76, 0.32)',
      };
    case ClockTheme.CYBERPUNK_NEON:
      return {
        isLightCanvas: false,
        canvasBackground: hasCustomBg
          ? backgroundColorHex
          : 'radial-gradient(circle at 50% 45%, #161838 0%, #0B0D19 60%, #05060D 100%)',
        metaTextColor: '#8AEFFF',
        titleTextColor: '#67C6FF',
        subtitleTextColor: '#7C74E8',
        accentColor: '#38E8FF',
        splitSeamColor: hasCustomBg ? backgroundColorHex : '#0B1024',
        navBg: 'rgba(13, 18, 42, 0.88)',
        navBorder: 'rgba(56, 232, 255, 0.26)',
        navActiveBg: '#1D3E78',
        navActiveText: '#68EEFF',
        navInactiveText: '#7589B8',
        settingsBtnBg: 'rgba(56, 232, 255, 0.30)',
        settingsBtnColor: '#9BF4FF',
        actionBtnBg: '#5CE7FF',
        actionBtnIcon: '#070B18',
        showCenterGlow: true,
        centerGlowCss:
          'radial-gradient(circle, rgba(56,232,255,0.22) 0%, rgba(124,77,255,0.14) 42%, rgba(0,0,0,0) 72%)',
        isWoodGrain: false,
        colonDotTop: '#A6F7FF',
        colonDotBottom: '#2BE0FF',
        colonDotBorder: 'rgba(140, 246, 255, 0.68)',
        colonDotGlow: '0 0 12px rgba(56, 232, 255, 0.78)',
      };
    case ClockTheme.FOREST_BOTANICAL:
      return {
        isLightCanvas: !hasCustomBg,
        canvasBackground: hasCustomBg
          ? backgroundColorHex
          : 'linear-gradient(180deg, #AEBFAA 0%, #9EB099 54%, #879982 100%)',
        metaTextColor: hasCustomBg ? '#EDE7D5' : '#1F2C21',
        titleTextColor: hasCustomBg ? '#A8BAA7' : '#28382B',
        subtitleTextColor: hasCustomBg ? '#849683' : '#3B4E3E',
        accentColor: '#2E3D30',
        splitSeamColor: hasCustomBg ? backgroundColorHex : '#1E2A20',
        navBg: 'rgba(46, 61, 48, 0.88)',
        navBorder: 'rgba(237, 231, 213, 0.18)',
        navActiveBg: '#EDE7D5',
        navActiveText: '#222E24',
        navInactiveText: '#BCC8B8',
        settingsBtnBg: 'rgba(46, 61, 48, 0.36)',
        settingsBtnColor: '#1A251B',
        actionBtnBg: '#2E3D30',
        actionBtnIcon: '#EDE7D5',
        showCenterGlow: false,
        centerGlowCss: 'none',
        isWoodGrain: false,
        colonDotTop: '#DEC189',
        colonDotBottom: '#846838',
        colonDotBorder: 'rgba(54, 42, 20, 0.30)',
        colonDotGlow: '0 2px 5px rgba(24, 34, 26, 0.28)',
      };
    case ClockTheme.CLASSIC_PAIRED:
    default:
      return {
        isLightCanvas: false,
        canvasBackground: backgroundColorHex,
        metaTextColor: '#DCDCDC',
        titleTextColor: '#8A8A8A',
        subtitleTextColor: '#707070',
        accentColor: '#00ACC1',
        splitSeamColor: backgroundColorHex,
        navBg: 'rgba(22, 22, 22, 0.85)',
        navBorder: '#2B2B2B',
        navActiveBg: '#2E2E2E',
        navActiveText: '#FFFFFF',
        navInactiveText: '#888888',
        settingsBtnBg: 'rgba(58, 60, 66, 0.70)',
        settingsBtnColor: '#B5B8C2',
        actionBtnBg: '#F2F2F2',
        actionBtnIcon: '#121212',
        showCenterGlow: false,
        centerGlowCss: 'none',
        isWoodGrain: false,
        colonDotTop: '#AEAEB4',
        colonDotBottom: '#5A5A60',
        colonDotBorder: 'rgba(255, 255, 255, 0.16)',
        colonDotGlow: '0 2px 6px rgba(0, 0, 0, 0.6)',
      };
  }
}

export function getClockThemeMeta(theme: ClockTheme): ClockThemeMeta {
  return CLOCK_THEMES.find((t) => t.id === theme) ?? CLOCK_THEMES[0];
}

export const APP_VERSION =
  typeof __APP_VERSION__ !== 'undefined' && __APP_VERSION__ ? __APP_VERSION__ : '1.0.0';
export const AUTHOR_NAME = 'MD Mehadi Hassan';
export const PORTFOLIO_URL = 'https://the-mehedihasan.vercel.app/';
export const GITHUB_PROFILE_URL = 'https://github.com/mdmehedihasan3580-coder';
export const SOFTWARE_HUB_URL = 'https://software-release-panel.vercel.app/';

export function resolveEffectiveCardStyle(
  theme: ClockTheme,
  cardStyle: FlipCardStyle | null
): FlipCardStyle {
  if (cardStyle !== null) return cardStyle;
  switch (theme) {
    case ClockTheme.CLASSIC_PAIRED:
      return FlipCardStyle.CLASSIC_PAIRED;
    case ClockTheme.CLASSIC_DARK:
      return FlipCardStyle.CLASSIC_SPLIT;
    case ClockTheme.MINIMALIST_LIGHT:
      return FlipCardStyle.NORDIC_SPLIT;
    case ClockTheme.RETRO_VINTAGE:
      return FlipCardStyle.RETRO_SPLIT;
    case ClockTheme.CYBERPUNK_NEON:
      return FlipCardStyle.NEON_SPLIT;
    case ClockTheme.FOREST_BOTANICAL:
      return FlipCardStyle.PINE_SPLIT;
    default:
      return FlipCardStyle.CLASSIC_PAIRED;
  }
}

export interface ClockSettings {
  clockTheme: ClockTheme;
  cardStyle: FlipCardStyle | null;
  digitFont: ClockFont;
  digitColorHex: string;
  backgroundColorHex: string;
  showCardBacking: boolean;
  flipAnimationEnabled: boolean;
  flipMotionMode: FlipMotionMode;
  flipSoundEnabled: boolean;
  flipSound: FlipSound;
  ambientFocusSoundEnabled: boolean;
  ambientSound: AmbientSound;
  hourlyChimeEnabled: boolean;
  is24Hour: boolean;
  showSeconds: boolean;
  showDate: boolean;
  showBattery: boolean;
  leadingZeroHour: boolean;
  pomodoroFocusMinutes: number;
  pomodoroBreakMinutes: number;
  pomodoroBreakEnabled: boolean;
  pomodoroAutoLoop: boolean;
  soundAlertEnabled: boolean;
  alarmSound: AlarmSound;
  vibrationAlertEnabled: boolean;
  keepScreenOn: boolean;
  oledBurnInProtection: boolean;
  doubleTapPauseEnabled: boolean;
  swipeBrightnessEnabled: boolean;
  brightnessLevel: number;
  immersiveFullscreen: boolean;
  orientationMode: OrientationMode;
  showFloatingColorButton: boolean;
}

export const DEFAULT_CLOCK_SETTINGS: ClockSettings = {
  clockTheme: ClockTheme.CLASSIC_PAIRED,
  cardStyle: null,
  digitFont: ClockFont.SWISS_TALL,
  digitColorHex: '#DCDCDC',
  backgroundColorHex: '#000000',
  showCardBacking: true,
  flipAnimationEnabled: true,
  flipMotionMode: FlipMotionMode.CARD,
  flipSoundEnabled: false,
  flipSound: FlipSound.CLASSIC_LEAF,
  ambientFocusSoundEnabled: false,
  ambientSound: AmbientSound.SOFT_RAIN,
  hourlyChimeEnabled: false,
  is24Hour: false,
  showSeconds: true,
  showDate: true,
  showBattery: true,
  leadingZeroHour: true,
  pomodoroFocusMinutes: 25,
  pomodoroBreakMinutes: 5,
  pomodoroBreakEnabled: true,
  pomodoroAutoLoop: true,
  soundAlertEnabled: false,
  alarmSound: AlarmSound.CLASSIC_CHIME,
  vibrationAlertEnabled: true,
  keepScreenOn: true,
  oledBurnInProtection: true,
  doubleTapPauseEnabled: true,
  swipeBrightnessEnabled: true,
  brightnessLevel: 1,
  immersiveFullscreen: true,
  orientationMode: OrientationMode.AUTO,
  showFloatingColorButton: true,
};

export const DIGIT_COLOR_PRESETS: { name: string; hex: string }[] = [
  { name: 'Classic', hex: '#DCDCDC' },
  { name: 'Pure White', hex: '#FFFFFF' },
  { name: 'Cyan', hex: '#38E8FF' },
  { name: 'Amber', hex: '#FFB300' },
  { name: 'Mint', hex: '#00E676' },
  { name: 'Coral', hex: '#FF5252' },
  { name: 'Ink', hex: '#1A1917' },
];

export const BACKGROUND_PRESETS: { name: string; hex: string }[] = [
  { name: 'Pure OLED Black', hex: '#000000' },
  { name: 'Deep Charcoal', hex: '#0D0F14' },
  { name: 'Midnight Slate', hex: '#081018' },
];

const STORAGE_KEY = 'flip_clock_prefs_v2';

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

    const clockTheme =
      parsed.clockTheme && Object.values(ClockTheme).includes(parsed.clockTheme)
        ? parsed.clockTheme
        : ClockTheme.CLASSIC_PAIRED;
    const legacyCardMap: Record<string, FlipCardStyle> = {
      SPLIT_OBSIDIAN: FlipCardStyle.CLASSIC_SPLIT,
      RETRO_IVORY: FlipCardStyle.RETRO_SPLIT,
      NEON_GLASS: FlipCardStyle.NEON_SPLIT,
      PINE_MATTE: FlipCardStyle.PINE_SPLIT,
    };
    const rawCardStyle = parsed.cardStyle as string | undefined;
    const cardStyle = rawCardStyle
      ? legacyCardMap[rawCardStyle] ??
        (Object.values(FlipCardStyle).includes(rawCardStyle as FlipCardStyle)
          ? (rawCardStyle as FlipCardStyle)
          : null)
      : null;
    const themeMeta = getClockThemeMeta(clockTheme);
    const digitFont =
      parsed.digitFont && Object.values(ClockFont).includes(parsed.digitFont)
        ? parsed.digitFont
        : themeMeta.defaultFont;

    return {
      clockTheme,
      cardStyle,
      digitFont,
      digitColorHex:
        typeof parsed.digitColorHex === 'string' && /^#[0-9A-Fa-f]{6}$/.test(parsed.digitColorHex)
          ? parsed.digitColorHex.toUpperCase()
          : themeMeta.defaultDigitColorHex,
      backgroundColorHex:
        typeof parsed.backgroundColorHex === 'string' &&
        /^#[0-9A-Fa-f]{6}$/.test(parsed.backgroundColorHex)
          ? parsed.backgroundColorHex.toUpperCase()
          : themeMeta.defaultBackgroundColorHex,
      showCardBacking: Boolean(parsed.showCardBacking ?? themeMeta.defaultCardBacking),
      flipAnimationEnabled: Boolean(
        parsed.flipAnimationEnabled ?? DEFAULT_CLOCK_SETTINGS.flipAnimationEnabled
      ),
      flipMotionMode:
        parsed.flipMotionMode &&
        Object.values(FlipMotionMode).includes(parsed.flipMotionMode)
          ? parsed.flipMotionMode
          : parsed.flipAnimationEnabled === false
            ? FlipMotionMode.OFF
            : FlipMotionMode.CARD,
      flipSoundEnabled: Boolean(
        parsed.flipSoundEnabled ?? DEFAULT_CLOCK_SETTINGS.flipSoundEnabled
      ),
      flipSound:
        parsed.flipSound && Object.values(FlipSound).includes(parsed.flipSound)
          ? parsed.flipSound
          : DEFAULT_CLOCK_SETTINGS.flipSound,
      ambientFocusSoundEnabled: Boolean(
        parsed.ambientFocusSoundEnabled ?? DEFAULT_CLOCK_SETTINGS.ambientFocusSoundEnabled
      ),
      ambientSound:
        parsed.ambientSound && Object.values(AmbientSound).includes(parsed.ambientSound)
          ? parsed.ambientSound
          : DEFAULT_CLOCK_SETTINGS.ambientSound,
      hourlyChimeEnabled: Boolean(
        parsed.hourlyChimeEnabled ?? DEFAULT_CLOCK_SETTINGS.hourlyChimeEnabled
      ),
      is24Hour: Boolean(parsed.is24Hour ?? DEFAULT_CLOCK_SETTINGS.is24Hour),
      showSeconds: Boolean(parsed.showSeconds ?? DEFAULT_CLOCK_SETTINGS.showSeconds),
      showDate: Boolean(parsed.showDate ?? DEFAULT_CLOCK_SETTINGS.showDate),
      showBattery: Boolean(parsed.showBattery ?? DEFAULT_CLOCK_SETTINGS.showBattery),
      leadingZeroHour: Boolean(parsed.leadingZeroHour ?? DEFAULT_CLOCK_SETTINGS.leadingZeroHour),
      pomodoroFocusMinutes: Math.min(
        90,
        Math.max(1, Number(parsed.pomodoroFocusMinutes ?? DEFAULT_CLOCK_SETTINGS.pomodoroFocusMinutes))
      ),
      pomodoroBreakMinutes: Math.min(
        30,
        Math.max(1, Number(parsed.pomodoroBreakMinutes ?? DEFAULT_CLOCK_SETTINGS.pomodoroBreakMinutes))
      ),
      pomodoroBreakEnabled: Boolean(
        parsed.pomodoroBreakEnabled ?? DEFAULT_CLOCK_SETTINGS.pomodoroBreakEnabled
      ),
      pomodoroAutoLoop: Boolean(
        parsed.pomodoroAutoLoop ?? DEFAULT_CLOCK_SETTINGS.pomodoroAutoLoop
      ),
      soundAlertEnabled: Boolean(
        parsed.soundAlertEnabled ?? DEFAULT_CLOCK_SETTINGS.soundAlertEnabled
      ),
      alarmSound:
        parsed.alarmSound && Object.values(AlarmSound).includes(parsed.alarmSound)
          ? parsed.alarmSound
          : DEFAULT_CLOCK_SETTINGS.alarmSound,
      vibrationAlertEnabled: Boolean(
        parsed.vibrationAlertEnabled ?? DEFAULT_CLOCK_SETTINGS.vibrationAlertEnabled
      ),
      keepScreenOn: Boolean(parsed.keepScreenOn ?? DEFAULT_CLOCK_SETTINGS.keepScreenOn),
      oledBurnInProtection: Boolean(
        parsed.oledBurnInProtection ?? DEFAULT_CLOCK_SETTINGS.oledBurnInProtection
      ),
      doubleTapPauseEnabled: Boolean(
        parsed.doubleTapPauseEnabled ?? DEFAULT_CLOCK_SETTINGS.doubleTapPauseEnabled
      ),
      swipeBrightnessEnabled: Boolean(
        parsed.swipeBrightnessEnabled ?? DEFAULT_CLOCK_SETTINGS.swipeBrightnessEnabled
      ),
      brightnessLevel: Math.min(
        1,
        Math.max(0.15, Number(parsed.brightnessLevel ?? DEFAULT_CLOCK_SETTINGS.brightnessLevel))
      ),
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
  const num = parseInt(clean.length === 6 ? clean : 'DCDCDC', 16);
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

export interface ReminderItem {
  id: string;
  title: string;
  triggerAtMs: number;
  enabled: boolean;
  createdAtMs: number;
}

const REMINDERS_STORAGE_KEY = 'flip_clock_reminders_v1';

export function loadReminders(): ReminderItem[] {
  try {
    const raw = window.localStorage.getItem(REMINDERS_STORAGE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    if (!Array.isArray(parsed)) return [];
    return parsed
      .filter(
        (item): item is ReminderItem =>
          Boolean(item) &&
          typeof item.id === 'string' &&
          typeof item.title === 'string' &&
          typeof item.triggerAtMs === 'number' &&
          Number.isFinite(item.triggerAtMs)
      )
      .map((item) => ({
        id: item.id,
        title: item.title,
        triggerAtMs: item.triggerAtMs,
        enabled: item.enabled !== false,
        createdAtMs: typeof item.createdAtMs === 'number' ? item.createdAtMs : item.triggerAtMs,
      }))
      .sort((a, b) => a.triggerAtMs - b.triggerAtMs);
  } catch {
    return [];
  }
}

export function saveReminders(items: ReminderItem[]): void {
  try {
    window.localStorage.setItem(REMINDERS_STORAGE_KEY, JSON.stringify(items));
  } catch {
    // Ignore storage quota failures
  }
}

