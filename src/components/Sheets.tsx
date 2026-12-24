import React, { useEffect, useRef, useState } from 'react';
import {
  AlarmClock,
  ArrowUpRight,
  BatteryCharging,
  Bell,
  Calendar,
  Check,
  ChevronDown,
  ChevronLeft,
  ChevronRight,
  Clock,
  CloudRain,
  Download,
  Globe,
  Hash,
  LayoutGrid,
  Maximize2,
  MousePointerClick,
  Play,
  RectangleHorizontal,
  RotateCw,
  Settings,
  ShieldCheck,
  Smartphone,
  Sun,
  SunMedium,
  Timer,
  Vibrate,
  Volume2,
  X,
} from 'lucide-react';
import {
  ALARM_SOUNDS,
  AMBIENT_SOUNDS,
  APP_VERSION,
  AUTHOR_NAME,
  BACKGROUND_PRESETS,
  CLOCK_FONTS,
  CLOCK_THEMES,
  ClockSettings,
  ClockTheme,
  DIGIT_COLOR_PRESETS,
  FLIP_CARD_STYLES,
  FLIP_MOTION_MODES,
  FLIP_SOUNDS,
  FlipCardStyle,
  FlipMotionMode,
  FlipSound,
  GITHUB_PROFILE_URL,
  ORIENTATION_MODES,
  PORTFOLIO_URL,
  SOFTWARE_HUB_URL,
  getClockFontMeta,
  getFlipCardStyleMeta,
  hexToRgb,
  resolveClockThemeAtmosphere,
  resolveEffectiveCardStyle,
  rgbToHex,
} from '../types/clock';
import { FlipColonDots, FlipDigitPair } from './FlipDigits';
import {
  playHourlyChime,
  previewAlarmSound,
  previewAmbientSound,
  previewFlipSound,
} from '../utils/alertHelper';
import { measureFontOpticalShift, useFontsLoadedVersion } from '../utils/fontMetrics';

interface PopupContainerProps {
  title: string;
  subtitle?: string;
  onDismiss: () => void;
  headerExtra?: React.ReactNode;
  scrollableBody?: boolean;
  children: React.ReactNode;
}

const ApplePopupDialog: React.FC<PopupContainerProps> = ({
  title,
  subtitle,
  onDismiss,
  headerExtra,
  scrollableBody = true,
  children,
}) => {
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onDismiss();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onDismiss]);

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-md"
      onClick={onDismiss}
      onPointerDown={(e) => e.stopPropagation()}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <div
        className={`animate-popup-in w-full max-w-[430px] ${
          scrollableBody ? 'max-h-[86vh]' : 'h-[min(82vh,640px)]'
        } bg-[#161618]/95 text-white rounded-[28px] border border-white/12 flex flex-col overflow-hidden shadow-[0_24px_80px_rgba(0,0,0,0.8)]`}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="px-5 pt-4 pb-3 flex items-center justify-between shrink-0">
          <div className="flex flex-col gap-0.5">
            <h2 className="text-[18px] font-bold text-white tracking-tight">{title}</h2>
            {subtitle && <span className="text-[12px] text-[#8E8E93]">{subtitle}</span>}
          </div>
          <button
            type="button"
            onClick={onDismiss}
            aria-label={`Close ${title}`}
            className="w-8 h-8 rounded-full bg-[#262629] flex items-center justify-center text-[#AFAFB4] hover:text-white hover:bg-[#323236] transition-colors cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {headerExtra && <div className="px-5 pb-3 shrink-0">{headerExtra}</div>}

        <div className="h-px bg-white/8 shrink-0" />

        {scrollableBody ? (
          /* Scrollable Body (uses block + space-y-4 so children NEVER flex-shrink/collapse) */
          <div className="apple-scroll px-5 py-4 overflow-y-auto flex-1 min-h-0 space-y-4">
            {children}
          </div>
        ) : (
          <div className="flex-1 min-h-0 flex flex-col overflow-hidden">
            {children}
          </div>
        )}
      </div>
    </div>
  );
};

interface TimerSettingsSheetProps {
  settings: ClockSettings;
  onUpdateSettings: (updated: ClockSettings) => void;
  onDismiss: () => void;
}

const FOCUS_PRESETS = [15, 25, 45, 60];
const BREAK_PRESETS = [5, 10, 15];

export const TimerSettingsSheet: React.FC<TimerSettingsSheetProps> = ({
  settings,
  onUpdateSettings,
  onDismiss,
}) => {
  return (
    <ApplePopupDialog
      title="Time Settings"
      subtitle="Pomodoro timer"
      onDismiss={onDismiss}
    >
      <InsetGroupCard>
        <div className="p-3.5 space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-[14px] font-medium text-white">Focus Session</span>
            <span className="text-[14px] font-semibold text-[#00ACC1] tabular-nums">
              {settings.pomodoroFocusMinutes} min
            </span>
          </div>

          <div className="grid grid-cols-4 gap-2">
            {FOCUS_PRESETS.map((preset) => {
              const active = settings.pomodoroFocusMinutes === preset;
              return (
                <button
                  key={preset}
                  type="button"
                  onClick={() =>
                    onUpdateSettings({ ...settings, pomodoroFocusMinutes: preset })
                  }
                  className={`py-1.5 rounded-[10px] text-[12px] font-semibold tabular-nums cursor-pointer transition-colors border ${
                    active
                      ? 'bg-[#00ACC1] text-black border-transparent'
                      : 'bg-[#28282C] text-[#D1D1D6] border-white/6 hover:bg-[#323237]'
                  }`}
                >
                  {preset}m
                </button>
              );
            })}
          </div>

          <DurationSlider
            label="Duration"
            value={settings.pomodoroFocusMinutes}
            min={1}
            max={90}
            onChange={(val) => onUpdateSettings({ ...settings, pomodoroFocusMinutes: val })}
          />

          <div className="h-px bg-white/8" />

          <div className="flex items-center justify-between">
            <div className="flex flex-col">
              <span className="text-[14px] font-medium text-white">Include Break</span>
              <span className="text-[11px] text-[#98989E]">
                {settings.pomodoroBreakEnabled
                  ? 'Rest period after focus'
                  : 'Continuous focus sessions'}
              </span>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={settings.pomodoroBreakEnabled}
              aria-label="Include Break"
              onClick={() =>
                onUpdateSettings({
                  ...settings,
                  pomodoroBreakEnabled: !settings.pomodoroBreakEnabled,
                })
              }
              className={`relative inline-flex h-[24px] w-[44px] shrink-0 items-center rounded-full transition-colors duration-150 cursor-pointer ${
                settings.pomodoroBreakEnabled ? 'bg-[#00ACC1]' : 'bg-[#3A3A3E]'
              }`}
            >
              <span
                className={`inline-block h-[18px] w-[18px] rounded-full transition-transform duration-150 ${
                  settings.pomodoroBreakEnabled
                    ? 'translate-x-[23px] bg-white'
                    : 'translate-x-[3px] bg-[#AEAEB2]'
                }`}
              />
            </button>
          </div>

          {settings.pomodoroBreakEnabled && (
            <>
              <div className="flex items-center justify-between pt-1">
                <span className="text-[13px] font-medium text-[#E5E5EA]">Break Duration</span>
                <span className="text-[13px] font-semibold text-[#00ACC1] tabular-nums">
                  {settings.pomodoroBreakMinutes} min
                </span>
              </div>

              <div className="grid grid-cols-3 gap-2">
                {BREAK_PRESETS.map((preset) => {
                  const active = settings.pomodoroBreakMinutes === preset;
                  return (
                    <button
                      key={preset}
                      type="button"
                      onClick={() =>
                        onUpdateSettings({ ...settings, pomodoroBreakMinutes: preset })
                      }
                      className={`py-1.5 rounded-[10px] text-[12px] font-semibold tabular-nums cursor-pointer transition-colors border ${
                        active
                          ? 'bg-[#00ACC1] text-black border-transparent'
                          : 'bg-[#28282C] text-[#D1D1D6] border-white/6 hover:bg-[#323237]'
                      }`}
                    >
                      {preset}m
                    </button>
                  );
                })}
              </div>

              <DurationSlider
                label="Break"
                value={settings.pomodoroBreakMinutes}
                min={1}
                max={30}
                onChange={(val) => onUpdateSettings({ ...settings, pomodoroBreakMinutes: val })}
              />
            </>
          )}
        </div>
      </InsetGroupCard>

      <SectionLabel text="Cycle & Alerts" />
      <InsetGroupCard>
        <SettingSwitchRow
          title="Auto-Loop Cycles"
          subtitle="Start next session automatically"
          checked={settings.pomodoroAutoLoop}
          onChange={(checked) => onUpdateSettings({ ...settings, pomodoroAutoLoop: checked })}
        />
        <InsetDivider />
        <SettingSwitchRow
          title="Focus Ambience"
          subtitle="Soft rain during focus"
          checked={settings.ambientFocusSoundEnabled}
          onChange={(checked) =>
            onUpdateSettings({ ...settings, ambientFocusSoundEnabled: checked })
          }
          trailingExtra={
            <TestSoundButton onClick={() => previewAmbientSound(settings.ambientSound)} />
          }
        />
        <InsetDivider />
        <SettingSwitchRow
          title="Completion Alarm"
          subtitle="Chime when timer ends"
          checked={settings.soundAlertEnabled}
          onChange={(checked) => onUpdateSettings({ ...settings, soundAlertEnabled: checked })}
          trailingExtra={
            <TestSoundButton onClick={() => previewAlarmSound(settings.alarmSound)} />
          }
        />
        <InsetDivider />
        <SettingSwitchRow
          title="Flip Leaf Sound"
          subtitle="Soft click on flip"
          checked={settings.flipSoundEnabled}
          onChange={(checked) => onUpdateSettings({ ...settings, flipSoundEnabled: checked })}
          trailingExtra={<TestSoundButton onClick={() => previewFlipSound(settings.flipSound)} />}
        />
        <InsetDivider />
        <SettingSwitchRow
          title="Vibration"
          subtitle="Haptic pulse on finish"
          checked={settings.vibrationAlertEnabled}
          onChange={(checked) =>
            onUpdateSettings({ ...settings, vibrationAlertEnabled: checked })
          }
        />
      </InsetGroupCard>
    </ApplePopupDialog>
  );
};

