import React from 'react';
import { ClockSettings, PomodoroPhase } from '../types/clock';
import { FlipDigitPair } from './FlipDigits';
import { TimerActionButtons } from './ControlsAndOverlays';

interface ViewportSize {
  width: number;
  height: number;
}

interface ClockScreenProps {
  hourText: string;
  minuteText: string;
  secondText: string;
  amPmText: string | null;
  settings: ClockSettings;
  isLandscape: boolean;
  viewport: ViewportSize;
}

export const ClockScreen: React.FC<ClockScreenProps> = ({
  hourText,
  minuteText,
  secondText,
  amPmText,
  settings,
  isLandscape,
  viewport,
}) => {
  const padX = isLandscape ? 40 : 24;
  const padY = isLandscape ? 20 : 28;
  const availW = Math.max(260, viewport.width - padX * 2);
  const availH = Math.max(240, viewport.height - padY * 2);

  const pairWidth = isLandscape
    ? Math.min(availW * 0.36, 360)
    : Math.min(availW * 0.68, 300);
  const pairHeight = isLandscape
    ? Math.min(availH * 0.72, 380)
    : Math.min(availH * 0.32, 270);
  const fontSize = Math.round(Math.min(pairHeight * 0.88, pairWidth * 0.82));
  const gap = isLandscape
    ? Math.min(availW * 0.08, 72)
    : Math.min(availH * 0.05, 36);

  const secHeight = isLandscape ? 44 : 38;
  const secWidth = isLandscape ? 54 : 48;

  return (
    <div
      className="relative w-full h-full flex items-center justify-center shrink-0"
      style={{ padding: `${padY}px ${padX}px` }}
    >
      {/* Top-Left AM/PM indicator */}
      {amPmText && (
        <div
          className="absolute font-bold tracking-[0.06em]"
          style={{
            color: settings.digitColorHex,
            fontSize: isLandscape ? '24px' : '26px',
            left: isLandscape ? '104px' : '32px',
            top: isLandscape ? '30px' : '52px',
          }}
        >
          {amPmText}
        </div>
      )}

      {/* Main Hours & Minutes Flip Digits */}
      <div
        className={`flex items-center justify-center ${isLandscape ? 'flex-row' : 'flex-col'}`}
        style={{ gap: `${Math.round(gap)}px` }}
      >
        <FlipDigitPair
          value={hourText}
          digitColor={settings.digitColorHex}
          backgroundColor={settings.backgroundColorHex}
          showCardBacking={settings.showCardBacking}
          animateFlip={settings.flipAnimationEnabled}
          cardWidth={pairWidth}
          cardHeight={pairHeight}
          fontSize={fontSize}
          splitThickness={4}
        />
        <FlipDigitPair
          value={minuteText}
          digitColor={settings.digitColorHex}
          backgroundColor={settings.backgroundColorHex}
          showCardBacking={settings.showCardBacking}
          animateFlip={settings.flipAnimationEnabled}
          cardWidth={pairWidth}
          cardHeight={pairHeight}
          fontSize={fontSize}
          splitThickness={4}
        />
      </div>

      {/* Bottom-Right Seconds Flip Pair */}
      {settings.showSeconds && (
        <div
          className="absolute"
          style={{
            right: isLandscape ? '64px' : '28px',
            bottom: isLandscape ? '24px' : '34px',
          }}
        >
          <FlipDigitPair
            value={secondText}
            digitColor={settings.digitColorHex}
            backgroundColor={settings.backgroundColorHex}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={secWidth}
            cardHeight={secHeight}
            fontSize={Math.round(secHeight * 0.85)}
            splitThickness={2}
          />
        </div>
      )}
    </div>
  );
};

interface PomodoroScreenProps {
  remainingSeconds: number;
  phase: PomodoroPhase;
  isRunning: boolean;
  settings: ClockSettings;
  isLandscape: boolean;
  viewport: ViewportSize;
  onOpenSettings: () => void;
  onReset: () => void;
  onTogglePlayPause: () => void;
}

