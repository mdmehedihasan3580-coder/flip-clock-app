import React from 'react';
import {
  AlarmClock,
  Battery,
  BatteryCharging,
  Clock,
  Pause,
  Play,
  Settings,
  Square,
  Sun,
} from 'lucide-react';
import { APP_MODES, ClockThemeAtmosphere } from '../types/clock';

interface SubtleSettingsButtonProps {
  visible: boolean;
  isLandscape: boolean;
  onClick: () => void;
  atmosphere?: ClockThemeAtmosphere;
}

export const SubtleSettingsButton: React.FC<SubtleSettingsButtonProps> = ({
  visible,
  isLandscape,
  onClick,
  atmosphere,
}) => {
  return (
    <button
      type="button"
      onClick={(e) => {
        e.stopPropagation();
        onClick();
      }}
      aria-label="Settings"
      title="Settings"
      style={
        atmosphere
          ? {
              backgroundColor: atmosphere.settingsBtnBg,
              color: atmosphere.settingsBtnColor,
              borderColor: atmosphere.navBorder,
              bottom: isLandscape
                ? 'calc(env(safe-area-inset-bottom, 0px) + 16px)'
                : 'calc(env(safe-area-inset-bottom, 0px) + 26px)',
            }
          : {
              bottom: isLandscape
                ? 'calc(env(safe-area-inset-bottom, 0px) + 16px)'
                : 'calc(env(safe-area-inset-bottom, 0px) + 26px)',
            }
      }
      className={`fixed z-30 w-8 h-8 rounded-full border flex items-center justify-center backdrop-blur-sm transition-all duration-300 cursor-pointer active:scale-95 hover:opacity-95 focus-visible:outline-2 focus-visible:outline-[#00ACC1] ${
        atmosphere ? '' : 'bg-[#3A3C42]/70 border-white/15 text-[#B5B8C2]'
      } ${isLandscape ? 'right-4' : 'right-3.5'} ${
        visible ? 'opacity-100 pointer-events-auto' : 'opacity-0 pointer-events-none'
      }`}
    >
      <Settings className="w-[15px] h-[15px]" strokeWidth={2} />
    </button>
  );
};

interface SubtleReminderButtonProps {
  visible: boolean;
  isLandscape: boolean;
  hasActiveReminder?: boolean;
  onClick: () => void;
  atmosphere?: ClockThemeAtmosphere;
}

export const SubtleReminderButton: React.FC<SubtleReminderButtonProps> = ({
  visible,
  isLandscape,
  hasActiveReminder = false,
  onClick,
  atmosphere,
}) => {
  return (
    <button
      type="button"
      onClick={(e) => {
        e.stopPropagation();
        onClick();
      }}
      aria-label="Reminders"
      title="Reminders"
      style={
        atmosphere
          ? {
              backgroundColor: atmosphere.settingsBtnBg,
              color: atmosphere.settingsBtnColor,
              borderColor: atmosphere.navBorder,
              bottom: isLandscape
                ? 'calc(env(safe-area-inset-bottom, 0px) + 16px)'
                : 'calc(env(safe-area-inset-bottom, 0px) + 26px)',
            }
          : {
              bottom: isLandscape
                ? 'calc(env(safe-area-inset-bottom, 0px) + 16px)'
                : 'calc(env(safe-area-inset-bottom, 0px) + 26px)',
            }
      }
      className={`fixed z-30 w-8 h-8 rounded-full border flex items-center justify-center backdrop-blur-sm transition-all duration-300 cursor-pointer active:scale-95 hover:opacity-95 focus-visible:outline-2 focus-visible:outline-[#00ACC1] ${
        atmosphere ? '' : 'bg-[#3A3C42]/70 border-white/15 text-[#B5B8C2]'
      } ${isLandscape ? 'right-[56px]' : 'right-[54px]'} ${
        visible ? 'opacity-100 pointer-events-auto' : 'opacity-0 pointer-events-none'
      }`}
    >
      <AlarmClock className="w-[15px] h-[15px]" strokeWidth={2} />
      {hasActiveReminder && (
        <span className="absolute top-1.5 right-1.5 w-1.5 h-1.5 rounded-full bg-[#00ACC1]" />
      )}
    </button>
  );
};

