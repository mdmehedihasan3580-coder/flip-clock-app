import React, { useEffect } from 'react';
import { X } from 'lucide-react';
import {
  BACKGROUND_PRESETS,
  ClockSettings,
  DIGIT_COLOR_PRESETS,
  ORIENTATION_MODES,
  hexToRgb,
  rgbToHex,
} from '../types/clock';

interface SheetContainerProps {
  title: string;
  onDismiss: () => void;
  children: React.ReactNode;
}

const SheetContainer: React.FC<SheetContainerProps> = ({ title, onDismiss, children }) => {
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onDismiss();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onDismiss]);

  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center bg-black/65 backdrop-blur-[2px]"
      onClick={onDismiss}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <div
        className="animate-sheet-up w-full max-w-[540px] max-h-[84vh] bg-[#141414] text-white rounded-t-[28px] border-t border-x border-[#262626] flex flex-col overflow-hidden shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Drag Handle */}
        <div className="pt-3 pb-1 flex justify-center shrink-0">
          <div className="w-10 h-1 rounded-full bg-[#3A3A3A]" />
        </div>

        {/* Sheet Header */}
        <div className="px-5 pt-1 pb-3 flex items-center justify-between shrink-0">
          <h2 className="text-[18px] font-bold text-white tracking-tight">{title}</h2>
          <button
            type="button"
            onClick={onDismiss}
            aria-label={`Close ${title}`}
            className="w-9 h-9 rounded-full flex items-center justify-center text-[#888888] hover:text-white hover:bg-[#222222] transition-colors cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Scrollable Sheet Body */}
        <div className="px-5 pb-7 overflow-y-auto flex flex-col gap-4">{children}</div>
      </div>
    </div>
  );
};

interface ColorThemeSheetProps {
  settings: ClockSettings;
  onUpdateSettings: (updated: ClockSettings) => void;
  onDismiss: () => void;
}

export const ColorThemeSheet: React.FC<ColorThemeSheetProps> = ({
  settings,
  onUpdateSettings,
  onDismiss,
}) => {
  const { r, g, b } = hexToRgb(settings.digitColorHex);

  return (
    <SheetContainer title="Appearance & Colors" onDismiss={onDismiss}>
      <div className="flex flex-col gap-3">
        <span className="text-[13px] font-semibold text-[#9E9E9E]">Digit Color</span>
        <div className="flex items-center flex-wrap gap-3">
          {DIGIT_COLOR_PRESETS.map((preset) => {
            const selected = settings.digitColorHex.toUpperCase() === preset.hex.toUpperCase();
            return (
              <button
                key={preset.hex}
                type="button"
                title={preset.name}
                aria-label={`Digit color ${preset.name}`}
                onClick={() => onUpdateSettings({ ...settings, digitColorHex: preset.hex })}
                className="w-9 h-9 rounded-full cursor-pointer transition-transform duration-150 hover:scale-105 active:scale-95"
                style={{
                  backgroundColor: preset.hex,
                  border: selected ? '3px solid #00ACC1' : '1px solid #3A3A3A',
                }}
              />
            );
          })}
        </div>
      </div>

      {/* Custom RGB Sliders */}
      <div className="flex flex-col gap-3 pt-1">
        <RgbChannelSlider
          label="R"
          value={r}
          activeColor="#FF5252"
          onChange={(newR) =>
            onUpdateSettings({ ...settings, digitColorHex: rgbToHex(newR, g, b) })
          }
        />
        <RgbChannelSlider
          label="G"
          value={g}
          activeColor="#00E676"
          onChange={(newG) =>
            onUpdateSettings({ ...settings, digitColorHex: rgbToHex(r, newG, b) })
          }
        />
        <RgbChannelSlider
          label="B"
          value={b}
          activeColor="#40C4FF"
          onChange={(newB) =>
            onUpdateSettings({ ...settings, digitColorHex: rgbToHex(r, g, newB) })
          }
        />
      </div>

      <div className="h-px bg-[#262626] my-1" />

      {/* Background Presets */}
      <div className="flex flex-col gap-2.5">
        <span className="text-[13px] font-semibold text-[#9E9E9E]">Background</span>
        <div className="grid grid-cols-3 gap-2">
          {BACKGROUND_PRESETS.map((preset) => {
            const selected = settings.backgroundColorHex.toUpperCase() === preset.hex.toUpperCase();
            return (
              <button
                key={preset.hex}
                type="button"
                onClick={() => onUpdateSettings({ ...settings, backgroundColorHex: preset.hex })}
                className="py-2.5 px-2 rounded-xl text-[11px] font-medium text-white text-center whitespace-nowrap truncate cursor-pointer transition-colors"
                style={{
                  backgroundColor: preset.hex,
                  border: selected ? '2px solid #00ACC1' : '1px solid #333333',
                }}
              >
                {preset.name}
              </button>
            );
          })}
        </div>
      </div>

      <SettingSwitchRow
        title="Flip Card Backing"
        subtitle="Show dark tile behind each digit"
        checked={settings.showCardBacking}
        onChange={(checked) => onUpdateSettings({ ...settings, showCardBacking: checked })}
      />

      <SettingSwitchRow
        title="3D Flip Animation"
        subtitle="Animate digits when time updates"
        checked={settings.flipAnimationEnabled}
        onChange={(checked) => onUpdateSettings({ ...settings, flipAnimationEnabled: checked })}
      />
    </SheetContainer>
  );
};