export const PomodoroScreen: React.FC<PomodoroScreenProps> = ({
  remainingSeconds,
  phase,
  isRunning,
  settings,
  isLandscape,
  viewport,
  onOpenSettings,
  onReset,
  onTogglePlayPause,
}) => {
  const minutes = Math.max(0, Math.floor(remainingSeconds / 60))
    .toString()
    .padStart(2, '0');
  const seconds = Math.max(0, remainingSeconds % 60)
    .toString()
    .padStart(2, '0');

  const subtitle =
    !isRunning &&
    remainingSeconds === settings.pomodoroFocusMinutes * 60 &&
    phase === PomodoroPhase.FOCUS
      ? 'FOCUS'
      : !isRunning
        ? `${phase} • PAUSED`
        : phase;

  return (
    <TimerModeLayout
      title="POMODORO"
      subtitle={subtitle}
      topOrLeftValue={minutes}
      bottomOrRightValue={seconds}
      isRunning={isRunning}
      settings={settings}
      isLandscape={isLandscape}
      viewport={viewport}
      onOpenSettings={onOpenSettings}
      onReset={onReset}
      onTogglePlayPause={onTogglePlayPause}
    />
  );
};

interface StopwatchScreenProps {
  elapsedMillis: number;
  isRunning: boolean;
  settings: ClockSettings;
  isLandscape: boolean;
  viewport: ViewportSize;
  onOpenSettings: () => void;
  onReset: () => void;
  onTogglePlayPause: () => void;
}