interface TimerActionButtonsProps {
  isLandscape: boolean;
  isRunning: boolean;
  onOpenSettings: () => void;
  onStopReset: () => void;
  onTogglePlayPause: () => void;
  atmosphere?: ClockThemeAtmosphere;
  className?: string;
}

export const TimerActionButtons: React.FC<TimerActionButtonsProps> = ({
  isLandscape,
  isRunning,
  onOpenSettings,
  onStopReset,
  onTogglePlayPause,
  atmosphere,
  className = '',
}) => {
  const btnBg = atmosphere?.actionBtnBg ?? '#F2F2F2';
  const iconColor = atmosphere?.actionBtnIcon ?? '#121212';

  return (
    <div
      onClick={(e) => e.stopPropagation()}
      className={`flex items-center justify-center ${
        isLandscape ? 'flex-col gap-[14px]' : 'flex-row gap-[12px]'
      } ${className}`}
    >
      <CircleActionButton
        label="Time Settings"
        onClick={onOpenSettings}
        bgColor={btnBg}
        icon={<Clock className="w-[15px] h-[15px]" style={{ color: iconColor }} strokeWidth={2.2} />}
      />
      <CircleActionButton
        label="Reset"
        onClick={onStopReset}
        bgColor={btnBg}
        icon={
          <Square
            className="w-[12px] h-[12px]"
            style={{ color: iconColor, fill: iconColor }}
          />
        }
      />
      <CircleActionButton
        label={isRunning ? 'Pause' : 'Start'}
        onClick={onTogglePlayPause}
        bgColor={btnBg}
        icon={
          isRunning ? (
            <Pause
              className="w-[15px] h-[15px]"
              style={{ color: iconColor, fill: iconColor }}
            />
          ) : (
            <Play
              className="w-[15px] h-[15px] translate-x-[1px]"
              style={{ color: iconColor, fill: iconColor }}
            />
          )
        }
      />
    </div>
  );
};

interface CircleActionButtonProps {
  label: string;
  onClick: () => void;
  bgColor: string;
  icon: React.ReactNode;
}

const CircleActionButton: React.FC<CircleActionButtonProps> = ({
  label,
  onClick,
  bgColor,
  icon,
}) => {
  return (
    <button
      type="button"
      aria-label={label}
      title={label}
      onClick={onClick}
      style={{ backgroundColor: bgColor }}
      className="w-[32px] h-[32px] rounded-full flex items-center justify-center cursor-pointer transition-transform duration-150 hover:brightness-105 active:scale-90 shadow-[0_4px_14px_rgba(0,0,0,0.22)] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#00ACC1]"
    >
      {icon}
    </button>
  );
};

interface ModeNavigationBarProps {
  visible: boolean;
  isLandscape: boolean;
  currentModeIndex: number;
  onSelectMode: (index: number) => void;
  atmosphere?: ClockThemeAtmosphere;
}

export const ModeNavigationBar: React.FC<ModeNavigationBarProps> = ({
  visible,
  isLandscape,
  currentModeIndex,
  onSelectMode,
  atmosphere,
}) => {
  return (
    <nav
      aria-label="Clock Modes"
      onClick={(e) => e.stopPropagation()}
      style={
        atmosphere
          ? {
              backgroundColor: atmosphere.navBg,
              borderColor: atmosphere.navBorder,
              ...(isLandscape
                ? { bottom: 'calc(env(safe-area-inset-bottom, 0px) + 12px)' }
                : { top: 'calc(env(safe-area-inset-top, 0px) + 10px)' }),
            }
          : isLandscape
            ? { bottom: 'calc(env(safe-area-inset-bottom, 0px) + 12px)' }
            : { top: 'calc(env(safe-area-inset-top, 0px) + 10px)' }
      }
      className={`fixed left-1/2 -translate-x-1/2 z-30 flex items-center gap-1 p-[3px] rounded-full backdrop-blur-md border transition-opacity duration-200 ${
        atmosphere ? '' : 'bg-[#161616]/85 border-[#2B2B2B]'
      } ${
        visible ? 'opacity-100 pointer-events-auto' : 'opacity-0 pointer-events-none'
      }`}
    >
      {APP_MODES.map((mode, index) => {
        const selected = index === currentModeIndex;
        return (
          <button
            key={mode.id}
            type="button"
            onClick={() => onSelectMode(index)}
            style={
              atmosphere
                ? {
                    backgroundColor: selected ? atmosphere.navActiveBg : 'transparent',
                    color: selected ? atmosphere.navActiveText : atmosphere.navInactiveText,
                  }
                : undefined
            }
            className={`px-2.5 py-[5px] min-h-[26px] rounded-full text-[9.5px] leading-none tracking-[0.08em] whitespace-nowrap shrink-0 transition-colors duration-150 cursor-pointer focus-visible:outline-2 focus-visible:outline-[#00ACC1] ${
              selected ? 'font-semibold' : 'font-medium'
            } ${
              atmosphere
                ? ''
                : selected
                  ? 'bg-[#2E2E2E] text-white'
                  : 'bg-transparent text-[#888888] hover:text-[#CCCCCC]'
            }`}
          >
            {mode.label}
          </button>
        );
      })}
    </nav>
  );
};

