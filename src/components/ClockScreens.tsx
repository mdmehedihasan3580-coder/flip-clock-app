import React from 'react';
import { ClockSettings, ClockThemeAtmosphere, PomodoroPhase } from '../types/clock';
import { FlipColonDots, FlipDigitPair } from './FlipDigits';
import { TimerActionButtons } from './ControlsAndOverlays';
import { playFlipSound } from '../utils/alertHelper';

interface ViewportSize {
  width: number;
  height: number;
}

interface ClockScreenProps {
  hourText: string;
  minuteText: string;
  secondText: string;
  amPmText: string | null;
  dateText: string;
  settings: ClockSettings;
  atmosphere: ClockThemeAtmosphere;
  isLandscape: boolean;
  isActive: boolean;
  viewport: ViewportSize;
}

export const ClockScreen: React.FC<ClockScreenProps> = ({
  hourText,
  minuteText,
  secondText,
  amPmText,
  dateText,
  settings,
  atmosphere,
  isLandscape,
  isActive,
  viewport,
}) => {
  const padX = 24;
  const padY = isLandscape ? 20 : 28;
  const availW = Math.max(260, viewport.width - padX * 2);
  const availH = Math.max(220, viewport.height - padY * 2);

  const isLandscapeThree = isLandscape && settings.showSeconds;

  const gap = isLandscapeThree
    ? Math.max(6, Math.min(availW * 0.022, 18))
    : isLandscape
      ? Math.max(10, Math.min(availW * 0.036, 32))
      : Math.min(availH * 0.05, 36);

  const landscapeCardSize = isLandscapeThree
    ? Math.min((availW - gap * 4 - 24) / 3.25, availH * 0.68, 280)
    : Math.min((availW - gap * 2 - 18) * 0.37, availH * 0.72, 340);

  const portraitCardSize = Math.min(availW * 0.62, availH * 0.29, 255);
  const cardSize = isLandscape ? landscapeCardSize : portraitCardSize;
  const fontSize = Math.round(cardSize * 0.72);

  const handleFlip =
    isActive && settings.flipSoundEnabled ? () => playFlipSound(settings.flipSound) : undefined;

  const portraitGroupWidth = Math.min(availW, portraitCardSize + 24);
  const portraitSecSize = 40;

  return (
    <div
      className="relative w-full h-full flex items-center justify-center shrink-0"
      style={{ padding: `${padY}px ${padX}px` }}
    >
      {/* Top-Left AM/PM indicator in Landscape mode */}
      {isLandscape && amPmText && (
        <div
          className="absolute font-semibold tracking-[0.08em] leading-none"
          style={{
            color: atmosphere.metaTextColor,
            fontSize: '22px',
            left: '28px',
            top: '22px',
          }}
        >
          {amPmText}
        </div>
      )}

      {/* Optional Today's Date indicator centered cleanly */}
      {settings.showDate && (
        <div
          className="absolute left-1/2 -translate-x-1/2 font-semibold tracking-[0.16em] leading-none uppercase whitespace-nowrap pointer-events-none"
          style={{
            color: atmosphere.metaTextColor,
            opacity: atmosphere.isLightCanvas ? 0.68 : 0.62,
            fontSize: '12px',
            top: isLandscape ? '26px' : '52px',
          }}
        >
          {dateText}
        </div>
      )}

      {/* Main Hours, Minutes (and Seconds) Flip Digits */}
      {isLandscape ? (
        <div
          className="flex items-center justify-center flex-row"
          style={{ gap: `${Math.round(gap)}px` }}
        >
          <FlipDigitPair
            value={hourText}
            digitColor={settings.digitColorHex}
            backgroundColor={atmosphere.splitSeamColor}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={cardSize}
            cardHeight={cardSize}
            fontSize={fontSize}
            clockTheme={settings.clockTheme}
            cardStyle={settings.cardStyle}
            digitFont={settings.digitFont}
            splitThickness={4}
            onFlip={handleFlip}
          />
          <FlipColonDots atmosphere={atmosphere} cardHeight={cardSize} />
          <FlipDigitPair
            value={minuteText}
            digitColor={settings.digitColorHex}
            backgroundColor={atmosphere.splitSeamColor}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={cardSize}
            cardHeight={cardSize}
            fontSize={fontSize}
            clockTheme={settings.clockTheme}
            cardStyle={settings.cardStyle}
            digitFont={settings.digitFont}
            splitThickness={4}
            onFlip={handleFlip}
          />
          {isLandscapeThree && (
            <>
              <FlipColonDots atmosphere={atmosphere} cardHeight={cardSize} />
              <FlipDigitPair
                value={secondText}
                digitColor={settings.digitColorHex}
                backgroundColor={atmosphere.splitSeamColor}
                showCardBacking={settings.showCardBacking}
                animateFlip={settings.flipAnimationEnabled}
                cardWidth={cardSize}
                cardHeight={cardSize}
                fontSize={fontSize}
                clockTheme={settings.clockTheme}
                cardStyle={settings.cardStyle}
                digitFont={settings.digitFont}
                splitThickness={4}
                onFlip={handleFlip}
              />
            </>
          )}
        </div>
      ) : (
        <div
          className="flex flex-col items-center justify-center"
          style={{ width: `${Math.round(portraitGroupWidth)}px` }}
        >
          {amPmText && (
            <div
              className="self-start font-semibold tracking-[0.08em] leading-none mb-2.5"
              style={{
                color: atmosphere.metaTextColor,
                fontSize: '22px',
              }}
            >
              {amPmText}
            </div>
          )}
          <div
            className="flex flex-col items-center justify-center"
            style={{ gap: `${Math.round(Math.min(availH * 0.042, 30))}px` }}
          >
            <FlipDigitPair
              value={hourText}
              digitColor={settings.digitColorHex}
              backgroundColor={atmosphere.splitSeamColor}
              showCardBacking={settings.showCardBacking}
              animateFlip={settings.flipAnimationEnabled}
              cardWidth={portraitCardSize}
              cardHeight={portraitCardSize}
              fontSize={fontSize}
              clockTheme={settings.clockTheme}
              cardStyle={settings.cardStyle}
              digitFont={settings.digitFont}
              splitThickness={4}
              onFlip={handleFlip}
            />
            <FlipDigitPair
              value={minuteText}
              digitColor={settings.digitColorHex}
              backgroundColor={atmosphere.splitSeamColor}
              showCardBacking={settings.showCardBacking}
              animateFlip={settings.flipAnimationEnabled}
              cardWidth={portraitCardSize}
              cardHeight={portraitCardSize}
              fontSize={fontSize}
              clockTheme={settings.clockTheme}
              cardStyle={settings.cardStyle}
              digitFont={settings.digitFont}
              splitThickness={4}
              onFlip={handleFlip}
            />
          </div>
          {settings.showSeconds && (
            <div className="self-end mt-3">
              <FlipDigitPair
                value={secondText}
                digitColor={settings.digitColorHex}
                backgroundColor={atmosphere.splitSeamColor}
                showCardBacking={settings.showCardBacking}
                animateFlip={settings.flipAnimationEnabled}
                cardWidth={portraitSecSize}
                cardHeight={portraitSecSize}
                fontSize={Math.round(portraitSecSize * 0.72)}
                clockTheme={settings.clockTheme}
                cardStyle={settings.cardStyle}
                digitFont={settings.digitFont}
                splitThickness={2}
                onFlip={handleFlip}
              />
            </div>
          )}
        </div>
      )}
    </div>
  );
};