interface SettingsSheetProps {
  settings: ClockSettings;
  onUpdateSettings: (updated: ClockSettings) => void;
  onDismiss: () => void;
}

const TABS = ['Theme', 'Clock', 'Sound & Display', 'About'] as const;

type SoundPickerType = 'flip' | 'ambient' | 'alarm';

const TICK_HEIGHTS = [10, 18, 12, 12, 22, 12, 12, 18, 12, 12, 24] as const;

const ClockTickDivider: React.FC<{ side: 'left' | 'right' }> = ({ side }) => (
  <div
    aria-hidden="true"
    className={`flex items-center gap-[4px] sm:gap-[6px] shrink-0 ${side === 'right' ? 'flex-row-reverse' : ''}`}
  >
    {TICK_HEIGHTS.map((h, idx) => {
      const baseOpacity = 0.18 + (idx / (TICK_HEIGHTS.length - 1)) * 0.58;
      // Ripple outward smoothly from the logo (index 10 -> 0)
      const delayMs = (TICK_HEIGHTS.length - 1 - idx) * 110;
      return (
        <span
          key={idx}
          className="w-[1.5px] rounded-full bg-[#26C6DA] animate-about-tick"
          style={{
            height: `${h}px`,
            opacity: baseOpacity,
            ['--tick-base' as string]: baseOpacity.toFixed(2),
            animationDelay: `${delayMs}ms`,
          }}
        />
      );
    })}
  </div>
);

