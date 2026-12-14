import React, { useCallback, useEffect, useRef, useState } from 'react';
import {
  APP_MODES,
  ClockSettings,
  OrientationMode,
  PomodoroPhase,
  loadClockSettings,
  saveClockSettings,
} from './types/clock';
import { ClockScreen, PomodoroScreen, StopwatchScreen } from './components/ClockScreens';
import { FloatingColorPickerPill, ModeNavigationBar } from './components/ControlsAndOverlays';
import { ColorThemeSheet, SettingsSheet } from './components/Sheets';
import { triggerCompletionAlert } from './utils/alertHelper';

interface TimeSnapshot {
  hourText: string;
  minuteText: string;
  secondText: string;
  amPmText: string | null;
}

function readClockSnapshot(is24Hour: boolean, leadingZeroHour: boolean): TimeSnapshot {
  const now = new Date();
  const h24 = now.getHours();
  const minute = now.getMinutes();
  const second = now.getSeconds();

  let hourText: string;
  let amPmText: string | null;

  if (is24Hour) {
    hourText = h24.toString().padStart(2, '0');
    amPmText = null;
  } else {
    const h12 = h24 % 12 === 0 ? 12 : h24 % 12;
    hourText = leadingZeroHour ? h12.toString().padStart(2, '0') : h12.toString();
    amPmText = h24 < 12 ? 'AM' : 'PM';
  }

  return {
    hourText,
    minuteText: minute.toString().padStart(2, '0'),
    secondText: second.toString().padStart(2, '0'),
    amPmText,
  };
}