interface PomodoroScreenProps {
  remainingSeconds: number;
  phase: PomodoroPhase;
  completedCount: number;
  isRunning: boolean;
  settings: ClockSettings;
  atmosphere: ClockThemeAtmosphere;
  isLandscape: boolean;
  isActive: boolean;
  viewport: ViewportSize;
  onOpenSettings: () => void;
  onReset: () => void;
  onTogglePlayPause: () => void;
}

export const PomodoroScreen: React.FC<PomodoroScreenProps> = ({
  remainingSeconds,
  phase,
  completedCount,
  isRunning,
  settings,
  atmosphere,
  isLandscape,
  isActive,
  viewport,
  onOpenSettings,
  onReset,
  onTogglePlayPause,
}) => {
  const totalSeconds = Math.max(0, Math.floor(remainingSeconds));
  const hours = Math.floor(totalSeconds / 3600)
    .toString()
    .padStart(2, '0');
  const minutes = Math.floor((totalSeconds % 3600) / 60)
    .toString()
    .padStart(2, '0');
  const seconds = (totalSeconds % 60).toString().padStart(2, '0');

  const isFreshStart =
    !isRunning &&
    remainingSeconds === settings.pomodoroFocusMinutes * 60 &&
    phase === PomodoroPhase.FOCUS;

  const sessionTag = completedCount > 0 ? ` • #${completedCount + (phase === PomodoroPhase.FOCUS ? 1 : 0)}` : '';
  const statusTag = isFreshStart
    ? settings.pomodoroAutoLoop
      ? ' • AUTO LOOP'
      : ''
    : !isRunning
      ? ' • PAUSED'
      : settings.pomodoroAutoLoop
        ? ' • LOOP'
        : '';
  const subtitle = `${phase}${sessionTag}${statusTag}`;

  return (
    <TimerModeLayout
      title="POMODORO"
      subtitle={subtitle}
      firstValue={hours}
      secondValue={minutes}
      thirdValue={seconds}
      isRunning={isRunning}
      settings={settings}
      atmosphere={atmosphere}
      isLandscape={isLandscape}
      isActive={isActive}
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
  atmosphere: ClockThemeAtmosphere;
  isLandscape: boolean;
  isActive: boolean;
  viewport: ViewportSize;
  onOpenSettings: () => void;
  onReset: () => void;
  onTogglePlayPause: () => void;
}

export const StopwatchScreen: React.FC<StopwatchScreenProps> = ({
  elapsedMillis,
  isRunning,
  settings,
  atmosphere,
  isLandscape,
  isActive,
  viewport,
  onOpenSettings,
  onReset,
  onTogglePlayPause,
}) => {
  const totalSeconds = Math.max(0, Math.floor(elapsedMillis / 1000));
  const hours = Math.floor(totalSeconds / 3600)
    .toString()
    .padStart(2, '0');
  const minutes = Math.floor((totalSeconds % 3600) / 60)
    .toString()
    .padStart(2, '0');
  const seconds = (totalSeconds % 60).toString().padStart(2, '0');

  const subtitle =
    elapsedMillis === 0 && !isRunning ? 'READY' : isRunning ? 'RUNNING' : 'PAUSED';

  return (
    <TimerModeLayout
      title="STOPWATCH"
      subtitle={subtitle}
      firstValue={hours}
      secondValue={minutes}
      thirdValue={seconds}
      isRunning={isRunning}
      settings={settings}
      atmosphere={atmosphere}
      isLandscape={isLandscape}
      isActive={isActive}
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
  firstValue: string;
  secondValue: string;
  thirdValue: string;
  isRunning: boolean;
  settings: ClockSettings;
  atmosphere: ClockThemeAtmosphere;
  isLandscape: boolean;
  isActive: boolean;
  viewport: ViewportSize;
  onOpenSettings: () => void;
  onReset: () => void;
  onTogglePlayPause: () => void;
}

const TimerModeLayout: React.FC<TimerModeLayoutProps> = ({
  title,
  subtitle,
  firstValue,
  secondValue,
  thirdValue,
  isRunning,
  settings,
  atmosphere,
  isLandscape,
  isActive,
  viewport,
  onOpenSettings,
  onReset,
  onTogglePlayPause,
}) => {
  const padX = 24;
  const padY = isLandscape ? 16 : 28;
  const availW = Math.max(260, viewport.width - padX * 2);
  const availH = Math.max(220, viewport.height - padY * 2);
  const handleFlip =
    isActive && settings.flipSoundEnabled ? () => playFlipSound(settings.flipSound) : undefined;

  if (isLandscape) {
    const sideClearance = 76;
    const digitsAreaWidth = Math.max(200, availW - sideClearance * 2);
    const gap = Math.max(6, Math.min(digitsAreaWidth * 0.02, 16));
    const cardSize = Math.min((digitsAreaWidth - gap * 4 - 22) / 3.25, availH * 0.64, 240);
    const fontSize = Math.round(cardSize * 0.72);

    return (
      <div
        className="relative w-full h-full flex items-center justify-center shrink-0"
        style={{ padding: `${padY}px ${padX}px` }}
      >
        {/* Top-Center Title & Status */}
        <div className="absolute top-4 left-1/2 -translate-x-1/2 flex flex-col items-center gap-1 pointer-events-none">
          <span
            className="text-[15px] font-semibold tracking-[0.14em] leading-none"
            style={{ color: atmosphere.titleTextColor }}
          >
            {title}
          </span>
          <span
            className="text-[11px] font-medium tracking-[0.12em] leading-none"
            style={{ color: atmosphere.subtitleTextColor }}
          >
            {subtitle}
          </span>
        </div>

        {/* 3 Equal Flip Cards (HH : MM : SS) dead-centered horizontally & vertically */}
        <div
          className="flex flex-row items-center justify-center"
          style={{ gap: `${Math.round(gap)}px` }}
        >
          <FlipDigitPair
            value={firstValue}
            digitColor={settings.digitColorHex}
            backgroundColor={atmosphere.splitSeamColor}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={cardSize}
            cardHeight={cardSize}
            fontSize={fontSize}
            clockTheme={settings.clockTheme}
            cardStyle={settings.cardStyle}
            digitFont={settings.digitFont}
            splitThickness={4}
            onFlip={handleFlip}
          />
          <FlipColonDots atmosphere={atmosphere} cardHeight={cardSize} />
          <FlipDigitPair
            value={secondValue}
            digitColor={settings.digitColorHex}
            backgroundColor={atmosphere.splitSeamColor}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={cardSize}
            cardHeight={cardSize}
            fontSize={fontSize}
            clockTheme={settings.clockTheme}
            cardStyle={settings.cardStyle}
            digitFont={settings.digitFont}
            splitThickness={4}
            onFlip={handleFlip}
          />
          <FlipColonDots atmosphere={atmosphere} cardHeight={cardSize} />
          <FlipDigitPair
            value={thirdValue}
            digitColor={settings.digitColorHex}
            backgroundColor={atmosphere.splitSeamColor}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={cardSize}
            cardHeight={cardSize}
            fontSize={fontSize}
            clockTheme={settings.clockTheme}
            cardStyle={settings.cardStyle}
            digitFont={settings.digitFont}
            splitThickness={4}
            onFlip={handleFlip}
          />
        </div>

        {/* Right-Side Action Buttons */}
        <TimerActionButtons
          isLandscape={true}
          isRunning={isRunning}
          onOpenSettings={onOpenSettings}
          onStopReset={onReset}
          onTogglePlayPause={onTogglePlayPause}
          atmosphere={atmosphere}
          className="absolute right-5 top-1/2 -translate-y-1/2"
        />
      </div>
    );
  }

  const cardSize = Math.min(availW * 0.56, availH * 0.24, 215);
  const fontSize = Math.round(cardSize * 0.72);
  const gap = Math.min(availH * 0.032, 22);
  const groupWidth = Math.min(availW, cardSize + 24);
  const secSize = 40;

  return (
    <div
      className="relative w-full h-full flex items-center justify-center shrink-0"
      style={{ padding: `${padY}px ${padX}px` }}
    >
      {/* Top Header */}
      <div className="absolute top-14 left-1/2 -translate-x-1/2 flex flex-col items-center gap-1 pointer-events-none">
        <span
          className="text-[15px] font-semibold tracking-[0.14em] leading-none"
          style={{ color: atmosphere.titleTextColor }}
        >
          {title}
        </span>
        <span
          className="text-[11px] font-medium tracking-[0.12em] leading-none"
          style={{ color: atmosphere.subtitleTextColor }}
        >
          {subtitle}
        </span>
      </div>

      {/* Stacked Hours & Minutes dead-centered with tucked Seconds right below */}
      <div
        className="flex flex-col items-center justify-center"
        style={{ width: `${Math.round(groupWidth)}px` }}
      >
        <div
          className="flex flex-col items-center justify-center"
          style={{ gap: `${Math.round(gap)}px` }}
        >
          <FlipDigitPair
            value={firstValue}
            digitColor={settings.digitColorHex}
            backgroundColor={atmosphere.splitSeamColor}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={cardSize}
            cardHeight={cardSize}
            fontSize={fontSize}
            clockTheme={settings.clockTheme}
            cardStyle={settings.cardStyle}
            digitFont={settings.digitFont}
            splitThickness={4}
            onFlip={handleFlip}
          />
          <FlipDigitPair
            value={secondValue}
            digitColor={settings.digitColorHex}
            backgroundColor={atmosphere.splitSeamColor}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={cardSize}
            cardHeight={cardSize}
            fontSize={fontSize}
            clockTheme={settings.clockTheme}
            cardStyle={settings.cardStyle}
            digitFont={settings.digitFont}
            splitThickness={4}
            onFlip={handleFlip}
          />
        </div>

        <div className="self-end mt-2.5">
          <FlipDigitPair
            value={thirdValue}
            digitColor={settings.digitColorHex}
            backgroundColor={atmosphere.splitSeamColor}
            showCardBacking={settings.showCardBacking}
            animateFlip={settings.flipAnimationEnabled}
            cardWidth={secSize}
            cardHeight={secSize}
            fontSize={Math.round(secSize * 0.72)}
            clockTheme={settings.clockTheme}
            cardStyle={settings.cardStyle}
            digitFont={settings.digitFont}
            splitThickness={2}
            onFlip={handleFlip}
          />
        </div>
      </div>

      {/* Bottom Action Buttons centered horizontally */}
      <TimerActionButtons
        isLandscape={false}
        isRunning={isRunning}
        onOpenSettings={onOpenSettings}
        onStopReset={onReset}
        onTogglePlayPause={onTogglePlayPause}
        atmosphere={atmosphere}
        className="absolute bottom-7 left-1/2 -translate-x-1/2"
      />
    </div>
  );
};
