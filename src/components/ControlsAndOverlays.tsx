import React from 'react';
import { Pipette, Pause, Play, Settings, Square } from 'lucide-react';
import { APP_MODES } from '../types/clock';

interface FloatingColorPickerPillProps {
  visible: boolean;
  isLandscape: boolean;
  onClick: () => void;
}

export const FloatingColorPickerPill: React.FC<FloatingColorPickerPillProps> = ({
  visible,
  isLandscape,
  onClick,
}) => {
  return (
    <button
      type="button"
      onClick={(e) => {
        e.stopPropagation();
        onClick();
      }}
      aria-label="Color and Theme Picker"
      title="Appearance & Colors"
      className={`fixed left-0 z-30 flex items-center justify-center rounded-r-[28px] bg-[#111111] border border-l-0 border-[#282828] pl-2.5 pr-2 py-[7px] min-h-[48px] transition-all duration-200 cursor-pointer hover:bg-[#191919] active:scale-95 focus-visible:outline-2 focus-visible:outline-[#00ACC1] ${
        isLandscape ? 'top-5' : 'top-24'
      } ${visible ? 'opacity-100 translate-x-0 pointer-events-auto' : 'opacity-0 -translate-x-full pointer-events-none'}`}
    >
      <span className="w-[34px] h-[34px] rounded-full bg-[#00ACC1] flex items-center justify-center shadow-sm">
        <Pipette className="w-[18px] h-[18px] text-white" strokeWidth={2.2} />
      </span>
    </button>
  );
};

interface TimerActionButtonsProps {
  isLandscape: boolean;
  isRunning: boolean;
  onOpenSettings: () => void;
  onStopReset: () => void;
  onTogglePlayPause: () => void;
  className?: string;
}

export const TimerActionButtons: React.FC<TimerActionButtonsProps> = ({
  isLandscape,
  isRunning,
  onOpenSettings,
  onStopReset,
  onTogglePlayPause,
  className = '',
}) => {
  return (
    <div
      onClick={(e) => e.stopPropagation()}
      className={`flex items-center justify-center ${
        isLandscape ? 'flex-col gap-[22px]' : 'flex-row gap-[26px]'
      } ${className}`}
    >
      <CircleActionButton
        label="Settings"
        onClick={onOpenSettings}
        icon={<Settings className="w-[21px] h-[21px] text-[#121212]" strokeWidth={2.2} />}
      />
      <CircleActionButton
        label="Reset"
        onClick={onStopReset}
        icon={<Square className="w-[18px] h-[18px] text-[#121212] fill-[#121212]" />}
      />
      <CircleActionButton
        label={isRunning ? 'Pause' : 'Start'}
        onClick={onTogglePlayPause}
        icon={
          isRunning ? (
            <Pause className="w-[21px] h-[21px] text-[#121212] fill-[#121212]" />
          ) : (
            <Play className="w-[21px] h-[21px] text-[#121212] fill-[#121212] translate-x-[1px]" />
          )
        }
      />
    </div>
  );
};

interface CircleActionButtonProps {
  label: string;
  onClick: () => void;
  icon: React.ReactNode;
}

const CircleActionButton: React.FC<CircleActionButtonProps> = ({ label, onClick, icon }) => {
  return (
    <button
      type="button"
      aria-label={label}
      title={label}
      onClick={onClick}
      className="w-[44px] h-[44px] rounded-full bg-[#F2F2F2] flex items-center justify-center cursor-pointer transition-transform duration-150 hover:bg-white active:scale-90 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#00ACC1]"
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
}

export const ModeNavigationBar: React.FC<ModeNavigationBarProps> = ({
  visible,
  isLandscape,
  currentModeIndex,
  onSelectMode,
}) => {
  return (
    <nav
      aria-label="Clock Modes"
      onClick={(e) => e.stopPropagation()}
      className={`fixed left-1/2 -translate-x-1/2 z-30 flex items-center gap-1.5 px-2 py-[5px] rounded-3xl bg-[#161616]/85 backdrop-blur-md border border-[#2B2B2B] transition-opacity duration-200 ${
        isLandscape ? 'bottom-3' : 'top-3'
      } ${visible ? 'opacity-100 pointer-events-auto' : 'opacity-0 pointer-events-none'}`}
    >
      {APP_MODES.map((mode, index) => {
        const selected = index === currentModeIndex;
        return (
          <button
            key={mode.id}
            type="button"
            onClick={() => onSelectMode(index)}
            className={`px-3.5 py-2 min-h-[36px] rounded-[18px] text-[11px] tracking-[0.08em] whitespace-nowrap shrink-0 transition-colors duration-150 cursor-pointer focus-visible:outline-2 focus-visible:outline-[#00ACC1] ${
              selected
                ? 'bg-[#2E2E2E] text-white font-bold'
                : 'bg-transparent text-[#888888] font-medium hover:text-[#CCCCCC]'
            }`}
          >
            {mode.label}
          </button>
        );
      })}
    </nav>
  );
};