export default function App() {
  const [settings, setSettings] = useState<ClockSettings>(() => loadClockSettings());
  const [viewport, setViewport] = useState({
    width: typeof window !== 'undefined' ? window.innerWidth : 1280,
    height: typeof window !== 'undefined' ? window.innerHeight : 720,
  });

  // Track browser window size for responsive scaling & Auto Rotate
  useEffect(() => {
    const handleResize = () => {
      setViewport({ width: window.innerWidth, height: window.innerHeight });
    };
    window.addEventListener('resize', handleResize);
    return () => window.removeEventListener('resize', handleResize);
  }, []);

  const isLandscape =
    settings.orientationMode === OrientationMode.LANDSCAPE
      ? true
      : settings.orientationMode === OrientationMode.PORTRAIT
        ? false
        : viewport.width >= viewport.height;

  // Screen Wake Lock when Keep Screen Awake is enabled
  useEffect(() => {
    let wakeLock: { release: () => Promise<void> } | null = null;
    const nav = navigator as Navigator & {
      wakeLock?: { request: (type: 'screen') => Promise<{ release: () => Promise<void> }> };
    };

    if (settings.keepScreenOn && nav.wakeLock) {
      nav.wakeLock
        .request('screen')
        .then((sentinel) => {
          wakeLock = sentinel;
        })
        .catch(() => {});
    }

    return () => {
      if (wakeLock) {
        wakeLock.release().catch(() => {});
      }
    };
  }, [settings.keepScreenOn]);

  // Pomodoro state
  const [pomoPhase, setPomoPhase] = useState<PomodoroPhase>(PomodoroPhase.FOCUS);
  const [pomoRunning, setPomoRunning] = useState(false);
  const [pomoRemainingSeconds, setPomoRemainingSeconds] = useState(
    () => settings.pomodoroFocusMinutes * 60
  );

  // Stopwatch state
  const [swRunning, setSwRunning] = useState(false);
  const [swDisplayMs, setSwDisplayMs] = useState(0);
  const swAccumulatedRef = useRef(0);
  const swStartElapsedRef = useRef(0);

  const updateSettings = useCallback(
    (updated: ClockSettings) => {
      const focusChanged = updated.pomodoroFocusMinutes !== settings.pomodoroFocusMinutes;
      const fullscreenChanged = updated.immersiveFullscreen !== settings.immersiveFullscreen;

      setSettings(updated);
      saveClockSettings(updated);

      if (focusChanged && !pomoRunning && pomoPhase === PomodoroPhase.FOCUS) {
        setPomoRemainingSeconds(updated.pomodoroFocusMinutes * 60);
      }

      if (fullscreenChanged && typeof document !== 'undefined') {
        if (updated.immersiveFullscreen && !document.fullscreenElement) {
          document.documentElement.requestFullscreen?.().catch(() => {});
        } else if (!updated.immersiveFullscreen && document.fullscreenElement) {
          document.exitFullscreen?.().catch(() => {});
        }
      }
    },
    [settings.pomodoroFocusMinutes, settings.immersiveFullscreen, pomoRunning, pomoPhase]
  );

  // Clock ticker (200ms poll matching MainActivity.kt)
  const [clock, setClock] = useState<TimeSnapshot>(() =>
    readClockSnapshot(settings.is24Hour, settings.leadingZeroHour)
  );

  useEffect(() => {
    setClock(readClockSnapshot(settings.is24Hour, settings.leadingZeroHour));
    const id = window.setInterval(() => {
      setClock(readClockSnapshot(settings.is24Hour, settings.leadingZeroHour));
    }, 200);
    return () => window.clearInterval(id);
  }, [settings.is24Hour, settings.leadingZeroHour]);

  // Pomodoro countdown ticker (monotonic clock matching SystemClock.elapsedRealtime)
  const settingsRef = useRef(settings);
  settingsRef.current = settings;

  useEffect(() => {
    if (!pomoRunning) return;
    let lastTick = performance.now();

    const id = window.setInterval(() => {
      const now = performance.now();
      const elapsedSec = Math.floor((now - lastTick) / 1000);
      if (elapsedSec >= 1) {
        lastTick += elapsedSec * 1000;
        setPomoRemainingSeconds((prev) => {
          const next = Math.max(0, prev - elapsedSec);
          if (next === 0) {
            const cur = settingsRef.current;
            triggerCompletionAlert(cur.soundAlertEnabled, cur.vibrationAlertEnabled);
            setPomoRunning(false);
            setPomoPhase((currentPhase) => {
              const nextPhase =
                currentPhase === PomodoroPhase.FOCUS
                  ? PomodoroPhase.BREAK
                  : PomodoroPhase.FOCUS;
              setPomoRemainingSeconds(
                nextPhase === PomodoroPhase.FOCUS
                  ? cur.pomodoroFocusMinutes * 60
                  : cur.pomodoroBreakMinutes * 60
              );
              return nextPhase;
            });
          }
          return next;
        });
      }
    }, 250);

    return () => window.clearInterval(id);
  }, [pomoRunning, pomoPhase]);

  // Stopwatch ticker (100ms poll matching MainActivity.kt)
  useEffect(() => {
    if (!swRunning) return;
    swStartElapsedRef.current = performance.now();
    const id = window.setInterval(() => {
      setSwDisplayMs(swAccumulatedRef.current + (performance.now() - swStartElapsedRef.current));
    }, 100);
    return () => window.clearInterval(id);
  }, [swRunning]);

  // Mode pager, auto-hiding bar, sheets
  const [currentModeIndex, setCurrentModeIndex] = useState(0);
  const [showModeBar, setShowModeBar] = useState(true);
  const [interactionNonce, setInteractionNonce] = useState(0);
  const [showColorSheet, setShowColorSheet] = useState(false);
  const [showSettingsSheet, setShowSettingsSheet] = useState(false);

  const wakeModeBar = useCallback(() => {
    setInteractionNonce((n) => n + 1);
  }, []);

  useEffect(() => {
    setShowModeBar(true);
    const id = window.setTimeout(() => {
      setShowModeBar(false);
    }, 2800);
    return () => window.clearTimeout(id);
  }, [interactionNonce, currentModeIndex]);

  // Keyboard navigation (ArrowLeft / ArrowRight for modes)
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (showColorSheet || showSettingsSheet) return;
      if (e.key === 'ArrowRight') {
        setCurrentModeIndex((i) => Math.min(APP_MODES.length - 1, i + 1));
      } else if (e.key === 'ArrowLeft') {
        setCurrentModeIndex((i) => Math.max(0, i - 1));
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [showColorSheet, showSettingsSheet]);

  // Touch / Mouse horizontal swipe + long-press (600ms) for settings
  const pointerStartRef = useRef<{ x: number; y: number; time: number } | null>(null);
  const longPressTimerRef = useRef<number | null>(null);
  const longPressFiredRef = useRef(false);

  const clearLongPress = () => {
    if (longPressTimerRef.current !== null) {
      window.clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (showColorSheet || showSettingsSheet) return;
    if ((e.target as HTMLElement).closest('button, nav, input')) return;

    pointerStartRef.current = { x: e.clientX, y: e.clientY, time: performance.now() };
    longPressFiredRef.current = false;

    clearLongPress();
    longPressTimerRef.current = window.setTimeout(() => {
      longPressFiredRef.current = true;
      setShowSettingsSheet(true);
    }, 600);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!pointerStartRef.current) return;
    const dx = Math.abs(e.clientX - pointerStartRef.current.x);
    const dy = Math.abs(e.clientY - pointerStartRef.current.y);
    if (dx > 12 || dy > 12) {
      clearLongPress();
    }
  };

  const handlePointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    clearLongPress();
    if (!pointerStartRef.current) return;
    const dx = e.clientX - pointerStartRef.current.x;
    const dy = e.clientY - pointerStartRef.current.y;
    pointerStartRef.current = null;

    if (longPressFiredRef.current) return;

    if (Math.abs(dx) > 54 && Math.abs(dx) > Math.abs(dy) * 1.2) {
      if (dx < 0) {
        setCurrentModeIndex((i) => Math.min(APP_MODES.length - 1, i + 1));
      } else {
        setCurrentModeIndex((i) => Math.max(0, i - 1));
      }
      wakeModeBar();
    } else if (Math.abs(dx) < 12 && Math.abs(dy) < 12) {
      wakeModeBar();
    }
  };

  const handlePointerCancel = () => {
    clearLongPress();
    pointerStartRef.current = null;
  };

  return (
    <main
      className="relative w-full h-full overflow-hidden transition-colors duration-200"
      style={{ backgroundColor: settings.backgroundColorHex }}
      onPointerDown={handlePointerDown}
      onPointerMove={handlePointerMove}
      onPointerUp={handlePointerUp}
      onPointerCancel={handlePointerCancel}
      onContextMenu={(e) => {
        e.preventDefault();
        setShowSettingsSheet(true);
      }}
    >
      {/* 3-Page Horizontal Swipe Track */}
      <div
        className="flex w-full h-full transition-transform duration-300 ease-[cubic-bezier(0.22,1,0.36,1)]"
        style={{ transform: `translate3d(-${currentModeIndex * 100}%, 0, 0)` }}
      >
        <div className="w-full h-full shrink-0">
          <ClockScreen
            hourText={clock.hourText}
            minuteText={clock.minuteText}
            secondText={clock.secondText}
            amPmText={clock.amPmText}
            settings={settings}
            isLandscape={isLandscape}
            viewport={viewport}
          />
        </div>

        <div className="w-full h-full shrink-0">
          <PomodoroScreen
            remainingSeconds={pomoRemainingSeconds}
            phase={pomoPhase}
            isRunning={pomoRunning}
            settings={settings}
            isLandscape={isLandscape}
            viewport={viewport}
            onOpenSettings={() => setShowSettingsSheet(true)}
            onReset={() => {
              setPomoRunning(false);
              setPomoPhase(PomodoroPhase.FOCUS);
              setPomoRemainingSeconds(settings.pomodoroFocusMinutes * 60);
            }}
            onTogglePlayPause={() => {
              if (pomoRemainingSeconds <= 0) {
                setPomoRemainingSeconds(settings.pomodoroFocusMinutes * 60);
              }
              setPomoRunning((r) => !r);
            }}
          />
        </div>

        <div className="w-full h-full shrink-0">
          <StopwatchScreen
            elapsedMillis={swDisplayMs}
            isRunning={swRunning}
            settings={settings}
            isLandscape={isLandscape}
            viewport={viewport}
            onOpenSettings={() => setShowSettingsSheet(true)}
            onReset={() => {
              setSwRunning(false);
              swAccumulatedRef.current = 0;
              setSwDisplayMs(0);
            }}
            onTogglePlayPause={() => {
              if (swRunning) {
                swAccumulatedRef.current += performance.now() - swStartElapsedRef.current;
                setSwDisplayMs(swAccumulatedRef.current);
                setSwRunning(false);
              } else {
                swStartElapsedRef.current = performance.now();
                setSwRunning(true);
              }
            }}
          />
        </div>
      </div>

      {/* Top-Left Floating Color Picker Pill */}
      <FloatingColorPickerPill
        visible={settings.showFloatingColorButton}
        isLandscape={isLandscape}
        onClick={() => setShowColorSheet(true)}
      />

      {/* Auto-Hiding Mode Navigation Bar */}
      <ModeNavigationBar
        visible={showModeBar}
        isLandscape={isLandscape}
        currentModeIndex={currentModeIndex}
        onSelectMode={(index) => {
          setCurrentModeIndex(index);
          wakeModeBar();
        }}
      />

      {/* Bottom Sheets */}
      {showColorSheet && (
        <ColorThemeSheet
          settings={settings}
          onUpdateSettings={updateSettings}
          onDismiss={() => setShowColorSheet(false)}
        />
      )}

      {showSettingsSheet && (
        <SettingsSheet
          settings={settings}
          onUpdateSettings={updateSettings}
          onDismiss={() => setShowSettingsSheet(false)}
        />
      )}
    </main>
  );
}