interface BatteryStatusBadgeProps {
  visible: boolean;
  levelPercent: number | null;
  isCharging: boolean;
  digitColor: string;
  isLandscape: boolean;
  isLightCanvas?: boolean;
}

export const BatteryStatusBadge: React.FC<BatteryStatusBadgeProps> = ({
  visible,
  levelPercent,
  isCharging,
  digitColor,
  isLandscape,
  isLightCanvas = false,
}) => {
  if (!visible || levelPercent === null) return null;

  const isLow = levelPercent <= 15 && !isCharging;
  const accentColor = isCharging
    ? isLightCanvas
      ? '#15803D'
      : '#00E676'
    : isLow
      ? '#FF5252'
      : digitColor;

  return (
    <div
      aria-label={`Battery ${levelPercent}%${isCharging ? ', charging' : ''}`}
      className="fixed z-20 h-8 flex items-center gap-1.5 pointer-events-none select-none transition-opacity duration-200"
      style={{
        color: accentColor,
        opacity: isCharging || isLow ? 0.86 : 0.6,
        top: isLandscape
          ? 'calc(env(safe-area-inset-top, 0px) + 12px)'
          : 'calc(env(safe-area-inset-top, 0px) + 10px)',
        right: isLandscape
          ? 'calc(env(safe-area-inset-right, 0px) + 20px)'
          : 'calc(env(safe-area-inset-right, 0px) + 16px)',
      }}
    >
      {isCharging ? (
        <BatteryCharging className="w-[17px] h-[17px]" strokeWidth={2.2} />
      ) : (
        <Battery className="w-[17px] h-[17px]" strokeWidth={2} />
      )}
      <span className="text-[11px] font-semibold tracking-[0.06em] tabular-nums">
        {levelPercent}%
      </span>
    </div>
  );
};

export type GestureHudState =
  | { type: 'brightness'; value: number }
  | { type: 'timer'; running: boolean }
  | null;

export const GestureFeedbackHud: React.FC<{ state: GestureHudState }> = ({ state }) => {
  if (!state) return null;

  return (
    <div
      className="fixed left-1/2 -translate-x-1/2 z-40 pointer-events-none select-none animate-popup-in"
      style={{ top: 'calc(env(safe-area-inset-top, 0px) + 56px)' }}
    >
      <div className="flex items-center gap-2.5 px-3.5 py-2 rounded-2xl bg-[#161618]/90 backdrop-blur-md border border-white/12 shadow-[0_10px_30px_rgba(0,0,0,0.65)]">
        {state.type === 'brightness' ? (
          <>
            <Sun className="w-4 h-4 text-[#00ACC1]" strokeWidth={2.2} />
            <div className="w-24 h-1.5 rounded-full bg-white/15 overflow-hidden">
              <div
                className="h-full rounded-full bg-[#00ACC1] transition-[width] duration-75"
                style={{ width: `${Math.round(state.value * 100)}%` }}
              />
            </div>
            <span className="text-[11px] font-semibold text-white tabular-nums w-8 text-right">
              {Math.round(state.value * 100)}%
            </span>
          </>
        ) : (
          <>
            {state.running ? (
              <Play className="w-3.5 h-3.5 text-[#00ACC1] fill-[#00ACC1]" />
            ) : (
              <Pause className="w-3.5 h-3.5 text-[#E5E5EA] fill-[#E5E5EA]" />
            )}
            <span className="text-[12px] font-semibold tracking-wide text-white">
              {state.running ? 'Resumed' : 'Paused'}
            </span>
          </>
        )}
      </div>
    </div>
  );
};