export const StopwatchScreen: React.FC<StopwatchScreenProps> = ({
  elapsedMillis,
  isRunning,
  settings,
  isLandscape,
  viewport,
  onOpenSettings,
  onReset,
  onTogglePlayPause,
}) => {
  const totalSeconds = Math.max(0, Math.floor(elapsedMillis / 1000));
  const hours = Math.floor(totalSeconds / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = totalSeconds % 60;

  const primaryFirst =
    hours > 0 ? hours.toString().padStart(2, '0') : minutes.toString().padStart(2, '0');
  const primarySecond =
    hours > 0 ? minutes.toString().padStart(2, '0') : seconds.toString().padStart(2, '0');

  const subtitle =
    elapsedMillis === 0 && !isRunning ? 'READY' : isRunning ? 'RUNNING' : 'PAUSED';

  return (
    <TimerModeLayout
      title="STOPWATCH"
      subtitle={subtitle}
      topOrLeftValue={primaryFirst}
      bottomOrRightValue={primarySecond}
      isRunning={isRunning}
      settings={settings}
      isLandscape={isLandscape}
      viewport={viewport}
      onOpenSettings={onOpenSettings}
      onReset={onReset}
      onTogglePlayPause={onTogglePlayPause}
    />
  );
};

interface TimerModeLayoutProps {
  title: string;
  subtitle: string;
  topOrLeftValue: string;
  bottomOrRightValue: string;
  isRunning: boolean;
  settings: ClockSettings;
  isLandscape: boolean;
  viewport: ViewportSize;
  onOpenSettings: () => void;
  onReset: () => void;
  onTogglePlayPause: () => void;
}

const TimerModeLayout: React.FC<TimerModeLayoutProps> = ({
  title,
  subtitle,
  topOrLeftValue,
  bottomOrRightValue,
  isRunning,
  settings,
  isLandscape,
  viewport,
  onOpenSettings,
  onReset,
  onTogglePlayPause,
}) => {
  const padX = isLandscape ? 32 : 24;
  const padY = isLandscape ? 16 : 28;
  const availW = Math.max(260, viewport.width - padX * 2);
  const availH = Math.max(240, viewport.height - padY * 2);

  if (isLandscape) {
    const pairWidth = Math.min(availW * 0.3, 320);
    const pairHeight = Math.min(availH * 0.66, 340);
    const fontSize = Math.round(Math.min(pairHeight * 0.88, pairWidth * 0.82));
    const gap = Math.min(availW * 0.06, 56);

    return (
      <div
        className="relative w-full h-full flex items-center justify-center shrink-0"
        style={{ padding: `${padY}px ${padX}px` }}
      >
        {/* Top-Center Title & Status */}
        <div className="absolute top-5 left-1/2 -translate-x-1/2 flex flex-col items-center gap-0.5 pointer-events-none">
          <span className="text-[#7D7D7D] text-[15px] font-bold tracking-[0.12em]">
            {title}
          </span>
          <span className="text-[#666666] text-[12px] font-medium tracking-[0.1em]">
            {subtitle}
          </span>
        </div>

        {/* Center Digits shifted left slightly to balance right action stack */}
        <div
          className="flex flex-row items-center justify-center pr-14"
          style={{ gap: `${Math.round(gap)}px` }}
        >
          <FlipDigitPair
            value={topOrLeftValue}
            digitColor={settings.digitColorHex}
            backgroundColor={settings.backgroundColorHex}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={pairWidth}
            cardHeight={pairHeight}
            fontSize={fontSize}
            splitThickness={4}
          />
          <FlipDigitPair
            value={bottomOrRightValue}
            digitColor={settings.digitColorHex}
            backgroundColor={settings.backgroundColorHex}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={pairWidth}
            cardHeight={pairHeight}
            fontSize={fontSize}
            splitThickness={4}
          />
        </div>

        {/* Right-Side Action Buttons */}
        <TimerActionButtons
          isLandscape={true}
          isRunning={isRunning}
          onOpenSettings={onOpenSettings}
          onStopReset={onReset}
          onTogglePlayPause={onTogglePlayPause}
          className="absolute right-8 top-1/2 -translate-y-1/2"
        />
      </div>
    );
  }

  const pairWidth = Math.min(availW * 0.64, 280);
  const pairHeight = Math.min(availH * 0.27, 230);
  const fontSize = Math.round(Math.min(pairHeight * 0.88, pairWidth * 0.82));
  const gap = Math.min(availH * 0.04, 28);

  return (
    <div
      className="relative w-full h-full flex flex-col items-center justify-between shrink-0"
      style={{ padding: `${padY}px ${padX}px` }}
    >
      {/* Top Header */}
      <div className="pt-11 flex flex-col items-center gap-1 pointer-events-none">
        <span className="text-[#8A8A8A] text-[18px] font-bold tracking-[0.12em]">
          {title}
        </span>
        <span className="text-[#707070] text-[13px] font-medium tracking-[0.1em]">
          {subtitle}
        </span>
      </div>

      {/* Stacked Digits */}
      <div
        className="flex flex-col items-center justify-center"
        style={{ gap: `${Math.round(gap)}px` }}
      >
        <FlipDigitPair
          value={topOrLeftValue}
          digitColor={settings.digitColorHex}
          backgroundColor={settings.backgroundColorHex}
          showCardBacking={settings.showCardBacking}
          animateFlip={settings.flipAnimationEnabled}
          cardWidth={pairWidth}
          cardHeight={pairHeight}
          fontSize={fontSize}
          splitThickness={4}
        />
        <FlipDigitPair
          value={bottomOrRightValue}
          digitColor={settings.digitColorHex}
          backgroundColor={settings.backgroundColorHex}
          showCardBacking={settings.showCardBacking}
          animateFlip={settings.flipAnimationEnabled}
          cardWidth={pairWidth}
          cardHeight={pairHeight}
          fontSize={fontSize}
          splitThickness={4}
        />
      </div>

      {/* Bottom Action Buttons */}
      <TimerActionButtons
        isLandscape={false}
        isRunning={isRunning}
        onOpenSettings={onOpenSettings}
        onStopReset={onReset}
        onTogglePlayPause={onTogglePlayPause}
        className="pb-5"
      />
    </div>
  );
};
