import React, { useCallback, useEffect, useRef, useState } from 'react';
import {
  APP_MODES,
  ClockSettings,
  OrientationMode,
  PomodoroPhase,
  ReminderItem,
  loadClockSettings,
  loadReminders,
  resolveClockThemeAtmosphere,
  saveClockSettings,
  saveReminders,
} from './types/clock';
import { ClockScreen, PomodoroScreen, StopwatchScreen } from './components/ClockScreens';
import {
  BatteryStatusBadge,
  GestureFeedbackHud,
  GestureHudState,
  ModeNavigationBar,
  SubtleReminderButton,
  SubtleSettingsButton,
} from './components/ControlsAndOverlays';
import { ReminderAlertOverlay, ReminderSheet } from './components/ReminderSheet';
import { SettingsSheet, TimerSettingsSheet } from './components/Sheets';
import {
  playHourlyChime,
  startAmbientFocusSound,
  stopAmbientFocusSound,
  triggerCompletionAlert,
} from './utils/alertHelper';

interface TimeSnapshot {
  hourText: string;
  minuteText: string;
  secondText: string;
  amPmText: string | null;
  dateText: string;
}

const WEEKDAYS = ['SUN', 'MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT'];
const MONTHS = ['JAN', 'FEB', 'MAR', 'APR', 'MAY', 'JUN', 'JUL', 'AUG', 'SEP', 'OCT', 'NOV', 'DEC'];