interface SettingsSheetProps {
  settings: ClockSettings;
  onUpdateSettings: (updated: ClockSettings) => void;
  onDismiss: () => void;
}

export const SettingsSheet: React.FC<SettingsSheetProps> = ({
  settings,
  onUpdateSettings,
  onDismiss,
}) => {
  return (
    <SheetContainer title="Settings" onDismiss={onDismiss}>
      <SectionTitle text="Clock" />
      <SettingSwitchRow
        title="24-Hour Format"
        subtitle="Hide AM/PM and use 00–23 hours"
        checked={settings.is24Hour}
        onChange={(checked) => onUpdateSettings({ ...settings, is24Hour: checked })}
      />
      <SettingSwitchRow
        title="Show Seconds"
        subtitle="Display small flip seconds in corner"
        checked={settings.showSeconds}
        onChange={(checked) => onUpdateSettings({ ...settings, showSeconds: checked })}
      />
      <SettingSwitchRow
        title="Leading Zero on Hours"
        subtitle="Show 02 instead of 2 in 12-hour mode"
        checked={settings.leadingZeroHour}
        onChange={(checked) => onUpdateSettings({ ...settings, leadingZeroHour: checked })}
      />

      <div className="h-px bg-[#262626] my-1" />
      <SectionTitle text="Pomodoro Timer" />

      <DurationSlider
        label="Focus Duration"
        value={settings.pomodoroFocusMinutes}
        min={1}
        max={90}
        onChange={(val) => onUpdateSettings({ ...settings, pomodoroFocusMinutes: val })}
      />

      <DurationSlider
        label="Break Duration"
        value={settings.pomodoroBreakMinutes}
        min={1}
        max={30}
        onChange={(val) => onUpdateSettings({ ...settings, pomodoroBreakMinutes: val })}
      />

      <SettingSwitchRow
        title="Completion Sound"
        subtitle="Play chime when Pomodoro ends"
        checked={settings.soundAlertEnabled}
        onChange={(checked) => onUpdateSettings({ ...settings, soundAlertEnabled: checked })}
      />
      <SettingSwitchRow
        title="Completion Vibration"
        subtitle="Vibrate when Pomodoro ends"
        checked={settings.vibrationAlertEnabled}
        onChange={(checked) => onUpdateSettings({ ...settings, vibrationAlertEnabled: checked })}
      />

      <div className="h-px bg-[#262626] my-1" />
      <SectionTitle text="Display & Orientation" />

      <div className="grid grid-cols-3 gap-2">
        {ORIENTATION_MODES.map((mode) => {
          const selected = settings.orientationMode === mode.id;
          return (
            <button
              key={mode.id}
              type="button"
              onClick={() => onUpdateSettings({ ...settings, orientationMode: mode.id })}
              className={`py-2.5 px-2 rounded-[10px] text-[11px] font-semibold whitespace-nowrap truncate cursor-pointer transition-colors ${
                selected
                  ? 'bg-[#00ACC1] text-black'
                  : 'bg-[#222222] text-white hover:bg-[#2C2C2C]'
              }`}
            >
              {mode.label}
            </button>
          );
        })}
      </div>

      <SettingSwitchRow
        title="Keep Screen Awake"
        subtitle="Prevent screen from sleeping while open"
        checked={settings.keepScreenOn}
        onChange={(checked) => onUpdateSettings({ ...settings, keepScreenOn: checked })}
      />
      <SettingSwitchRow
        title="Immersive Fullscreen"
        subtitle="Toggle browser fullscreen mode"
        checked={settings.immersiveFullscreen}
        onChange={(checked) => onUpdateSettings({ ...settings, immersiveFullscreen: checked })}
      />
      <SettingSwitchRow
        title="Floating Color Button"
        subtitle="Show quick color picker tab on left edge"
        checked={settings.showFloatingColorButton}
        onChange={(checked) =>
          onUpdateSettings({ ...settings, showFloatingColorButton: checked })
        }
      />
    </SheetContainer>
  );
};