const AboutTabPanel: React.FC = () => {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const [panelHeight, setPanelHeight] = useState<number>(480);

  useEffect(() => {
    const el = containerRef.current;
    if (!el) return;
    const update = () => {
      const h = el.clientHeight;
      if (h > 0) setPanelHeight(h);
    };
    update();
    if (typeof ResizeObserver === 'undefined') return;
    const ro = new ResizeObserver(update);
    ro.observe(el);
    return () => ro.disconnect();
  }, []);

  const isCompact = panelHeight < 340;
  const isMedium = panelHeight >= 340 && panelHeight < 440;

  if (isCompact) {
    return (
      <div
        ref={containerRef}
        className="w-full h-full shrink-0 snap-start snap-always overflow-hidden px-5 py-3 flex flex-col gap-2.5"
      >
        <div className="flex-1 min-h-0 rounded-[20px] bg-[#161B20] border border-white/10 px-4 flex items-center justify-between gap-3 relative overflow-hidden">
          <div
            aria-hidden="true"
            className="absolute left-12 top-1/2 w-36 h-36 rounded-full bg-[#00ACC1]/18 blur-2xl pointer-events-none animate-about-glow"
          />
          <div className="relative flex items-center gap-3 min-w-0">
            <div className="w-12 h-12 rounded-[14px] bg-white overflow-hidden shrink-0 shadow-[0_8px_20px_rgba(0,0,0,0.45)] animate-about-float">
              <img
                src="./app-icon.svg"
                alt="Flip Clock Icon"
                draggable={false}
                className="w-full h-full object-cover"
              />
            </div>
            <div className="min-w-0">
              <div className="flex items-center gap-2">
                <span className="text-[18px] font-bold text-white tracking-tight truncate">
                  Flip Clock
                </span>
                <span className="px-2 py-[2px] rounded-full bg-[#0D2E36] text-[#4DD0E1] text-[10.5px] font-semibold tabular-nums shrink-0">
                  v{APP_VERSION}
                </span>
              </div>
              <div className="text-[11.5px] text-[#9CA3AF] truncate mt-0.5">
                Clock · Pomodoro · Stopwatch
              </div>
            </div>
          </div>
          <div className="relative text-right shrink-0 pl-2">
            <div className="text-[10px] text-[#8E989F]">Developer</div>
            <div className="text-[12px] font-semibold text-white truncate max-w-[140px]">
              {AUTHOR_NAME}
            </div>
          </div>
        </div>

        <div className="flex-1 min-h-0 flex items-stretch gap-2.5">
          <a
            href={SOFTWARE_HUB_URL}
            target="_blank"
            rel="noopener noreferrer"
            draggable={false}
            className="flex-[1.45] min-w-0 rounded-[18px] bg-[#0D2228] hover:bg-[#122D35] border border-[#26C6DA]/30 px-3.5 py-2.5 flex flex-col justify-between transition-colors cursor-pointer group"
          >
            <div className="flex items-center justify-between gap-2">
              <div className="w-8 h-8 rounded-[10px] bg-[#26C6DA] text-[#041C21] flex items-center justify-center shrink-0">
                <Download className="w-4 h-4" strokeWidth={2.4} />
              </div>
              <ArrowUpRight className="w-4 h-4 text-[#4DD0E1] group-hover:translate-x-0.5 group-hover:-translate-y-0.5 transition-transform shrink-0" />
            </div>
            <div className="min-w-0">
              <div className="text-[13px] font-semibold text-white truncate">Software Hub</div>
              <div className="text-[10.5px] text-[#94BAC2] truncate">Apps &amp; PC (.exe)</div>
            </div>
          </a>

          <a
            href={GITHUB_PROFILE_URL}
            target="_blank"
            rel="noopener noreferrer"
            draggable={false}
            className="flex-1 min-w-0 rounded-[18px] bg-[#1A1E20] hover:bg-[#22272A] border border-white/10 px-3 py-2.5 flex flex-col justify-between transition-colors cursor-pointer group"
          >
            <div className="flex items-center justify-between gap-2">
              <div className="w-8 h-8 rounded-[10px] bg-[#2D3439] text-white flex items-center justify-center shrink-0">
                <svg viewBox="0 0 24 24" className="w-[17px] h-[17px] fill-current" aria-hidden="true">
                  <path d="M12 .5C5.65.5.5 5.65.5 12c0 5.08 3.29 9.39 7.86 10.91.57.11.78-.25.78-.55 0-.27-.01-1.17-.02-2.12-3.2.69-3.87-1.36-3.87-1.36-.52-1.33-1.28-1.68-1.28-1.68-1.05-.72.08-.7.08-.7 1.16.08 1.77 1.19 1.77 1.19 1.03 1.77 2.7 1.26 3.36.96.1-.75.4-1.26.73-1.55-2.55-.29-5.23-1.28-5.23-5.68 0-1.25.45-2.28 1.18-3.08-.12-.29-.51-1.46.11-3.04 0 0 .97-.31 3.16 1.18a10.9 10.9 0 0 1 5.76 0c2.19-1.49 3.16-1.18 3.16-1.18.62 1.58.23 2.75.11 3.04.74.8 1.18 1.83 1.18 3.08 0 4.41-2.69 5.39-5.25 5.67.41.36.78 1.06.78 2.14 0 1.55-.01 2.79-.01 3.17 0 .31.21.67.79.55A11.51 11.51 0 0 0 23.5 12C23.5 5.65 18.35.5 12 .5Z" />
                </svg>
              </div>
              <ArrowUpRight className="w-4 h-4 text-[#8E989F] group-hover:text-white transition-colors shrink-0" />
            </div>
            <div className="min-w-0">
              <div className="text-[13px] font-semibold text-white truncate">GitHub</div>
              <div className="text-[10.5px] text-[#8E989F] truncate">Releases</div>
            </div>
          </a>

          <a
            href={PORTFOLIO_URL}
            target="_blank"
            rel="noopener noreferrer"
            draggable={false}
            className="flex-1 min-w-0 rounded-[18px] bg-[#1A1E20] hover:bg-[#22272A] border border-white/10 px-3 py-2.5 flex flex-col justify-between transition-colors cursor-pointer group"
          >
            <div className="flex items-center justify-between gap-2">
              <div className="w-8 h-8 rounded-[10px] bg-[#253238] text-[#9BE8FF] flex items-center justify-center shrink-0">
                <Globe className="w-[17px] h-[17px]" />
              </div>
              <ArrowUpRight className="w-4 h-4 text-[#8E989F] group-hover:text-white transition-colors shrink-0" />
            </div>
            <div className="min-w-0">
              <div className="text-[13px] font-semibold text-white truncate">Portfolio</div>
              <div className="text-[10.5px] text-[#8E989F] truncate">Projects</div>
            </div>
          </a>
        </div>
      </div>
    );
  }

  return (
    <div
      ref={containerRef}
      className="w-full h-full shrink-0 snap-start snap-always overflow-hidden px-5 py-3.5 flex flex-col gap-3"
    >
      {/* Generous Open Hero Zone (Ready for ambient clock-tick + floating logo animation) */}
      <div className="flex-1 min-h-0 flex flex-col items-center justify-center relative">
        <div
          aria-hidden="true"
          className="absolute left-1/2 top-[45%] w-[280px] h-[160px] rounded-full bg-[#00ACC1]/20 blur-3xl pointer-events-none animate-about-glow"
        />
        <div className="relative w-full flex items-center justify-center gap-2.5 sm:gap-4 min-w-0">
          <ClockTickDivider side="left" />
          <div
            className={`${
              isMedium ? 'w-[64px] h-[64px] rounded-[17px]' : 'w-[76px] h-[76px] rounded-[20px]'
            } bg-white overflow-hidden shrink-0 shadow-[0_12px_32px_rgba(0,0,0,0.48)] animate-about-float`}
          >
            <img
              src="./app-icon.svg"
              alt="Flip Clock Icon"
              draggable={false}
              className="w-full h-full object-cover"
            />
          </div>
          <ClockTickDivider side="right" />
        </div>
        <div
          className={`relative ${
            isMedium ? 'text-[22px] mt-2.5' : 'text-[25px] mt-3'
          } font-bold text-white tracking-tight leading-tight`}
        >
          Flip Clock
        </div>
        <div className="relative text-[12.5px] text-[#9CA3AF] mt-1">
          Clock · Pomodoro · Stopwatch
        </div>
      </div>

      {/* Developer & Version Card */}
      <div className="shrink-0 w-full rounded-[18px] bg-[#1A1E20] border border-white/10 overflow-hidden">
        <div
          className={`px-4 ${
            isMedium ? 'py-2' : 'py-2.5'
          } flex items-center justify-between gap-3`}
        >
          <span className="text-[13px] text-[#9CA3AF]">Developer</span>
          <span className="text-[13.5px] font-semibold text-white truncate">
            {AUTHOR_NAME}
          </span>
        </div>
        <div className="h-px bg-white/8 mx-4" />
        <div
          className={`px-4 ${
            isMedium ? 'py-2' : 'py-2.5'
          } flex items-center justify-between gap-3`}
        >
          <span className="text-[13px] text-[#9CA3AF]">Version</span>
          <span className="px-3 py-[2px] rounded-full bg-[#0D2E36] text-[#4DD0E1] text-[12px] font-semibold tabular-nums">
            v{APP_VERSION}
          </span>
        </div>
      </div>

      {/* Unified Links Card: Software Hub, GitHub & Portfolio */}
      <div className="shrink-0 w-full rounded-[20px] bg-[#1A1E20] border border-white/10 overflow-hidden">
        <a
          href={SOFTWARE_HUB_URL}
          target="_blank"
          rel="noopener noreferrer"
          draggable={false}
          className={`px-3.5 ${
            isMedium ? 'py-2.5' : 'py-3'
          } flex items-center justify-between gap-3 bg-[#0D2228]/75 hover:bg-[#122D35] transition-colors cursor-pointer group`}
        >
          <div className="flex items-center gap-3 min-w-0">
            <div
              className={`${
                isMedium ? 'w-9 h-9 rounded-[10px]' : 'w-10 h-10 rounded-[11px]'
              } bg-[#26C6DA] text-[#041C21] flex items-center justify-center shrink-0`}
            >
              <Download className="w-[19px] h-[19px]" strokeWidth={2.2} />
            </div>
            <div className="min-w-0">
              <div className="text-[14.5px] font-semibold text-white leading-snug truncate">
                Software Hub
              </div>
              <div className="text-[11.5px] text-[#94BAC2] truncate">
                Mobile apps &amp; PC software (.exe)
              </div>
            </div>
          </div>
          <ArrowUpRight className="w-[18px] h-[18px] text-[#4DD0E1] group-hover:translate-x-0.5 group-hover:-translate-y-0.5 transition-transform shrink-0 mr-0.5" />
        </a>

        <div className="h-px bg-white/8 mx-4" />

        <a
          href={GITHUB_PROFILE_URL}
          target="_blank"
          rel="noopener noreferrer"
          draggable={false}
          className={`px-3.5 ${
            isMedium ? 'py-2.5' : 'py-3'
          } flex items-center justify-between gap-3 hover:bg-white/[0.04] transition-colors cursor-pointer group`}
        >
          <div className="flex items-center gap-3 min-w-0">
            <div
              className={`${
                isMedium ? 'w-9 h-9 rounded-[10px]' : 'w-10 h-10 rounded-[11px]'
              } bg-[#2D3439] text-white flex items-center justify-center shrink-0`}
            >
              <svg viewBox="0 0 24 24" className="w-5 h-5 fill-current" aria-hidden="true">
                <path d="M12 .5C5.65.5.5 5.65.5 12c0 5.08 3.29 9.39 7.86 10.91.57.11.78-.25.78-.55 0-.27-.01-1.17-.02-2.12-3.2.69-3.87-1.36-3.87-1.36-.52-1.33-1.28-1.68-1.28-1.68-1.05-.72.08-.7.08-.7 1.16.08 1.77 1.19 1.77 1.19 1.03 1.77 2.7 1.26 3.36.96.1-.75.4-1.26.73-1.55-2.55-.29-5.23-1.28-5.23-5.68 0-1.25.45-2.28 1.18-3.08-.12-.29-.51-1.46.11-3.04 0 0 .97-.31 3.16 1.18a10.9 10.9 0 0 1 5.76 0c2.19-1.49 3.16-1.18 3.16-1.18.62 1.58.23 2.75.11 3.04.74.8 1.18 1.83 1.18 3.08 0 4.41-2.69 5.39-5.25 5.67.41.36.78 1.06.78 2.14 0 1.55-.01 2.79-.01 3.17 0 .31.21.67.79.55A11.51 11.51 0 0 0 23.5 12C23.5 5.65 18.35.5 12 .5Z" />
              </svg>
            </div>
            <div className="min-w-0">
              <div className="text-[14.5px] font-semibold text-white leading-snug truncate">
                GitHub
              </div>
              <div className="text-[11.5px] text-[#8E989F] truncate">
                Source code and releases
              </div>
            </div>
          </div>
          <ArrowUpRight className="w-[18px] h-[18px] text-[#8E989F] group-hover:text-white group-hover:translate-x-0.5 group-hover:-translate-y-0.5 transition-all shrink-0 mr-0.5" />
        </a>

        <div className="h-px bg-white/8 mx-4" />

        <a
          href={PORTFOLIO_URL}
          target="_blank"
          rel="noopener noreferrer"
          draggable={false}
          className={`px-3.5 ${
            isMedium ? 'py-2.5' : 'py-3'
          } flex items-center justify-between gap-3 hover:bg-white/[0.04] transition-colors cursor-pointer group`}
        >
          <div className="flex items-center gap-3 min-w-0">
            <div
              className={`${
                isMedium ? 'w-9 h-9 rounded-[10px]' : 'w-10 h-10 rounded-[11px]'
              } bg-[#253238] text-[#9BE8FF] flex items-center justify-center shrink-0`}
            >
              <Globe className="w-5 h-5" />
            </div>
            <div className="min-w-0">
              <div className="text-[14.5px] font-semibold text-white leading-snug truncate">
                Portfolio
              </div>
              <div className="text-[11.5px] text-[#8E989F] truncate">
                Projects and profile
              </div>
            </div>
          </div>
          <ArrowUpRight className="w-[18px] h-[18px] text-[#8E989F] group-hover:text-white group-hover:translate-x-0.5 group-hover:-translate-y-0.5 transition-all shrink-0 mr-0.5" />
        </a>
      </div>
    </div>
  );
};