const BURN_IN_SHIFTS: [number, number][] = [
  [0, 0],
  [2, 0],
  [2, 2],
  [0, 2],
  [-2, 2],
  [-2, 0],
  [-2, -2],
  [0, -2],
  [2, -2],
];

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

  const dayStr = WEEKDAYS[now.getDay()];
  const monthStr = MONTHS[now.getMonth()];
  const dateNum = now.getDate().toString().padStart(2, '0');

  return {
    hourText,
    minuteText: minute.toString().padStart(2, '0'),
    secondText: second.toString().padStart(2, '0'),
    amPmText,
    dateText: `${dayStr} • ${monthStr} ${dateNum}`,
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

  // Screen Wake Lock when Keep Screen Awake is enabled (+ native iOS / Windows Electron bridges)
  useEffect(() => {
    const bridgeWin = window as Window & {
      webkit?: { messageHandlers?: { iosBridge?: { postMessage: (msg: unknown) => void } } };
      winBridge?: { send: (msg: unknown) => void };
    };
    bridgeWin.webkit?.messageHandlers?.iosBridge?.postMessage({
      action: 'keepScreenOn',
      enabled: settings.keepScreenOn,
    });
    bridgeWin.winBridge?.send({ action: 'keepScreenOn', enabled: settings.keepScreenOn });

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

  // Native iOS orientation sync (when running inside FlipClock.ipa)
  useEffect(() => {
    const iosBridge = (
      window as Window & {
        webkit?: { messageHandlers?: { iosBridge?: { postMessage: (msg: unknown) => void } } };
      }
    ).webkit?.messageHandlers?.iosBridge;
    iosBridge?.postMessage({ action: 'orientation', mode: settings.orientationMode });
  }, [settings.orientationMode]);

  // OLED Burn-in protection micro-drift every 45s
  const [burnInStep, setBurnInStep] = useState(0);
  useEffect(() => {
    if (!settings.oledBurnInProtection) {
      setBurnInStep(0);
      return;
    }
    const id = window.setInterval(() => {
      setBurnInStep((s) => (s + 1) % BURN_IN_SHIFTS.length);
    }, 45000);
    return () => window.clearInterval(id);
  }, [settings.oledBurnInProtection]);
  const [burnInX, burnInY] = settings.oledBurnInProtection
    ? BURN_IN_SHIFTS[burnInStep]
    : [0, 0];

  // Pomodoro state
  const [pomoPhase, setPomoPhase] = useState<PomodoroPhase>(PomodoroPhase.FOCUS);
  const [pomoRunning, setPomoRunning] = useState(false);
  const [pomoCompletedCount, setPomoCompletedCount] = useState(0);
  const [pomoRemainingSeconds, setPomoRemainingSeconds] = useState(
    () => settings.pomodoroFocusMinutes * 60
  );

  // Ambient focus sound while Pomodoro is running
  useEffect(() => {
    if (pomoRunning && settings.ambientFocusSoundEnabled) {
      startAmbientFocusSound(settings.ambientSound);
    } else {
      stopAmbientFocusSound();
    }
  }, [pomoRunning, settings.ambientFocusSoundEnabled, settings.ambientSound]);

  useEffect(() => {
    return () => {
      stopAmbientFocusSound();
    };
  }, []);

  // Real Battery Status API (when supported by browser)
  const [batteryInfo, setBatteryInfo] = useState<{ levelPercent: number; charging: boolean } | null>(null);
  useEffect(() => {
    const nav = navigator as Navigator & {
      getBattery?: () => Promise<{
        level: number;
        charging: boolean;
        addEventListener: (type: string, listener: () => void) => void;
        removeEventListener: (type: string, listener: () => void) => void;
      }>;
    };
    if (!nav.getBattery) return;

    let active = true;
    let cleanup: (() => void) | null = null;

    nav
      .getBattery()
      .then((battery) => {
        if (!active) return;
        const sync = () => {
          setBatteryInfo({
            levelPercent: Math.round(battery.level * 100),
            charging: battery.charging,
          });
        };
        sync();
        battery.addEventListener('levelchange', sync);
        battery.addEventListener('chargingchange', sync);
        cleanup = () => {
          battery.removeEventListener('levelchange', sync);
          battery.removeEventListener('chargingchange', sync);
        };
      })
      .catch(() => {});

    return () => {
      active = false;
      cleanup?.();
    };
  }, []);

  // Stopwatch state
  const [swRunning, setSwRunning] = useState(false);
  const [swDisplayMs, setSwDisplayMs] = useState(0);
  const swAccumulatedRef = useRef(0);
  const swStartElapsedRef = useRef(0);

  const updateSettings = useCallback(
    (updated: ClockSettings) => {
      const focusChanged = updated.pomodoroFocusMinutes !== settings.pomodoroFocusMinutes;
      const breakChanged = updated.pomodoroBreakMinutes !== settings.pomodoroBreakMinutes;
      const breakDisabledNow = !updated.pomodoroBreakEnabled && settings.pomodoroBreakEnabled;
      const fullscreenChanged = updated.immersiveFullscreen !== settings.immersiveFullscreen;

      setSettings(updated);
      saveClockSettings(updated);

      if (breakDisabledNow && !pomoRunning && pomoPhase === PomodoroPhase.BREAK) {
        setPomoPhase(PomodoroPhase.FOCUS);
        setPomoRemainingSeconds(updated.pomodoroFocusMinutes * 60);
      } else if (focusChanged && !pomoRunning && pomoPhase === PomodoroPhase.FOCUS) {
        setPomoRemainingSeconds(updated.pomodoroFocusMinutes * 60);
      } else if (breakChanged && !pomoRunning && pomoPhase === PomodoroPhase.BREAK) {
        setPomoRemainingSeconds(updated.pomodoroBreakMinutes * 60);
      }

      if (fullscreenChanged && typeof document !== 'undefined') {
        const winBridge = (
          window as Window & { winBridge?: { send: (msg: unknown) => void } }
        ).winBridge;
        if (winBridge) {
          winBridge.send({ action: 'fullscreen', enabled: updated.immersiveFullscreen });
        } else if (updated.immersiveFullscreen && !document.fullscreenElement) {
          document.documentElement.requestFullscreen?.().catch(() => {});
        } else if (!updated.immersiveFullscreen && document.fullscreenElement) {
          document.exitFullscreen?.().catch(() => {});
        }
      }
    },
    [
      settings.pomodoroFocusMinutes,
      settings.pomodoroBreakMinutes,
      settings.pomodoroBreakEnabled,
      settings.immersiveFullscreen,
      pomoRunning,
      pomoPhase,
    ]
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
        setPomoRemainingSeconds((prev) => Math.max(0, prev - elapsedSec));
      }
    }, 250);

    return () => window.clearInterval(id);
  }, [pomoRunning]);

  // Pomodoro phase transition & Auto-Loop handler
  useEffect(() => {
    if (!pomoRunning || pomoRemainingSeconds > 0) return;

    const cur = settingsRef.current;
    triggerCompletionAlert(cur.soundAlertEnabled, cur.vibrationAlertEnabled, cur.alarmSound);

    if (pomoPhase === PomodoroPhase.FOCUS) {
      setPomoCompletedCount((c) => c + 1);
      if (cur.pomodoroBreakEnabled) {
        setPomoPhase(PomodoroPhase.BREAK);
        setPomoRemainingSeconds(cur.pomodoroBreakMinutes * 60);
      } else {
        setPomoPhase(PomodoroPhase.FOCUS);
        setPomoRemainingSeconds(cur.pomodoroFocusMinutes * 60);
      }
    } else {
      setPomoPhase(PomodoroPhase.FOCUS);
      setPomoRemainingSeconds(cur.pomodoroFocusMinutes * 60);
    }

    setPomoRunning(cur.pomodoroAutoLoop);
  }, [pomoRunning, pomoRemainingSeconds, pomoPhase]);

  // Stopwatch ticker (100ms poll matching MainActivity.kt)
  useEffect(() => {
    if (!swRunning) return;
    swStartElapsedRef.current = performance.now();
    const id = window.setInterval(() => {
      setSwDisplayMs(swAccumulatedRef.current + (performance.now() - swStartElapsedRef.current));
    }, 100);
    return () => window.clearInterval(id);
  }, [swRunning]);

  // Mode pager (CLOCK centered at index 1 between POMODORO and STOPWATCH)
  const [currentModeIndex, setCurrentModeIndex] = useState(1);
  const [showModeBar, setShowModeBar] = useState(true);
  const [interactionNonce, setInteractionNonce] = useState(0);
  const [showCornerControls, setShowCornerControls] = useState(false);
  const [cornerInteractionNonce, setCornerInteractionNonce] = useState(0);
  const [showTimerSettingsSheet, setShowTimerSettingsSheet] = useState(false);
  const [showSettingsSheet, setShowSettingsSheet] = useState(false);
  const [showReminderSheet, setShowReminderSheet] = useState(false);

  // Scheduled reminders state + trigger loop
  const [reminders, setReminders] = useState<ReminderItem[]>(() => loadReminders());
  const [ringingReminder, setRingingReminder] = useState<ReminderItem | null>(null);

  const updateReminders = useCallback((next: ReminderItem[]) => {
    const sorted = [...next].sort((a, b) => a.triggerAtMs - b.triggerAtMs);
    setReminders(sorted);
    saveReminders(sorted);
    const iosBridge = (
      window as Window & {
        webkit?: { messageHandlers?: { iosBridge?: { postMessage: (msg: unknown) => void } } };
      }
    ).webkit?.messageHandlers?.iosBridge;
    iosBridge?.postMessage({ action: 'syncReminders', reminders: sorted });
  }, []);

  const handleAddReminder = useCallback(
    (title: string, triggerAtMs: number) => {
      const item: ReminderItem = {
        id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
        title,
        triggerAtMs,
        enabled: true,
        createdAtMs: Date.now(),
      };
      updateReminders([...reminders, item]);
    },
    [reminders, updateReminders]
  );

  const handleToggleReminder = useCallback(
    (id: string) => {
      updateReminders(
        reminders.map((r) => (r.id === id ? { ...r, enabled: !r.enabled } : r))
      );
    },
    [reminders, updateReminders]
  );

  const handleDeleteReminder = useCallback(
    (id: string) => {
      updateReminders(reminders.filter((r) => r.id !== id));
    },
    [reminders, updateReminders]
  );

  const handleSnoozeReminder = useCallback(
    (id: string) => {
      const nextTime = Date.now() + 10 * 60 * 1000;
      updateReminders(
        reminders.map((r) => (r.id === id ? { ...r, triggerAtMs: nextTime, enabled: true } : r))
      );
      setRingingReminder(null);
    },
    [reminders, updateReminders]
  );

  useEffect(() => {
    const hasEnabled = reminders.some((r) => r.enabled);
    if (!hasEnabled) return;

    const checkDue = () => {
      const now = Date.now();
      const due = reminders.find((r) => r.enabled && r.triggerAtMs <= now);
      if (due) {
        const cur = settingsRef.current;
        updateReminders(
          reminders.map((r) => (r.id === due.id ? { ...r, enabled: false } : r))
        );
        setRingingReminder(due);
        triggerCompletionAlert(
          cur.soundAlertEnabled,
          cur.vibrationAlertEnabled,
          cur.alarmSound
        );
      }
    };

    checkDue();
    const id = window.setInterval(checkDue, 1000);
    return () => window.clearInterval(id);
  }, [reminders, updateReminders]);

  // Soft hourly chime on top of the hour in Clock mode
  const lastChimedHourRef = useRef<number>(new Date().getHours());
  useEffect(() => {
    if (!settings.hourlyChimeEnabled || currentModeIndex !== 1) return;
    const id = window.setInterval(() => {
      const now = new Date();
      const hour = now.getHours();
      const minute = now.getMinutes();
      if (minute === 0 && hour !== lastChimedHourRef.current) {
        lastChimedHourRef.current = hour;
        playHourlyChime();
      } else if (minute !== 0) {
        lastChimedHourRef.current = hour;
      }
    }, 1000);
    return () => window.clearInterval(id);
  }, [settings.hourlyChimeEnabled, currentModeIndex]);

  const wakeModeBar = useCallback(() => {
    setInteractionNonce((n) => n + 1);
  }, []);

  const wakeCornerControls = useCallback(() => {
    setCornerInteractionNonce((n) => n + 1);
  }, []);

  useEffect(() => {
    setShowModeBar(true);
    const id = window.setTimeout(() => {
      setShowModeBar(false);
    }, 2800);
    return () => window.clearTimeout(id);
  }, [interactionNonce, currentModeIndex]);

  useEffect(() => {
    if (cornerInteractionNonce === 0) return;
    setShowCornerControls(true);
    const id = window.setTimeout(() => {
      setShowCornerControls(false);
    }, 3000);
    return () => window.clearTimeout(id);
  }, [cornerInteractionNonce]);

  // Keyboard navigation (ArrowLeft / ArrowRight for modes)
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (showTimerSettingsSheet || showSettingsSheet || showReminderSheet || ringingReminder) {
        return;
      }
      if (e.key === 'ArrowRight') {
        setCurrentModeIndex((i) => Math.min(APP_MODES.length - 1, i + 1));
      } else if (e.key === 'ArrowLeft') {
        setCurrentModeIndex((i) => Math.max(0, i - 1));
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [showTimerSettingsSheet, showSettingsSheet, showReminderSheet, ringingReminder]);

  // Timer Play/Pause helpers (shared between buttons and double-tap gesture)
  const togglePomodoroPlayPause = useCallback(() => {
    setPomoRunning((prevRunning) => {
      if (!prevRunning && pomoRemainingSeconds <= 0) {
        setPomoRemainingSeconds(
          pomoPhase === PomodoroPhase.FOCUS
            ? settingsRef.current.pomodoroFocusMinutes * 60
            : settingsRef.current.pomodoroBreakMinutes * 60
        );
      }
      return !prevRunning;
    });
  }, [pomoPhase, pomoRemainingSeconds]);

  const toggleStopwatchPlayPause = useCallback(() => {
    setSwRunning((prevRunning) => {
      if (prevRunning) {
        swAccumulatedRef.current += performance.now() - swStartElapsedRef.current;
        setSwDisplayMs(swAccumulatedRef.current);
        return false;
      } else {
        swStartElapsedRef.current = performance.now();
        return true;
      }
    });
  }, []);

  // Gesture HUD (brightness slider toast / double-tap pause toast)
  const [gestureHud, setGestureHud] = useState<GestureHudState>(null);
  const hudTimerRef = useRef<number | null>(null);
  const showGestureHud = useCallback((state: GestureHudState, durationMs = 1400) => {
    setGestureHud(state);
    if (hudTimerRef.current !== null) {
      window.clearTimeout(hudTimerRef.current);
    }
    hudTimerRef.current = window.setTimeout(() => {
      setGestureHud(null);
      hudTimerRef.current = null;
    }, durationMs);
  }, []);

  useEffect(() => {
    return () => {
      if (hudTimerRef.current !== null) {
        window.clearTimeout(hudTimerRef.current);
      }
    };
  }, []);

  // Touch / Mouse horizontal mode swipe + vertical brightness swipe + double-tap pause + long-press (600ms)
  const [liveBrightness, setLiveBrightness] = useState<number>(settings.brightnessLevel);
  useEffect(() => {
    setLiveBrightness(settings.brightnessLevel);
  }, [settings.brightnessLevel]);

  const pointerStartRef = useRef<{
    x: number;
    y: number;
    time: number;
    axis: 'none' | 'horizontal' | 'vertical';
    startBrightness: number;
    latestBrightness: number;
  } | null>(null);
  const lastTapRef = useRef<{ time: number; x: number; y: number } | null>(null);
  const longPressTimerRef = useRef<number | null>(null);
  const longPressFiredRef = useRef(false);

  const clearLongPress = () => {
    if (longPressTimerRef.current !== null) {
      window.clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (showTimerSettingsSheet || showSettingsSheet) return;
    if ((e.target as HTMLElement).closest('button, nav, input')) return;

    pointerStartRef.current = {
      x: e.clientX,
      y: e.clientY,
      time: performance.now(),
      axis: 'none',
      startBrightness: liveBrightness,
      latestBrightness: liveBrightness,
    };
    longPressFiredRef.current = false;

    clearLongPress();
    longPressTimerRef.current = window.setTimeout(() => {
      longPressFiredRef.current = true;
      setShowSettingsSheet(true);
    }, 600);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    const start = pointerStartRef.current;
    if (!start) return;
    const dx = e.clientX - start.x;
    const dy = e.clientY - start.y;

    if (Math.abs(dx) > 12 || Math.abs(dy) > 12) {
      clearLongPress();
    }

    if (start.axis === 'none' && (Math.abs(dx) > 14 || Math.abs(dy) > 14)) {
      if (Math.abs(dx) > Math.abs(dy) * 1.15) {
        start.axis = 'horizontal';
      } else if (Math.abs(dy) > Math.abs(dx) * 1.15 && settings.swipeBrightnessEnabled) {
        start.axis = 'vertical';
      }
    }

    if (start.axis === 'vertical' && settings.swipeBrightnessEnabled) {
      const next = Math.min(1, Math.max(0.15, start.startBrightness - dy / 260));
      start.latestBrightness = next;
      setLiveBrightness(next);
      showGestureHud({ type: 'brightness', value: next }, 1400);
    }
  };

  const handlePointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    clearLongPress();
    const start = pointerStartRef.current;
    if (!start) return;
    const dx = e.clientX - start.x;
    const dy = e.clientY - start.y;
    pointerStartRef.current = null;

    if (longPressFiredRef.current) return;

    if (start.axis === 'vertical' && settings.swipeBrightnessEnabled) {
      const rounded = Math.round(start.latestBrightness * 100) / 100;
      if (Math.abs(rounded - settings.brightnessLevel) >= 0.01) {
        updateSettings({ ...settings, brightnessLevel: rounded });
      }
      return;
    }

    if (Math.abs(dx) > 54 && Math.abs(dx) > Math.abs(dy) * 1.2) {
      if (dx < 0) {
        setCurrentModeIndex((i) => Math.min(APP_MODES.length - 1, i + 1));
      } else {
        setCurrentModeIndex((i) => Math.max(0, i - 1));
      }
      wakeModeBar();
      lastTapRef.current = null;
    } else if (Math.abs(dx) < 16 && Math.abs(dy) < 16) {
      const now = performance.now();
      const prev = lastTapRef.current;
      const isDoubleTap =
        prev !== null &&
        now - prev.time < 300 &&
        Math.abs(e.clientX - prev.x) < 40 &&
        Math.abs(e.clientY - prev.y) < 40;

      if (isDoubleTap && settings.doubleTapPauseEnabled && currentModeIndex !== 1) {
        lastTapRef.current = null;
        if (currentModeIndex === 0) {
          const nextRunning = !pomoRunning;
          togglePomodoroPlayPause();
          showGestureHud({ type: 'timer', running: nextRunning }, 950);
        } else if (currentModeIndex === 2) {
          const nextRunning = !swRunning;
          toggleStopwatchPlayPause();
          showGestureHud({ type: 'timer', running: nextRunning }, 950);
        }
      } else {
        lastTapRef.current = { time: now, x: e.clientX, y: e.clientY };
        wakeModeBar();
        wakeCornerControls();
      }
    }
  };

  const handlePointerCancel = () => {
    clearLongPress();
    pointerStartRef.current = null;
  };

  const nightDimOpacity = settings.swipeBrightnessEnabled
    ? Math.max(0, Math.min(0.84, (1 - liveBrightness) * 0.84))
    : 0;

  const atmosphere = resolveClockThemeAtmosphere(
    settings.clockTheme,
    settings.backgroundColorHex
  );

  return (
    <>
    <main
      className="relative w-full h-full overflow-hidden transition-all duration-300 select-none touch-none"
      style={{ background: atmosphere.canvasBackground }}
      onPointerDown={handlePointerDown}
      onPointerMove={handlePointerMove}
      onPointerUp={handlePointerUp}
      onPointerCancel={handlePointerCancel}
      onContextMenu={(e) => {
        e.preventDefault();
        setShowSettingsSheet(true);
      }}
    >
      {/* Retro Vintage subtle vertical walnut wood-grain texture */}
      {atmosphere.isWoodGrain && (
        <div
          className="fixed inset-0 pointer-events-none opacity-25"
          style={{
            backgroundImage:
              'repeating-linear-gradient(90deg, rgba(16,8,3,0.45) 0px, rgba(16,8,3,0.45) 2px, transparent 2px, transparent 13px, rgba(96,60,34,0.22) 13px, rgba(96,60,34,0.22) 16px, transparent 16px, transparent 34px)',
          }}
        />
      )}

      {/* Ambient radial glow for Cyberpunk Neon & Retro Vintage */}
      {atmosphere.showCenterGlow && (
        <div
          className="fixed inset-0 pointer-events-none"
          style={{ background: atmosphere.centerGlowCss }}
        />
      )}

      {/* 3-Page Horizontal Swipe Track: POMODORO | CLOCK | STOPWATCH (with OLED burn-in drift) */}
      <div
        className="relative z-10 flex w-full h-full transition-transform duration-500 ease-[cubic-bezier(0.22,1,0.36,1)]"
        style={{
          transform: `translate3d(calc(-${currentModeIndex * 100}% + ${burnInX}px), ${burnInY}px, 0)`,
        }}
      >
        <div className="w-full h-full shrink-0">
          <PomodoroScreen
            remainingSeconds={pomoRemainingSeconds}
            phase={pomoPhase}
            completedCount={pomoCompletedCount}
            isRunning={pomoRunning}
            settings={settings}
            atmosphere={atmosphere}
            isLandscape={isLandscape}
            isActive={currentModeIndex === 0}
            viewport={viewport}
            onOpenSettings={() => setShowTimerSettingsSheet(true)}
            onReset={() => {
              setPomoRunning(false);
              setPomoPhase(PomodoroPhase.FOCUS);
              setPomoCompletedCount(0);
              setPomoRemainingSeconds(settings.pomodoroFocusMinutes * 60);
            }}
            onTogglePlayPause={togglePomodoroPlayPause}
          />
        </div>

        <div className="w-full h-full shrink-0">
          <ClockScreen
            hourText={clock.hourText}
            minuteText={clock.minuteText}
            secondText={clock.secondText}
            amPmText={clock.amPmText}
            dateText={clock.dateText}
            settings={settings}
            atmosphere={atmosphere}
            isLandscape={isLandscape}
            isActive={currentModeIndex === 1}
            viewport={viewport}
          />
        </div>

        <div className="w-full h-full shrink-0">
          <StopwatchScreen
            elapsedMillis={swDisplayMs}
            isRunning={swRunning}
            settings={settings}
            atmosphere={atmosphere}
            isLandscape={isLandscape}
            isActive={currentModeIndex === 2}
            viewport={viewport}
            onOpenSettings={() => setShowTimerSettingsSheet(true)}
            onReset={() => {
              setSwRunning(false);
              swAccumulatedRef.current = 0;
              setSwDisplayMs(0);
            }}
            onTogglePlayPause={toggleStopwatchPlayPause}
          />
        </div>
      </div>

      {/* Night Dimming Overlay controlled by vertical swipe */}
      {nightDimOpacity > 0.01 && (
        <div
          className="fixed inset-0 z-25 pointer-events-none bg-black transition-opacity duration-75"
          style={{ opacity: nightDimOpacity }}
        />
      )}

      {/* Subtle Battery & Charging Status in Top-Right */}
      <BatteryStatusBadge
        visible={settings.showBattery && (isLandscape || !showModeBar)}
        levelPercent={batteryInfo?.levelPercent ?? null}
        isCharging={batteryInfo?.charging ?? false}
        digitColor={atmosphere.metaTextColor}
        isLandscape={isLandscape}
        isLightCanvas={atmosphere.isLightCanvas}
      />

      {/* Discreet Reminder & Settings Buttons in Bottom-Right Corner (auto-hide when idle) */}
      <SubtleReminderButton
        visible={settings.showFloatingColorButton && showCornerControls}
        isLandscape={isLandscape}
        hasActiveReminder={reminders.some((r) => r.enabled && r.triggerAtMs > Date.now())}
        onClick={() => {
          wakeCornerControls();
          setShowReminderSheet(true);
        }}
        atmosphere={atmosphere}
      />
      <SubtleSettingsButton
        visible={settings.showFloatingColorButton && showCornerControls}
        isLandscape={isLandscape}
        onClick={() => {
          wakeCornerControls();
          setShowSettingsSheet(true);
        }}
        atmosphere={atmosphere}
      />

      {/* Auto-Hiding Mode Navigation Bar */}
      <ModeNavigationBar
        visible={showModeBar}
        isLandscape={isLandscape}
        currentModeIndex={currentModeIndex}
        atmosphere={atmosphere}
        onSelectMode={(index) => {
          setCurrentModeIndex(index);
          wakeModeBar();
        }}
      />

      {/* Gesture Feedback Toast (Brightness % or Pause/Resume) */}
      <GestureFeedbackHud state={gestureHud} />
    </main>

      {/* Bottom Sheets & Modals (outside touch-none <main> so native horizontal/vertical touch gestures work) */}
      {showTimerSettingsSheet && (
        <TimerSettingsSheet
          settings={settings}
          onUpdateSettings={updateSettings}
          onDismiss={() => setShowTimerSettingsSheet(false)}
        />
      )}

      {showSettingsSheet && (
        <SettingsSheet
          settings={settings}
          onUpdateSettings={updateSettings}
          onDismiss={() => setShowSettingsSheet(false)}
        />
      )}

      {showReminderSheet && (
        <ReminderSheet
          reminders={reminders}
          is24Hour={settings.is24Hour}
          onAddReminder={handleAddReminder}
          onToggleReminder={handleToggleReminder}
          onDeleteReminder={handleDeleteReminder}
          onDismiss={() => setShowReminderSheet(false)}
        />
      )}

      <ReminderAlertOverlay
        reminder={ringingReminder}
        is24Hour={settings.is24Hour}
        onSnooze={handleSnoozeReminder}
        onDismiss={() => setRingingReminder(null)}
      />
    </>
  );
}