const SectionTitle: React.FC<{ text: string }> = ({ text }) => (
  <h3 className="text-[12px] font-bold tracking-[0.08em] uppercase text-[#00ACC1]">{text}</h3>
);

interface SettingSwitchRowProps {
  title: string;
  subtitle: string;
  checked: boolean;
  onChange: (checked: boolean) => void;
}

const SettingSwitchRow: React.FC<SettingSwitchRowProps> = ({
  title,
  subtitle,
  checked,
  onChange,
}) => (
  <button
    type="button"
    role="switch"
    aria-checked={checked}
    onClick={() => onChange(!checked)}
    className="w-full flex items-center justify-between gap-3 py-1 text-left cursor-pointer group"
  >
    <div className="flex flex-col flex-1 min-w-0">
      <span className="text-[14px] font-medium text-white group-hover:text-white/95">
        {title}
      </span>
      <span className="text-[12px] text-[#888888] leading-snug">{subtitle}</span>
    </div>
    <span
      className={`relative inline-flex h-[26px] w-[46px] shrink-0 items-center rounded-full transition-colors duration-150 ${
        checked ? 'bg-[#00ACC1]' : 'bg-[#2B2B2B]'
      }`}
    >
      <span
        className={`inline-block h-[20px] w-[20px] rounded-full transition-transform duration-150 ${
          checked ? 'translate-x-[23px] bg-white' : 'translate-x-[3px] bg-[#AAAAAA]'
        }`}
      />
    </span>
  </button>
);

interface RgbChannelSliderProps {
  label: string;
  value: number;
  activeColor: string;
  onChange: (value: number) => void;
}

const RgbChannelSlider: React.FC<RgbChannelSliderProps> = ({
  label,
  value,
  activeColor,
  onChange,
}) => {
  const pct = (value / 255) * 100;
  return (
    <div className="flex items-center gap-3">
      <span className="text-[13px] font-bold w-4" style={{ color: activeColor }}>
        {label}
      </span>
      <input
        type="range"
        min={0}
        max={255}
        value={value}
        aria-label={`${label} channel`}
        onChange={(e) => onChange(Number(e.target.value))}
        className="flip-slider flex-1"
        style={
          {
            '--slider-color': activeColor,
            background: `linear-gradient(to right, ${activeColor} 0%, ${activeColor} ${pct}%, #2E2E2E ${pct}%, #2E2E2E 100%)`,
          } as React.CSSProperties
        }
      />
      <span className="text-[12px] text-[#CCCCCC] tabular-nums w-8 text-right">{value}</span>
    </div>
  );
};

interface DurationSliderProps {
  label: string;
  value: number;
  min: number;
  max: number;
  onChange: (value: number) => void;
}

const DurationSlider: React.FC<DurationSliderProps> = ({
  label,
  value,
  min,
  max,
  onChange,
}) => {
  const pct = ((value - min) / (max - min)) * 100;
  return (
    <div className="flex flex-col gap-2">
      <div className="flex items-center justify-between">
        <span className="text-[14px] text-white font-medium">{label}</span>
        <span className="text-[14px] text-[#00ACC1] font-bold tabular-nums">{value} min</span>
      </div>
      <input
        type="range"
        min={min}
        max={max}
        value={value}
        aria-label={label}
        onChange={(e) => onChange(Number(e.target.value))}
        className="flip-slider w-full"
        style={
          {
            '--slider-color': '#00ACC1',
            background: `linear-gradient(to right, #00ACC1 0%, #00ACC1 ${pct}%, #2E2E2E ${pct}%, #2E2E2E 100%)`,
          } as React.CSSProperties
        }
      />
    </div>
  );
};