export const SettingsSheet: React.FC<SettingsSheetProps> = ({
  settings,
  onUpdateSettings,
  onDismiss,
}) => {
  const [selectedTab, setSelectedTab] = useState<number>(0);
  const [showRgbFineTune, setShowRgbFineTune] = useState(false);
  const [activeSoundPicker, setActiveSoundPicker] = useState<SoundPickerType | null>(null);
  const [previewDragX, setPreviewDragX] = useState(0);
  const pagerRef = useRef<HTMLDivElement | null>(null);
  const cardStyleBoxRef = useRef<HTMLDivElement | null>(null);
  const selectedTabRef = useRef(0);
  const programmaticTargetRef = useRef<{ idx: number; until: number } | null>(null);
  const snapRestoreTimerRef = useRef<number | null>(null);
  const suppressTabClickRef = useRef(false);
  const cleanupDragRef = useRef<(() => void) | null>(null);
  const cleanupPreviewDragRef = useRef<(() => void) | null>(null);
  const fontsVersion = useFontsLoadedVersion();
  const { r, g, b } = hexToRgb(settings.digitColorHex);
  void fontsVersion;

  selectedTabRef.current = selectedTab;

  useEffect(() => {
    return () => {
      cleanupDragRef.current?.();
      cleanupPreviewDragRef.current?.();
      if (snapRestoreTimerRef.current !== null) {
        window.clearTimeout(snapRestoreTimerRef.current);
      }
    };
  }, []);

  useEffect(() => {
    const el = pagerRef.current;
    if (!el) return;
    const handleResize = () => {
      if (el.clientWidth > 0) {
        el.scrollLeft = selectedTabRef.current * el.clientWidth;
      }
    };
    window.addEventListener('resize', handleResize);
    return () => window.removeEventListener('resize', handleResize);
  }, []);

  useEffect(() => {
    const box = cardStyleBoxRef.current;
    if (!box) return;
    let startX = 0;
    let startY = 0;
    let axis: 'none' | 'horizontal' | 'vertical' = 'none';

    const onTouchStart = (e: TouchEvent) => {
      if ((e.target as HTMLElement)?.closest('button')) return;
      const t = e.touches[0];
      if (!t) return;
      startX = t.clientX;
      startY = t.clientY;
      axis = 'none';
    };

    const onTouchMove = (e: TouchEvent) => {
      const t = e.touches[0];
      if (!t) return;
      const dx = t.clientX - startX;
      const dy = t.clientY - startY;
      if (axis === 'none') {
        if (Math.abs(dx) > 8 && Math.abs(dx) > Math.abs(dy) * 1.1) {
          axis = 'horizontal';
        } else if (Math.abs(dy) > 8 && Math.abs(dy) > Math.abs(dx)) {
          axis = 'vertical';
        }
      }
      if (axis === 'horizontal') {
        e.preventDefault();
        e.stopPropagation();
      }
    };

    const onTouchEnd = () => {
      axis = 'none';
    };

    box.addEventListener('touchstart', onTouchStart, { passive: true });
    box.addEventListener('touchmove', onTouchMove, { passive: false });
    box.addEventListener('touchend', onTouchEnd, { passive: true });
    box.addEventListener('touchcancel', onTouchEnd, { passive: true });
    return () => {
      box.removeEventListener('touchstart', onTouchStart);
      box.removeEventListener('touchmove', onTouchMove);
      box.removeEventListener('touchend', onTouchEnd);
      box.removeEventListener('touchcancel', onTouchEnd);
    };
  }, []);

  const activeFlipLabel =
    FLIP_SOUNDS.find((s) => s.id === settings.flipSound)?.label ?? 'Classic Leaf';
  const activeAmbientLabel =
    AMBIENT_SOUNDS.find((s) => s.id === settings.ambientSound)?.label ?? 'Soft Rain';
  const activeAlarmLabel =
    ALARM_SOUNDS.find((s) => s.id === settings.alarmSound)?.label ?? 'Classic';

  const effectiveStyle = resolveEffectiveCardStyle(settings.clockTheme, settings.cardStyle);
  const activeStyleIdx = Math.max(
    0,
    FLIP_CARD_STYLES.findIndex((s) => s.id === effectiveStyle)
  );

  const stepCardStyle = (delta: number) => {
    const nextIdx = (activeStyleIdx + delta + FLIP_CARD_STYLES.length) % FLIP_CARD_STYLES.length;
    onUpdateSettings({
      ...settings,
      cardStyle: FLIP_CARD_STYLES[nextIdx].id,
    });
  };

  const scrollToTab = (idx: number) => {
    const clamped = Math.max(0, Math.min(TABS.length - 1, idx));
    setSelectedTab(clamped);
    selectedTabRef.current = clamped;
    const el = pagerRef.current;
    if (!el) return;
    if (snapRestoreTimerRef.current !== null) {
      window.clearTimeout(snapRestoreTimerRef.current);
      snapRestoreTimerRef.current = null;
    }
    el.style.scrollSnapType = '';
    programmaticTargetRef.current = { idx: clamped, until: performance.now() + 450 };
    el.scrollTo({ left: clamped * el.clientWidth, behavior: 'smooth' });
  };

  const handlePagerScroll = () => {
    const el = pagerRef.current;
    if (!el || el.clientWidth <= 0) return;
    const nearest = Math.max(
      0,
      Math.min(TABS.length - 1, Math.round(el.scrollLeft / el.clientWidth))
    );
    const prog = programmaticTargetRef.current;
    if (prog) {
      if (nearest === prog.idx || performance.now() > prog.until) {
        programmaticTargetRef.current = null;
      } else {
        return;
      }
    }
    if (nearest !== selectedTabRef.current) {
      selectedTabRef.current = nearest;
      setSelectedTab(nearest);
    }
  };

  const handleMouseDragStart = (e: React.PointerEvent<HTMLDivElement>) => {
    // Touch and trackpad horizontal swipes are handled natively by scroll-snap;
    // attach window listeners for reliable desktop mouse click-and-drag.
    if (e.pointerType !== 'mouse' || e.button !== 0) return;
    if ((e.target as HTMLElement).closest('input, select, textarea, [data-no-swipe]')) return;
    const el = pagerRef.current;
    if (!el || el.clientWidth <= 0) return;

    cleanupDragRef.current?.();
    if (snapRestoreTimerRef.current !== null) {
      window.clearTimeout(snapRestoreTimerRef.current);
      snapRestoreTimerRef.current = null;
    }
    suppressTabClickRef.current = false;

    const pointerId = e.pointerId;
    const startX = e.clientX;
    const startY = e.clientY;
    const startTime = performance.now();
    const startScrollLeft = el.scrollLeft;
    const pageWidth = el.clientWidth;
    const startTab = Math.max(
      0,
      Math.min(TABS.length - 1, Math.round(startScrollLeft / pageWidth))
    );
    let locked: 'none' | 'horizontal' | 'vertical' = 'none';
    let lastDx = 0;

    const onMove = (ev: PointerEvent) => {
      if (ev.pointerId !== pointerId) return;
      const dx = ev.clientX - startX;
      const dy = ev.clientY - startY;
      if (locked === 'none') {
        if (Math.abs(dx) > 6 && Math.abs(dx) > Math.abs(dy)) {
          locked = 'horizontal';
          suppressTabClickRef.current = true;
          el.style.scrollSnapType = 'none';
        } else if (Math.abs(dy) > 10 && Math.abs(dy) >= Math.abs(dx)) {
          locked = 'vertical';
          cleanup();
          return;
        } else {
          return;
        }
      }
      if (locked === 'horizontal') {
        ev.preventDefault();
        lastDx = dx;
        el.scrollLeft = startScrollLeft - dx;
      }
    };

    const onEnd = (ev: PointerEvent) => {
      if (ev.pointerId !== pointerId) return;
      cleanup();
      if (locked !== 'horizontal') return;
      const dt = performance.now() - startTime;
      let targetTab = startTab;
      if (Math.abs(lastDx) > 48 || (Math.abs(lastDx) > 22 && dt < 220)) {
        if (lastDx < 0 && startTab < TABS.length - 1) targetTab = startTab + 1;
        else if (lastDx > 0 && startTab > 0) targetTab = startTab - 1;
      }
      selectedTabRef.current = targetTab;
      setSelectedTab(targetTab);
      programmaticTargetRef.current = { idx: targetTab, until: performance.now() + 450 };
      el.scrollTo({ left: targetTab * el.clientWidth, behavior: 'smooth' });
      snapRestoreTimerRef.current = window.setTimeout(() => {
        if (pagerRef.current) {
          pagerRef.current.style.scrollSnapType = '';
        }
        snapRestoreTimerRef.current = null;
      }, 380);
      window.setTimeout(() => {
        suppressTabClickRef.current = false;
      }, 60);
    };

    const cleanup = () => {
      window.removeEventListener('pointermove', onMove);
      window.removeEventListener('pointerup', onEnd);
      window.removeEventListener('pointercancel', onEnd);
      if (cleanupDragRef.current === cleanup) {
        cleanupDragRef.current = null;
      }
    };

    cleanupDragRef.current = cleanup;
    window.addEventListener('pointermove', onMove, { passive: false });
    window.addEventListener('pointerup', onEnd);
    window.addEventListener('pointercancel', onEnd);
  };

  return (
    <>
      <ApplePopupDialog
      title="Settings"
      onDismiss={onDismiss}
      scrollableBody={false}
      headerExtra={
        <div className="flex items-center gap-1 p-1 rounded-xl bg-[#232326]">
          {TABS.map((label, idx) => {
            const active = idx === selectedTab;
            return (
              <button
                key={label}
                type="button"
                onClick={() => scrollToTab(idx)}
                className={`py-1.5 px-2 rounded-[9px] text-[11px] whitespace-nowrap cursor-pointer transition-colors ${
                  idx === 2 ? 'flex-[1.55]' : 'flex-1'
                } ${
                  active
                    ? 'bg-[#3A3A3E] text-white font-semibold'
                    : 'bg-transparent text-[#8E8E93] font-medium hover:text-[#D1D1D6]'
                }`}
              >
                {label}
              </button>
            );
          })}
        </div>
      }
    >
      <div
        className="flex-1 min-h-0 overflow-hidden select-none"
        onPointerDown={handleMouseDragStart}
        onDragStart={(e) => e.preventDefault()}
        onClickCapture={(e) => {
          if (suppressTabClickRef.current) {
            e.stopPropagation();
            e.preventDefault();
            suppressTabClickRef.current = false;
          }
        }}
      >
        <div
          ref={pagerRef}
          onScroll={handlePagerScroll}
          className="flex h-full w-full overflow-x-auto overflow-y-hidden snap-x snap-mandatory no-scrollbar overscroll-x-contain touch-auto"
        >
          <div className="w-full h-full shrink-0 snap-start snap-always overflow-y-auto overflow-x-hidden apple-scroll px-5 py-4 space-y-4">
      {(() => {
        const previewAtmosphere = resolveClockThemeAtmosphere(
          settings.clockTheme,
          settings.backgroundColorHex
        );
        const activeStyleMeta = getFlipCardStyleMeta(effectiveStyle);

        return (
        <>
          {/* Card Style Section & Live Preview Carousel */}
          <SectionLabel
            text="Card Style"
            rightText={`${activeStyleIdx + 1} / ${FLIP_CARD_STYLES.length}`}
          />
          <div
            ref={cardStyleBoxRef}
            data-no-swipe="true"
            className="w-full rounded-[18px] border border-white/12 pt-4 pb-3 px-3 flex flex-col items-center justify-center gap-3 transition-all duration-200 relative overflow-hidden select-none touch-pan-y overscroll-x-contain cursor-grab active:cursor-grabbing"
            style={{ background: previewAtmosphere.canvasBackground }}
            onPointerDown={(e) => {
              if ((e.target as HTMLElement).closest('button')) return;
              if (e.pointerType === 'mouse' && e.button !== 0) return;
              e.stopPropagation();
              cleanupPreviewDragRef.current?.();
              const pointerId = e.pointerId;
              const startX = e.clientX;
              let lastDx = 0;

              const onMove = (ev: PointerEvent) => {
                if (ev.pointerId !== pointerId) return;
                lastDx = ev.clientX - startX;
                setPreviewDragX(Math.max(-44, Math.min(44, lastDx * 0.45)));
              };

              const onEnd = (ev: PointerEvent) => {
                if (ev.pointerId !== pointerId) return;
                cleanup();
                setPreviewDragX(0);
                if (lastDx <= -36) stepCardStyle(1);
                else if (lastDx >= 36) stepCardStyle(-1);
              };

              const cleanup = () => {
                window.removeEventListener('pointermove', onMove);
                window.removeEventListener('pointerup', onEnd);
                window.removeEventListener('pointercancel', onEnd);
                if (cleanupPreviewDragRef.current === cleanup) {
                  cleanupPreviewDragRef.current = null;
                }
              };

              cleanupPreviewDragRef.current = cleanup;
              window.addEventListener('pointermove', onMove);
              window.addEventListener('pointerup', onEnd);
              window.addEventListener('pointercancel', onEnd);
            }}
          >
            {previewAtmosphere.isWoodGrain && (
              <div
                className="absolute inset-0 pointer-events-none opacity-25"
                style={{
                  backgroundImage:
                    'repeating-linear-gradient(90deg, rgba(16,8,3,0.45) 0px, rgba(16,8,3,0.45) 2px, transparent 2px, transparent 10px)',
                }}
              />
            )}

            <div className="relative z-10 w-full flex items-center justify-between gap-1">
              <button
                type="button"
                aria-label="Previous card style"
                onClick={() => stepCardStyle(-1)}
                className="w-7 h-7 rounded-full flex items-center justify-center transition-colors cursor-pointer shrink-0"
                style={{
                  backgroundColor: previewAtmosphere.settingsBtnBg,
                  color: previewAtmosphere.metaTextColor,
                }}
              >
                <ChevronLeft className="w-4 h-4" />
              </button>

              <div
                className="flex items-center justify-center gap-2.5 transition-transform duration-150"
                style={{ transform: `translateX(${previewDragX}px)` }}
              >
                <FlipDigitPair
                  value="21"
                  digitColor={settings.digitColorHex}
                  backgroundColor={previewAtmosphere.splitSeamColor}
                  showCardBacking={settings.showCardBacking}
                  animateFlip={false}
                  cardWidth={68}
                  cardHeight={68}
                  fontSize={48}
                  clockTheme={settings.clockTheme}
                  cardStyle={settings.cardStyle}
                  digitFont={settings.digitFont}
                  splitThickness={2}
                />
                <FlipColonDots atmosphere={previewAtmosphere} cardHeight={68} />
                <FlipDigitPair
                  value="29"
                  digitColor={settings.digitColorHex}
                  backgroundColor={previewAtmosphere.splitSeamColor}
                  showCardBacking={settings.showCardBacking}
                  animateFlip={false}
                  cardWidth={68}
                  cardHeight={68}
                  fontSize={48}
                  clockTheme={settings.clockTheme}
                  cardStyle={settings.cardStyle}
                  digitFont={settings.digitFont}
                  splitThickness={2}
                />
              </div>

              <button
                type="button"
                aria-label="Next card style"
                onClick={() => stepCardStyle(1)}
                className="w-7 h-7 rounded-full flex items-center justify-center transition-colors cursor-pointer shrink-0"
                style={{
                  backgroundColor: previewAtmosphere.settingsBtnBg,
                  color: previewAtmosphere.metaTextColor,
                }}
              >
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>

            {/* Swipeable Card Style Indicator & 10 Dots */}
            <div className="relative z-10 flex flex-col items-center gap-1.5">
              <div className="flex items-center gap-1.5">
                {FLIP_CARD_STYLES.map((styleMeta) => {
                  const isDotActive = effectiveStyle === styleMeta.id;
                  return (
                    <button
                      key={styleMeta.id}
                      type="button"
                      aria-label={`Select card style ${styleMeta.label}`}
                      onClick={() =>
                        onUpdateSettings({ ...settings, cardStyle: styleMeta.id })
                      }
                      className="h-1.5 rounded-full transition-all duration-200 cursor-pointer"
                      style={{
                        width: isDotActive ? '14px' : '5px',
                        backgroundColor: isDotActive
                          ? '#00ACC1'
                          : previewAtmosphere.isLightCanvas
                            ? 'rgba(37,37,36,0.28)'
                            : 'rgba(255,255,255,0.28)',
                      }}
                    />
                  );
                })}
              </div>
              <span
                className="text-[10px] font-semibold tracking-[0.08em] uppercase"
                style={{
                  color: previewAtmosphere.metaTextColor,
                  opacity: 0.78,
                }}
              >
                {activeStyleMeta.label}
              </span>
            </div>
          </div>

          {/* Clock Themes (3x2 visual-only grid) */}
          <SectionLabel text="Clock Themes" />
          <div className="grid grid-cols-3 gap-2">
            {CLOCK_THEMES.map((theme) => {
              const selected = settings.clockTheme === theme.id;
              const themeFont = getClockFontMeta(theme.defaultFont);
              const shift = measureFontOpticalShift(themeFont);
              return (
                <button
                  key={theme.id}
                  type="button"
                  title={theme.label}
                  aria-label={theme.label}
                  onClick={() =>
                    onUpdateSettings({
                      ...settings,
                      clockTheme: theme.id,
                      cardStyle: null,
                      digitFont: theme.defaultFont,
                      digitColorHex: theme.defaultDigitColorHex,
                      backgroundColorHex: theme.defaultBackgroundColorHex,
                      showCardBacking: theme.defaultCardBacking,
                    })
                  }
                  className={`h-[56px] rounded-[14px] flex items-center justify-center p-2 cursor-pointer transition-all duration-150 ${
                    selected
                      ? 'border-2 border-[#00ACC1] scale-[1.01]'
                      : 'border border-white/12 hover:border-white/25'
                  }`}
                  style={{ background: theme.previewSwatchGradient }}
                >
                  <div
                    className="relative w-12 h-8 rounded-[6px] flex items-center justify-center text-[17px] font-bold leading-none shadow-sm overflow-hidden"
                    style={{
                      backgroundColor: theme.previewCardBg,
                      color: theme.defaultDigitColorHex,
                      fontFamily: themeFont.fontFamily,
                      fontStyle: themeFont.fontStyle,
                    }}
                  >
                    <span
                      style={{
                        transform: `translate(${shift.xEm.toFixed(4)}em, ${shift.yEm.toFixed(4)}em)`,
                      }}
                    >
                      29
                    </span>
                    <div className="absolute left-0 right-0 top-1/2 -translate-y-1/2 h-px bg-black/30 pointer-events-none" />
                  </div>
                </button>
              );
            })}
          </div>

          {/* Digit Font (3x2 visual-only grid) */}
          <SectionLabel text="Digit Font" />
          <div className="grid grid-cols-3 gap-2">
            {CLOCK_FONTS.map((font) => {
              const selected = settings.digitFont === font.id;
              const shift = measureFontOpticalShift(font);
              return (
                <button
                  key={font.id}
                  type="button"
                  title={font.label}
                  aria-label={font.label}
                  onClick={() => onUpdateSettings({ ...settings, digitFont: font.id })}
                  className={`relative h-[50px] rounded-[13px] flex items-center justify-center overflow-hidden cursor-pointer transition-colors ${
                    selected
                      ? 'bg-[#1D2B2E] border-[1.5px] border-[#00ACC1]'
                      : 'bg-[#202023] border border-white/8 hover:bg-[#27272B]'
                  }`}
                >
                  <span
                    className="text-[23px] font-bold leading-none text-white tabular-nums"
                    style={{
                      fontFamily: font.fontFamily,
                      fontStyle: font.fontStyle,
                      letterSpacing: font.letterSpacing,
                      transform: `translate(${shift.xEm.toFixed(4)}em, ${shift.yEm.toFixed(4)}em)`,
                    }}
                  >
                    29
                  </span>
                  <div className="absolute left-0 right-0 top-1/2 -translate-y-1/2 h-px bg-black/35 pointer-events-none" />
                </button>
              );
            })}
          </div>

          {/* Minimal Colors & Style */}
          <SectionLabel text="Colors & Style" />
          <InsetGroupCard>
            <div className="px-3.5 py-3 space-y-2.5">
              <div className="flex items-center justify-between">
                <span className="text-[13px] font-medium text-white">Digit Color</span>
                <button
                  type="button"
                  onClick={() => setShowRgbFineTune((v) => !v)}
                  className="text-[11.5px] font-semibold text-[#00ACC1] cursor-pointer hover:opacity-80 transition-opacity"
                >
                  {showRgbFineTune ? 'Done' : 'Custom RGB'}
                </button>
              </div>

              <div className="flex items-center justify-between gap-2">
                {DIGIT_COLOR_PRESETS.map((preset) => {
                  const selected =
                    settings.digitColorHex.toUpperCase() === preset.hex.toUpperCase();
                  return (
                    <button
                      key={preset.hex}
                      type="button"
                      title={preset.name}
                      aria-label={`Digit color ${preset.name}`}
                      onClick={() =>
                        onUpdateSettings({ ...settings, digitColorHex: preset.hex })
                      }
                      className={`w-7 h-7 rounded-full cursor-pointer transition-transform duration-150 hover:scale-105 active:scale-95 ${
                        selected
                          ? 'ring-2 ring-[#00ACC1] ring-offset-2 ring-offset-[#202023]'
                          : 'border border-white/18'
                      }`}
                      style={{ backgroundColor: preset.hex }}
                    />
                  );
                })}
              </div>

              {showRgbFineTune && (
                <div className="space-y-2 pt-1.5">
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
              )}
            </div>
            <InsetDivider />
            <div className="px-3.5 py-2.5 flex items-center justify-between gap-3">
              <span className="text-[13px] font-medium text-white shrink-0">Background</span>
              <div className="flex items-center gap-1.5">
                {BACKGROUND_PRESETS.map((preset) => {
                  const selected =
                    settings.backgroundColorHex.toUpperCase() === preset.hex.toUpperCase();
                  return (
                    <button
                      key={preset.hex}
                      type="button"
                      onClick={() =>
                        onUpdateSettings({ ...settings, backgroundColorHex: preset.hex })
                      }
                      className={`px-2.5 py-1.5 rounded-lg text-[11px] font-medium transition-colors cursor-pointer whitespace-nowrap ${
                        selected
                          ? 'text-white border-[1.5px] border-[#00ACC1]'
                          : 'text-[#AEAEB2] border border-white/10 hover:text-white'
                      }`}
                      style={{ backgroundColor: preset.hex }}
                    >
                      {preset.name
                        .replace('Pure ', '')
                        .replace('Deep ', '')
                        .replace(' Black', '')
                        .replace(' Slate', '')}
                    </button>
                  );
                })}
              </div>
            </div>
            <InsetDivider />
            <SettingSwitchRow
              title="Card Backing"
              subtitle="Plates behind digits"
              checked={settings.showCardBacking}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, showCardBacking: checked })
              }
            />
            <InsetDivider />
            <div className="px-3.5 py-2.5 flex items-center justify-between gap-3">
              <div className="min-w-0">
                <p className="text-[13.5px] font-medium text-white leading-tight">
                  3D Flip Motion
                </p>
                <p className="text-[11px] text-[#8E8E93] mt-0.5 leading-tight">
                  {FLIP_MOTION_MODES.find((m) => m.id === settings.flipMotionMode)?.subtitle ??
                    'Full top plate flips like a real clock'}
                </p>
              </div>
              <div
                className="flex items-center p-[3px] rounded-xl bg-white/[0.06] border border-white/[0.08] shrink-0"
                role="radiogroup"
                aria-label="3D Flip Motion"
              >
                {FLIP_MOTION_MODES.map((mode) => {
                  const selected = settings.flipMotionMode === mode.id;
                  return (
                    <button
                      key={mode.id}
                      type="button"
                      role="radio"
                      aria-checked={selected}
                      onClick={() =>
                        onUpdateSettings({
                          ...settings,
                          flipMotionMode: mode.id,
                          flipAnimationEnabled: mode.id !== FlipMotionMode.OFF,
                        })
                      }
                      className={`px-2.5 py-1 rounded-[9px] text-[11.5px] font-semibold transition-all duration-150 cursor-pointer whitespace-nowrap ${
                        selected
                          ? 'bg-[#00ACC1] text-[#061316] shadow-[0_1px_6px_rgba(0,172,193,0.45)]'
                          : 'text-[#AEAEB2] hover:text-white'
                      }`}
                    >
                      {mode.label}
                    </button>
                  );
                })}
              </div>
            </div>
          </InsetGroupCard>
        </>
        );
      })()}
          </div>

          <div className="w-full h-full shrink-0 snap-start snap-always overflow-y-auto overflow-x-hidden apple-scroll px-5 py-4 space-y-4">
          <SectionLabel text="Time Format" />
          <InsetGroupCard>
            <SettingSwitchRow
              icon={<Clock className="w-4 h-4" />}
              title="24-Hour Format"
              checked={settings.is24Hour}
              onChange={(checked) => onUpdateSettings({ ...settings, is24Hour: checked })}
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<Timer className="w-4 h-4" />}
              title="Show Seconds"
              checked={settings.showSeconds}
              onChange={(checked) => onUpdateSettings({ ...settings, showSeconds: checked })}
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<Hash className="w-4 h-4" />}
              title="Leading Zero"
              checked={settings.leadingZeroHour}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, leadingZeroHour: checked })
              }
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<Calendar className="w-4 h-4" />}
              title="Show Date"
              checked={settings.showDate}
              onChange={(checked) => onUpdateSettings({ ...settings, showDate: checked })}
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<BatteryCharging className="w-4 h-4" />}
              title="Battery & Charging"
              checked={settings.showBattery}
              onChange={(checked) => onUpdateSettings({ ...settings, showBattery: checked })}
            />
          </InsetGroupCard>

          <SectionLabel text="Orientation" />
          <div className="grid grid-cols-3 gap-2">
            {ORIENTATION_MODES.map((mode) => {
              const selected = settings.orientationMode === mode.id;
              const modeIcon =
                mode.id === 'AUTO' ? (
                  <RotateCw className="w-4 h-4" />
                ) : mode.id === 'PORTRAIT' ? (
                  <Smartphone className="w-4 h-4" />
                ) : (
                  <RectangleHorizontal className="w-4 h-4" />
                );
              return (
                <button
                  key={mode.id}
                  type="button"
                  onClick={() => onUpdateSettings({ ...settings, orientationMode: mode.id })}
                  className={`py-2.5 px-2 rounded-xl flex flex-col items-center justify-center gap-1.5 text-[11px] font-semibold whitespace-nowrap cursor-pointer transition-colors ${
                    selected
                      ? 'bg-[#00ACC1] text-black'
                      : 'bg-[#202023] border border-white/8 text-[#D1D1D6] hover:bg-[#2A2A2E] hover:text-white'
                  }`}
                >
                  {modeIcon}
                  <span className="truncate max-w-full">{mode.label}</span>
                </button>
              );
            })}
          </div>

          <SectionLabel text="Home Screen Widget" />
          <WidgetPreviewCard
            activeTheme={settings.clockTheme}
            is24Hour={settings.is24Hour}
            leadingZeroHour={settings.leadingZeroHour}
          />
          </div>

          <div className="w-full h-full shrink-0 snap-start snap-always overflow-y-auto overflow-x-hidden apple-scroll px-5 py-4 space-y-4">
          <SectionLabel text="Sound & Haptics" />
          <InsetGroupCard>
            <SettingSwitchRow
              icon={<Volume2 className="w-4 h-4" />}
              title="Flip Leaf Sound"
              checked={settings.flipSoundEnabled}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, flipSoundEnabled: checked })
              }
              trailingExtra={
                <SoundSelectPill
                  label={activeFlipLabel}
                  active={settings.flipSoundEnabled}
                  onClick={() => setActiveSoundPicker('flip')}
                />
              }
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<CloudRain className="w-4 h-4" />}
              title="Focus Ambience"
              checked={settings.ambientFocusSoundEnabled}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, ambientFocusSoundEnabled: checked })
              }
              trailingExtra={
                <SoundSelectPill
                  label={activeAmbientLabel}
                  active={settings.ambientFocusSoundEnabled}
                  onClick={() => setActiveSoundPicker('ambient')}
                />
              }
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<Bell className="w-4 h-4" />}
              title="Pomodoro Alarm"
              checked={settings.soundAlertEnabled}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, soundAlertEnabled: checked })
              }
              trailingExtra={
                <SoundSelectPill
                  label={activeAlarmLabel}
                  active={settings.soundAlertEnabled}
                  onClick={() => setActiveSoundPicker('alarm')}
                />
              }
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<AlarmClock className="w-4 h-4" />}
              title="Hourly Chime"
              checked={settings.hourlyChimeEnabled}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, hourlyChimeEnabled: checked })
              }
              trailingExtra={<TestSoundButton onClick={playHourlyChime} />}
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<Vibrate className="w-4 h-4" />}
              title="Vibration Alert"
              checked={settings.vibrationAlertEnabled}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, vibrationAlertEnabled: checked })
              }
            />
          </InsetGroupCard>

          <SectionLabel text="Screen & Controls" />
          <InsetGroupCard>
            <SettingSwitchRow
              icon={<Sun className="w-4 h-4" />}
              title="Keep Screen Awake"
              checked={settings.keepScreenOn}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, keepScreenOn: checked })
              }
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<ShieldCheck className="w-4 h-4" />}
              title="OLED Burn-in Guard"
              checked={settings.oledBurnInProtection}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, oledBurnInProtection: checked })
              }
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<MousePointerClick className="w-4 h-4" />}
              title="Double-Tap Start/Pause"
              checked={settings.doubleTapPauseEnabled}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, doubleTapPauseEnabled: checked })
              }
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<SunMedium className="w-4 h-4" />}
              title="Swipe Brightness"
              checked={settings.swipeBrightnessEnabled}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, swipeBrightnessEnabled: checked })
              }
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<Maximize2 className="w-4 h-4" />}
              title="Immersive Fullscreen"
              checked={settings.immersiveFullscreen}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, immersiveFullscreen: checked })
              }
            />
            <InsetDivider />
            <SettingSwitchRow
              icon={<Settings className="w-4 h-4" />}
              title="Corner Settings Button"
              checked={settings.showFloatingColorButton}
              onChange={(checked) =>
                onUpdateSettings({ ...settings, showFloatingColorButton: checked })
              }
            />
          </InsetGroupCard>
          </div>

          <AboutTabPanel />
        </div>
      </div>
    </ApplePopupDialog>

    {activeSoundPicker && (
      <SoundPickerPopup
        title={
          activeSoundPicker === 'flip'
            ? 'Flip Leaf Sound'
            : activeSoundPicker === 'ambient'
              ? 'Focus Ambience'
              : 'Pomodoro Alarm'
        }
        options={
          activeSoundPicker === 'flip'
            ? FLIP_SOUNDS.map((s) => ({ id: s.id, label: s.label }))
            : activeSoundPicker === 'ambient'
              ? AMBIENT_SOUNDS.map((s) => ({ id: s.id, label: s.label }))
              : ALARM_SOUNDS.map((s) => ({ id: s.id, label: s.label }))
        }
        selectedId={
          activeSoundPicker === 'flip'
            ? settings.flipSound
            : activeSoundPicker === 'ambient'
              ? settings.ambientSound
              : settings.alarmSound
        }
        onSelect={(id) => {
          if (activeSoundPicker === 'flip') {
            const next = id as FlipSound;
            onUpdateSettings({ ...settings, flipSound: next });
            previewFlipSound(next);
          } else if (activeSoundPicker === 'ambient') {
            const next = AMBIENT_SOUNDS.find((a) => a.id === id)?.id;
            if (next) {
              onUpdateSettings({ ...settings, ambientSound: next });
              previewAmbientSound(next);
            }
          } else {
            const next = ALARM_SOUNDS.find((a) => a.id === id)?.id;
            if (next) {
              onUpdateSettings({ ...settings, alarmSound: next });
              previewAlarmSound(next);
            }
          }
        }}
        onDismiss={() => setActiveSoundPicker(null)}
      />
    )}
    </>
  );
};

const InsetGroupCard: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <div className="w-full rounded-2xl bg-[#202023] border border-white/8 overflow-hidden">
    {children}
  </div>
);

const InsetDivider: React.FC = () => <div className="h-px bg-white/8 mx-3.5" />;

const SectionLabel: React.FC<{ text: string; rightText?: string }> = ({
  text,
  rightText,
}) => (
  <div className="flex items-center justify-between">
    <h3 className="text-[11px] font-semibold tracking-[0.08em] uppercase text-[#8E8E93]">
      {text}
    </h3>
    {rightText && (
      <span className="text-[11px] font-medium text-[#8E8E93] tabular-nums">{rightText}</span>
    )}
  </div>
);

const TestSoundButton: React.FC<{ onClick: () => void }> = ({ onClick }) => (
  <button
    type="button"
    onClick={(e) => {
      e.stopPropagation();
      onClick();
    }}
    className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-[#2E2E33] text-[#00ACC1] text-[11px] font-semibold hover:bg-[#38383E] transition-colors cursor-pointer shrink-0"
  >
    <Play className="w-3 h-3 fill-[#00ACC1]" />
    Test
  </button>
);

const SoundSelectPill: React.FC<{
  label: string;
  active: boolean;
  onClick: () => void;
}> = ({ label, active, onClick }) => (
  <button
    type="button"
    onClick={(e) => {
      e.stopPropagation();
      onClick();
    }}
    onKeyDown={(e) => e.stopPropagation()}
    className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-lg text-[11px] font-semibold border transition-colors cursor-pointer shrink-0 ${
      active
        ? 'bg-[#2E2E33] border-[#00ACC1]/25 text-[#00ACC1] hover:bg-[#38383E]'
        : 'bg-[#262629] border-white/8 text-[#AEAEB2] hover:bg-[#323236] hover:text-white'
    }`}
  >
    <span className="truncate max-w-[96px]">{label}</span>
    <ChevronDown className="w-3 h-3 shrink-0 opacity-85" />
  </button>
);

const SoundPickerPopup: React.FC<{
  title: string;
  options: { id: string; label: string }[];
  selectedId: string;
  onSelect: (id: string) => void;
  onDismiss: () => void;
}> = ({ title, options, selectedId, onSelect, onDismiss }) => {
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onDismiss();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onDismiss]);

  return (
    <div
      className="fixed inset-0 z-[60] flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm"
      onClick={onDismiss}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <div
        className="animate-popup-in w-full max-w-[310px] bg-[#161618]/98 text-white rounded-[24px] border border-white/14 shadow-[0_24px_70px_rgba(0,0,0,0.85)] overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="px-4 py-3 flex items-center justify-between border-b border-white/8">
          <h3 className="text-[15px] font-bold text-white">{title}</h3>
          <button
            type="button"
            onClick={onDismiss}
            aria-label={`Close ${title}`}
            className="w-7 h-7 rounded-full bg-[#262629] flex items-center justify-center text-[#AFAFB4] hover:text-white hover:bg-[#323236] transition-colors cursor-pointer"
          >
            <X className="w-3.5 h-3.5" />
          </button>
        </div>
        <div className="p-2 space-y-1">
          {options.map((opt) => {
            const selected = opt.id === selectedId;
            return (
              <button
                key={opt.id}
                type="button"
                onClick={() => onSelect(opt.id)}
                className={`w-full px-3.5 py-2.5 rounded-xl flex items-center justify-between text-[13px] font-medium transition-colors cursor-pointer ${
                  selected
                    ? 'bg-[#00ACC1]/15 text-[#00ACC1] font-semibold'
                    : 'text-[#E5E5EA] hover:bg-white/[0.06]'
                }`}
              >
                <span>{opt.label}</span>
                <span className="inline-flex items-center gap-2 shrink-0">
                  {selected && <Check className="w-4 h-4 text-[#00ACC1]" />}
                  <Play
                    className={`w-3 h-3 ${
                      selected
                        ? 'fill-[#00ACC1] text-[#00ACC1]'
                        : 'fill-[#8E8E93] text-[#8E8E93] opacity-70'
                    }`}
                  />
                </span>
              </button>
            );
          })}
        </div>
        <div className="px-3 pb-3 pt-1">
          <button
            type="button"
            onClick={onDismiss}
            className="w-full py-2 rounded-xl bg-[#262629] hover:bg-[#323236] text-[13px] font-semibold text-white transition-colors cursor-pointer"
          >
            Done
          </button>
        </div>
      </div>
    </div>
  );
};

interface SettingSwitchRowProps {
  icon?: React.ReactNode;
  title: string;
  subtitle?: string;
  checked: boolean;
  onChange: (checked: boolean) => void;
  trailingExtra?: React.ReactNode;
}

const SettingSwitchRow: React.FC<SettingSwitchRowProps> = ({
  icon,
  title,
  subtitle,
  checked,
  onChange,
  trailingExtra,
}) => (
  <div
    role="switch"
    tabIndex={0}
    aria-checked={checked}
    onClick={() => onChange(!checked)}
    onKeyDown={(e) => {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        onChange(!checked);
      }
    }}
    className="w-full flex items-center justify-between gap-2.5 px-3.5 py-2.5 text-left cursor-pointer hover:bg-white/[0.02] transition-colors"
  >
    {icon && (
      <span
        className={`w-8 h-8 rounded-[10px] flex items-center justify-center shrink-0 transition-colors ${
          checked
            ? 'bg-[#00ACC1]/15 text-[#00ACC1]'
            : 'bg-white/[0.06] text-[#98989E]'
        }`}
      >
        {icon}
      </span>
    )}
    <div className="flex flex-col flex-1 min-w-0">
      <span className="text-[14px] font-medium text-white truncate">{title}</span>
      {subtitle && (
        <span className="text-[11px] text-[#98989E] leading-snug">{subtitle}</span>
      )}
    </div>
    {trailingExtra}
    <span
      className={`relative inline-flex h-[24px] w-[44px] shrink-0 items-center rounded-full transition-colors duration-150 ${
        checked ? 'bg-[#00ACC1]' : 'bg-[#3A3A3E]'
      }`}
    >
      <span
        className={`inline-block h-[18px] w-[18px] rounded-full transition-transform duration-150 ${
          checked ? 'translate-x-[23px] bg-white' : 'translate-x-[3px] bg-[#AEAEB2]'
        }`}
      />
    </span>
  </div>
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
      <span className="text-[12px] font-bold w-3.5" style={{ color: activeColor }}>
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
            background: `linear-gradient(to right, ${activeColor} 0%, ${activeColor} ${pct}%, #323236 ${pct}%, #323236 100%)`,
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
    <div className="flex items-center gap-3">
      <span className="text-[11px] text-[#8E8E93] w-24 shrink-0">{label}</span>
      <input
        type="range"
        min={min}
        max={max}
        value={value}
        aria-label={label}
        onChange={(e) => onChange(Number(e.target.value))}
        className="flip-slider flex-1"
        style={
          {
            '--slider-color': '#00ACC1',
            background: `linear-gradient(to right, #00ACC1 0%, #00ACC1 ${pct}%, #323236 ${pct}%, #323236 100%)`,
          } as React.CSSProperties
        }
      />
    </div>
  );
};

const WIDGET_THEME_PREVIEWS: {
  id: ClockTheme;
  label: string;
  fullLabel: string;
  bg: string;
  bgBorder: string;
  card: string;
  cardBorder: string;
  digit: string;
  ampm: string;
  dot: string;
  date: string;
  seam: string;
}[] = [
  {
    id: ClockTheme.CLASSIC_PAIRED,
    label: 'Classic',
    fullLabel: 'Classic Paired',
    bg: '#09090B',
    bgBorder: 'rgba(255,255,255,0.13)',
    card: '#1B1B20',
    cardBorder: 'rgba(255,255,255,0.14)',
    digit: '#E8E8EC',
    ampm: '#8E8E93',
    dot: '#DCDCDC',
    date: '#A0A0A8',
    seam: 'rgba(0,0,0,0.8)',
  },
  {
    id: ClockTheme.CLASSIC_DARK,
    label: 'Dark',
    fullLabel: 'Classic Dark',
    bg: '#141519',
    bgBorder: 'rgba(255,255,255,0.14)',
    card: '#232428',
    cardBorder: 'rgba(255,255,255,0.13)',
    digit: '#F2F2F5',
    ampm: '#8E919A',
    dot: '#E2E4EC',
    date: '#8E919A',
    seam: 'rgba(13,14,16,0.8)',
  },
  {
    id: ClockTheme.MINIMALIST_LIGHT,
    label: 'Light',
    fullLabel: 'Minimalist Light',
    bg: '#F5F2EB',
    bgBorder: 'rgba(37,37,36,0.12)',
    card: '#EDEAE2',
    cardBorder: 'rgba(37,37,36,0.11)',
    digit: '#252524',
    ampm: '#767268',
    dot: '#3A3833',
    date: '#58554E',
    seam: 'rgba(201,195,182,0.53)',
  },
  {
    id: ClockTheme.RETRO_VINTAGE,
    label: 'Retro',
    fullLabel: 'Retro Vintage',
    bg: '#2B1B12',
    bgBorder: 'rgba(214,159,76,0.33)',
    card: '#F2EAD6',
    cardBorder: 'rgba(181,148,103,0.27)',
    digit: '#3A2416',
    ampm: '#7D5A38',
    dot: '#D69F4C',
    date: '#D6B88D',
    seam: 'rgba(59,40,27,0.47)',
  },
  {
    id: ClockTheme.CYBERPUNK_NEON,
    label: 'Neon',
    fullLabel: 'Cyberpunk Neon',
    bg: '#0B0D19',
    bgBorder: 'rgba(56,232,255,0.4)',
    card: '#111B3A',
    cardBorder: 'rgba(56,232,255,0.4)',
    digit: '#68EEFF',
    ampm: '#7C74E8',
    dot: '#38E8FF',
    date: '#67C6FF',
    seam: 'rgba(7,10,22,0.8)',
  },
  {
    id: ClockTheme.FOREST_BOTANICAL,
    label: 'Forest',
    fullLabel: 'Forest Botanical',
    bg: '#9EB099',
    bgBorder: 'rgba(46,61,48,0.27)',
    card: '#2E3D30',
    cardBorder: 'rgba(237,231,213,0.19)',
    digit: '#EDE7D5',
    ampm: '#BCC8B8',
    dot: '#DEC189',
    date: '#1F2C21',
    seam: 'rgba(30,42,32,0.67)',
  },
];

const WidgetPreviewCard: React.FC<{
  activeTheme: ClockTheme;
  is24Hour: boolean;
  leadingZeroHour: boolean;
}> = ({ activeTheme, is24Hour, leadingZeroHour }) => {
  const [selectedTheme, setSelectedTheme] = useState<ClockTheme>(activeTheme);
  const [showHint, setShowHint] = useState(false);

  useEffect(() => {
    setSelectedTheme(activeTheme);
  }, [activeTheme]);

  const theme =
    WIDGET_THEME_PREVIEWS.find((item) => item.id === selectedTheme) ?? WIDGET_THEME_PREVIEWS[0];

  const now = new Date();
  const h24 = now.getHours();
  const h = is24Hour
    ? String(h24).padStart(2, '0')
    : leadingZeroHour
      ? String(h24 % 12 || 12).padStart(2, '0')
      : String(h24 % 12 || 12);
  const m = String(now.getMinutes()).padStart(2, '0');
  const ampm = is24Hour ? null : h24 < 12 ? 'AM' : 'PM';
  const dateLabel = now
    .toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: '2-digit' })
    .replace(',', ' ·')
    .toUpperCase();

  return (
    <InsetGroupCard>
      <div className="p-3.5 space-y-3">
        <div className="flex items-center justify-between gap-3">
          <div
            className="px-3 py-2.5 rounded-2xl flex flex-col items-center gap-1.5 shrink-0 border transition-colors duration-200"
            style={{ backgroundColor: theme.bg, borderColor: theme.bgBorder }}
          >
            <div className="flex items-center gap-1.5">
              <div
                className="relative w-9 h-9 rounded-lg flex items-center justify-center overflow-hidden border"
                style={{ backgroundColor: theme.card, borderColor: theme.cardBorder }}
              >
                {ampm && (
                  <span
                    className="absolute top-0.5 left-1 text-[6.5px] font-bold"
                    style={{ color: theme.ampm }}
                  >
                    {ampm}
                  </span>
                )}
                <span
                  className="text-[21px] font-bold tabular-nums leading-none"
                  style={{
                    color: theme.digit,
                    fontFamily: '"Oswald", "Barlow Condensed", sans-serif',
                  }}
                >
                  {h}
                </span>
                <div
                  className="absolute inset-x-0 top-1/2 -translate-y-1/2 h-px"
                  style={{ backgroundColor: theme.seam }}
                />
              </div>
              <div className="flex flex-col gap-1">
                <span className="w-1 h-1 rounded-full" style={{ backgroundColor: theme.dot }} />
                <span className="w-1 h-1 rounded-full" style={{ backgroundColor: theme.dot }} />
              </div>
              <div
                className="relative w-9 h-9 rounded-lg flex items-center justify-center overflow-hidden border"
                style={{ backgroundColor: theme.card, borderColor: theme.cardBorder }}
              >
                <span
                  className="text-[21px] font-bold tabular-nums leading-none"
                  style={{
                    color: theme.digit,
                    fontFamily: '"Oswald", "Barlow Condensed", sans-serif',
                  }}
                >
                  {m}
                </span>
                <div
                  className="absolute inset-x-0 top-1/2 -translate-y-1/2 h-px"
                  style={{ backgroundColor: theme.seam }}
                />
              </div>
            </div>
            <span
              className="text-[7.5px] font-bold tracking-[0.14em]"
              style={{ color: theme.date }}
            >
              {dateLabel}
            </span>
          </div>

          <div className="flex flex-col flex-1 min-w-0 gap-1.5">
            <div className="flex items-center gap-1.5">
              <LayoutGrid className="w-4 h-4 text-[#00ACC1] shrink-0" />
              <span className="text-[13px] font-semibold text-white truncate">
                {theme.fullLabel}
              </span>
            </div>
            <span className="text-[10px] text-[#98989E]">6 themed resizable widgets</span>
            <button
              type="button"
              onClick={() => setShowHint((s) => !s)}
              className="w-full py-1.5 px-2.5 mt-0.5 rounded-xl bg-[#00ACC1] hover:bg-[#14BFD4] text-black text-[11px] font-bold cursor-pointer transition-colors"
            >
              Add to Home
            </button>
          </div>
        </div>

        <div className="grid grid-cols-3 gap-1.5">
          {WIDGET_THEME_PREVIEWS.map((item) => {
            const active = item.id === selectedTheme;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => {
                  setSelectedTheme(item.id);
                  setShowHint(false);
                }}
                className={`flex items-center gap-1.5 px-2 py-1.5 rounded-[10px] border text-left transition-colors cursor-pointer ${
                  active
                    ? 'bg-[#00ACC1]/15 border-[#00ACC1] text-white'
                    : 'bg-[#232327] border-white/8 text-[#C8C8CE] hover:bg-[#2B2B30]'
                }`}
              >
                <span
                  className="w-4 h-4 rounded-[5px] flex items-center justify-center shrink-0 border"
                  style={{ backgroundColor: item.bg, borderColor: item.card }}
                >
                  <span
                    className="w-1.5 h-1.5 rounded-full"
                    style={{ backgroundColor: item.digit }}
                  />
                </span>
                <span className="text-[10px] font-semibold truncate">{item.label}</span>
              </button>
            );
          })}
        </div>

        {showHint && (
          <p className="text-[10px] text-[#98989E] leading-snug">
            Android: Long-press Home screen → Widgets → Flip Clock · {theme.fullLabel}.
          </p>
        )}
      </div>
    </InsetGroupCard>
  );
};
