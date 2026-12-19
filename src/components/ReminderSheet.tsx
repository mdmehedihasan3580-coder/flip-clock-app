import React, { useEffect, useMemo, useState } from 'react';
import { AlarmClock, BellRing, Calendar, Clock, Keyboard, Trash2, X } from 'lucide-react';
import { ReminderItem } from '../types/clock';
import { WheelColumn } from './WheelPicker';

interface ReminderSheetProps {
  reminders: ReminderItem[];
  is24Hour: boolean;
  onAddReminder: (title: string, triggerAtMs: number) => void;
  onToggleReminder: (id: string) => void;
  onDeleteReminder: (id: string) => void;
  onDismiss: () => void;
}

const HOURS_24 = Array.from({ length: 24 }, (_, i) => String(i).padStart(2, '0'));
const HOURS_12 = Array.from({ length: 12 }, (_, i) => String(i + 1).padStart(2, '0'));
const SIXTY_ITEMS = Array.from({ length: 60 }, (_, i) => String(i).padStart(2, '0'));
const PERIODS = ['AM', 'PM'];

function startOfDayMs(d: Date): number {
  return new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime();
}

function formatDateInput(d: Date): string {
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

function formatTimeInput(h24: number, min: number): string {
  return `${String(h24).padStart(2, '0')}:${String(min).padStart(2, '0')}`;
}

function formatReminderTarget(triggerAtMs: number, is24Hour: boolean): string {
  const target = new Date(triggerAtMs);
  const now = new Date();
  const dayDiff = Math.round((startOfDayMs(target) - startOfDayMs(now)) / 86400000);

  const dayLabel =
    dayDiff === 0
      ? 'Today'
      : dayDiff === 1
        ? 'Tomorrow'
        : target.toLocaleDateString('en-US', {
            weekday: 'short',
            month: 'short',
            day: 'numeric',
          });

  const timeLabel = target.toLocaleTimeString('en-US', {
    hour: is24Hour ? '2-digit' : 'numeric',
    minute: '2-digit',
    hour12: !is24Hour,
  });

  return `${dayLabel}, ${timeLabel}`;
}

function formatRemaining(triggerAtMs: number, nowMs: number): string {
  const diffMs = triggerAtMs - nowMs;
  if (diffMs <= 0) return 'Due';
  if (diffMs < 60000) {
    return `in ${Math.max(1, Math.ceil(diffMs / 1000))}s`;
  }
  const totalMin = Math.ceil(diffMs / 60000);
  if (totalMin < 60) return `in ${totalMin}m`;
  const hrs = Math.floor(totalMin / 60);
  const mins = totalMin % 60;
  if (hrs < 24) return mins > 0 ? `in ${hrs}h ${mins}m` : `in ${hrs}h`;
  const days = Math.floor(hrs / 24);
  const remHrs = hrs % 24;
  return remHrs > 0 ? `in ${days}d ${remHrs}h` : `in ${days}d`;
}

export const ReminderSheet: React.FC<ReminderSheetProps> = ({
  reminders,
  is24Hour,
  onAddReminder,
  onToggleReminder,
  onDeleteReminder,
  onDismiss,
}) => {
  const [mode, setMode] = useState<'delay' | 'datetime'>('delay');
  const [pickerOpenFor, setPickerOpenFor] = useState<'delay' | 'datetime' | null>(null);
  const [nowMs, setNowMs] = useState(() => Date.now());

  useEffect(() => {
    const id = window.setInterval(() => setNowMs(Date.now()), 10000);
    return () => window.clearInterval(id);
  }, []);

  useEffect(() => {
    if (pickerOpenFor) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onDismiss();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onDismiss, pickerOpenFor]);

  return (
    <>
      <div
        className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-md"
        onClick={onDismiss}
        role="dialog"
        aria-modal="true"
        aria-label="Reminders"
      >
        <div
          className="animate-popup-in w-full max-w-[430px] max-h-[86vh] bg-[#161618]/95 text-white rounded-[28px] border border-white/12 flex flex-col overflow-hidden shadow-[0_24px_80px_rgba(0,0,0,0.8)]"
          onClick={(e) => e.stopPropagation()}
        >
          {/* Header */}
          <div className="px-5 pt-4 pb-3 flex items-center justify-between shrink-0">
            <div className="flex items-center gap-2.5">
              <span className="w-8 h-8 rounded-[10px] bg-[#00ACC1]/15 text-[#00ACC1] flex items-center justify-center">
                <AlarmClock className="w-4 h-4" />
              </span>
              <h2 className="text-[18px] font-bold text-white tracking-tight">Reminders</h2>
            </div>
            <button
              type="button"
              onClick={onDismiss}
              aria-label="Close Reminders"
              className="w-8 h-8 rounded-full bg-[#262629] flex items-center justify-center text-[#AFAFB4] hover:text-white hover:bg-[#323236] transition-colors cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          </div>

          {/* Body */}
          <div className="px-5 pb-5 overflow-y-auto apple-scroll flex-1 min-h-0 flex flex-col gap-4">
            {/* Top Mode Segmented Switch */}
            <div className="grid grid-cols-2 p-1 rounded-[14px] bg-[#222225] border border-white/8 shrink-0">
              <button
                type="button"
                onClick={() => setMode('delay')}
                className={`py-1.5 rounded-[10px] text-[12px] font-semibold flex items-center justify-center gap-1.5 cursor-pointer transition-colors ${
                  mode === 'delay' ? 'bg-[#323236] text-white' : 'text-[#8E8E93] hover:text-white'
                }`}
              >
                <Clock className="w-3.5 h-3.5" />
                After Time
              </button>
              <button
                type="button"
                onClick={() => setMode('datetime')}
                className={`py-1.5 rounded-[10px] text-[12px] font-semibold flex items-center justify-center gap-1.5 cursor-pointer transition-colors ${
                  mode === 'datetime'
                    ? 'bg-[#323236] text-white'
                    : 'text-[#8E8E93] hover:text-white'
                }`}
              >
                <Calendar className="w-3.5 h-3.5" />
                Date &amp; Time
              </button>
            </div>

            {/* Dynamic Mode Action Card with single Set Reminder button */}
            <div className="w-full rounded-2xl bg-[#202023] border border-white/8 p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3 min-w-0">
                <span className="w-10 h-10 rounded-xl bg-[#00ACC1]/15 text-[#00ACC1] flex items-center justify-center shrink-0">
                  {mode === 'delay' ? (
                    <Clock className="w-5 h-5" />
                  ) : (
                    <Calendar className="w-5 h-5" />
                  )}
                </span>
                <div className="flex flex-col min-w-0">
                  <span className="text-[14px] font-semibold text-white">
                    {mode === 'delay' ? 'After Time' : 'Date & Time'}
                  </span>
                  <span className="text-[11px] text-[#8E8E93] truncate">
                    {mode === 'delay' ? 'Scroll hours, minutes & seconds' : 'Pick date & clock time'}
                  </span>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setPickerOpenFor(mode)}
                className="px-4 py-2.5 rounded-xl bg-[#00ACC1] hover:bg-[#14BFD4] text-black text-[12px] font-bold cursor-pointer transition-colors shrink-0"
              >
                Set Reminder
              </button>
            </div>

            {/* Scheduled Reminders List */}
            <div className="flex flex-col gap-2">
              <h3 className="text-[11px] font-semibold tracking-[0.08em] uppercase text-[#8E8E93]">
                Scheduled{reminders.length > 0 ? ` (${reminders.length})` : ''}
              </h3>

              {reminders.length === 0 ? (
                <div className="w-full rounded-2xl bg-[#202023] border border-white/8 px-4 py-5 text-center text-[12px] text-[#8E8E93]">
                  No reminders scheduled
                </div>
              ) : (
                <div className="w-full rounded-2xl bg-[#202023] border border-white/8 overflow-hidden">
                  {reminders.map((item, idx) => (
                    <React.Fragment key={item.id}>
                      {idx > 0 && <div className="h-px bg-white/8 mx-3.5" />}
                      <div className="px-3.5 py-2.5 flex items-center gap-2.5">
                        <button
                          type="button"
                          onClick={() => onToggleReminder(item.id)}
                          aria-label={`Toggle ${item.title}`}
                          className={`w-8 h-8 rounded-[10px] flex items-center justify-center shrink-0 cursor-pointer transition-colors ${
                            item.enabled
                              ? 'bg-[#00ACC1]/15 text-[#00ACC1]'
                              : 'bg-white/[0.06] text-[#7C7C82]'
                          }`}
                        >
                          <BellRing className="w-4 h-4" />
                        </button>
                        <div
                          className={`flex flex-col flex-1 min-w-0 ${
                            item.enabled ? '' : 'opacity-45'
                          }`}
                        >
                          <span className="text-[13px] font-medium text-white truncate">
                            {item.title}
                          </span>
                          <span className="text-[11px] text-[#8E8E93] tabular-nums">
                            {formatReminderTarget(item.triggerAtMs, is24Hour)} ·{' '}
                            <span className="text-[#00ACC1]">
                              {formatRemaining(item.triggerAtMs, nowMs)}
                            </span>
                          </span>
                        </div>
                        <button
                          type="button"
                          onClick={() => onDeleteReminder(item.id)}
                          aria-label={`Delete ${item.title}`}
                          className="w-7 h-7 rounded-lg flex items-center justify-center text-[#8E8E93] hover:text-[#FF5252] hover:bg-white/[0.05] cursor-pointer transition-colors shrink-0"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    </React.Fragment>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>

      {pickerOpenFor && (
        <ReminderWheelModal
          initialMode={pickerOpenFor}
          is24Hour={is24Hour}
          onConfirm={(title, triggerAtMs) => {
            onAddReminder(title, triggerAtMs);
            setPickerOpenFor(null);
          }}
          onDismiss={() => setPickerOpenFor(null)}
        />
      )}
    </>
  );
};

interface ReminderWheelModalProps {
  initialMode: 'delay' | 'datetime';
  is24Hour: boolean;
  onConfirm: (title: string, triggerAtMs: number) => void;
  onDismiss: () => void;
}

const ReminderWheelModal: React.FC<ReminderWheelModalProps> = ({
  initialMode,
  is24Hour,
  onConfirm,
  onDismiss,
}) => {
  const [hours, setHours] = useState(0);
  const [minutes, setMinutes] = useState(15);
  const [seconds, setSeconds] = useState(0);

  const dateEntries = useMemo(() => {
    const base = new Date();
    const baseMid = new Date(base.getFullYear(), base.getMonth(), base.getDate());
    return Array.from({ length: 365 }, (_, i) => {
      const d = new Date(baseMid.getTime() + i * 86400000);
      const label =
        i === 0
          ? 'Today'
          : i === 1
            ? 'Tomorrow'
            : d.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
      return {
        date: d,
        iso: formatDateInput(d),
        label,
      };
    });
  }, []);

  const initialTarget = useMemo(() => new Date(Date.now() + 60 * 60 * 1000), []);
  const initialDayOffset = useMemo(() => {
    const diff = Math.round(
      (startOfDayMs(initialTarget) - startOfDayMs(new Date())) / 86400000
    );
    return Math.max(0, Math.min(364, diff));
  }, [initialTarget]);

  const [dayIdx, setDayIdx] = useState(initialDayOffset);
  const [pickedHour24, setPickedHour24] = useState(initialTarget.getHours());
  const [pickedMinute, setPickedMinute] = useState(initialTarget.getMinutes());
  const [note, setNote] = useState('');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  // Syncable text buffers for smooth typing (skip padding while actively focused)
  const [focusedField, setFocusedField] = useState<'hr' | 'min' | 'sec' | null>(null);
  const [hrText, setHrText] = useState('00');
  const [minText, setMinText] = useState('15');
  const [secText, setSecText] = useState('00');

  useEffect(() => {
    if (focusedField !== 'hr') setHrText(String(hours).padStart(2, '0'));
  }, [hours, focusedField]);
  useEffect(() => {
    if (focusedField !== 'min') setMinText(String(minutes).padStart(2, '0'));
  }, [minutes, focusedField]);
  useEffect(() => {
    if (focusedField !== 'sec') setSecText(String(seconds).padStart(2, '0'));
  }, [seconds, focusedField]);

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onDismiss();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onDismiss]);

  const delayPreviewMs = useMemo(() => {
    const totalMs = (hours * 3600 + minutes * 60 + seconds) * 1000;
    return Date.now() + totalMs;
  }, [hours, minutes, seconds]);

  const dateIso = dateEntries[dayIdx]?.iso ?? dateEntries[0].iso;
  const timeIso = formatTimeInput(pickedHour24, pickedMinute);

  const hour12Idx = ((pickedHour24 % 12) + 11) % 12; // 0..11 maps to "01".."12"
  const periodIdx = pickedHour24 >= 12 ? 1 : 0;

  const handleSave = () => {
    setErrorMsg(null);
    let triggerAtMs = 0;

    if (initialMode === 'delay') {
      const totalSecs = hours * 3600 + minutes * 60 + seconds;
      if (totalSecs <= 0) {
        setErrorMsg('Choose at least 1 second ahead.');
        return;
      }
      triggerAtMs = Date.now() + totalSecs * 1000;
    } else {
      const base = dateEntries[dayIdx]?.date ?? new Date();
      const target = new Date(
        base.getFullYear(),
        base.getMonth(),
        base.getDate(),
        pickedHour24,
        pickedMinute,
        0,
        0
      );
      triggerAtMs = target.getTime();
      if (triggerAtMs <= Date.now() + 5000) {
        setErrorMsg('Selected date & time must be in the future.');
        return;
      }
    }

    onConfirm(note.trim() || 'Reminder', triggerAtMs);
  };

  return (
    <div
      className="fixed inset-0 z-[60] flex items-center justify-center p-4 bg-black/75 backdrop-blur-md"
      onClick={onDismiss}
      role="dialog"
      aria-modal="true"
      aria-label={initialMode === 'delay' ? 'Set After Time Reminder' : 'Set Date & Time Reminder'}
    >
      <div
        className="animate-popup-in w-full max-w-[390px] bg-[#101012] text-white rounded-[28px] border border-white/12 shadow-[0_28px_90px_rgba(0,0,0,0.92)] overflow-hidden flex flex-col"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="px-5 pt-4 pb-2 flex items-center justify-between">
          <h3 className="text-[16px] font-bold text-white tracking-tight">
            {initialMode === 'delay' ? 'After Time' : 'Date & Time'}
          </h3>
          <button
            type="button"
            onClick={onDismiss}
            aria-label="Close"
            className="w-8 h-8 rounded-full bg-[#222226] flex items-center justify-center text-[#AFAFB4] hover:text-white hover:bg-[#2E2E34] transition-colors cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="px-5 pb-5 pt-1 flex flex-col gap-3.5">
          {/* Screenshot-inspired Minimal Dark Wheel Picker */}
          {initialMode === 'delay' ? (
            <div className="grid grid-cols-3 gap-2 py-1">
              <WheelColumn
                label="HRS"
                items={HOURS_24}
                selectedIndex={hours}
                onChange={(idx) => {
                  setHours(idx);
                  setErrorMsg(null);
                }}
              />
              <WheelColumn
                label="MIN"
                items={SIXTY_ITEMS}
                selectedIndex={minutes}
                onChange={(idx) => {
                  setMinutes(idx);
                  setErrorMsg(null);
                }}
              />
              <WheelColumn
                label="SEC"
                items={SIXTY_ITEMS}
                selectedIndex={seconds}
                onChange={(idx) => {
                  setSeconds(idx);
                  setErrorMsg(null);
                }}
              />
            </div>
          ) : (
            <div
              className={`grid gap-1.5 py-1 ${
                is24Hour ? 'grid-cols-[1.45fr_1fr_1fr]' : 'grid-cols-[1.35fr_0.85fr_0.85fr_0.75fr]'
              }`}
            >
              <WheelColumn
                label="DATE"
                items={dateEntries.map((d) => d.label)}
                selectedIndex={dayIdx}
                loop={false}
                onChange={(idx) => {
                  setDayIdx(idx);
                  setErrorMsg(null);
                }}
              />
              <WheelColumn
                label="HR"
                items={is24Hour ? HOURS_24 : HOURS_12}
                selectedIndex={is24Hour ? pickedHour24 : hour12Idx}
                onChange={(idx) => {
                  if (is24Hour) {
                    setPickedHour24(idx);
                  } else {
                    const hr12 = (idx + 1) % 12;
                    setPickedHour24(periodIdx === 1 ? hr12 + 12 : hr12);
                  }
                  setErrorMsg(null);
                }}
              />
              <WheelColumn
                label="MIN"
                items={SIXTY_ITEMS}
                selectedIndex={pickedMinute}
                onChange={(idx) => {
                  setPickedMinute(idx);
                  setErrorMsg(null);
                }}
              />
              {!is24Hour && (
                <WheelColumn
                  label="AM/PM"
                  items={PERIODS}
                  selectedIndex={periodIdx}
                  loop={false}
                  onChange={(idx) => {
                    const h12 = pickedHour24 % 12;
                    setPickedHour24(idx === 1 ? h12 + 12 : h12);
                    setErrorMsg(null);
                  }}
                />
              )}
            </div>
          )}

          {/* Direct Type Option synced live with wheel */}
          <div className="rounded-2xl bg-[#1A1A1E] border border-white/8 p-3 flex flex-col gap-2.5">
            {initialMode === 'delay' ? (
              <div className="flex items-center justify-between gap-2">
                <span className="inline-flex items-center gap-1.5 text-[11px] font-medium text-[#8E8E93]">
                  <Keyboard className="w-3.5 h-3.5 text-[#00ACC1]" />
                  Type
                </span>
                <div className="flex items-center gap-1.5">
                  <input
                    type="text"
                    inputMode="numeric"
                    maxLength={2}
                    aria-label="Hours"
                    value={hrText}
                    onFocus={(e) => {
                      setFocusedField('hr');
                      e.currentTarget.select();
                    }}
                    onChange={(e) => {
                      const raw = e.target.value.replace(/\D/g, '').slice(0, 2);
                      setHrText(raw);
                      if (raw !== '') {
                        setHours(Math.min(23, Math.max(0, Number(raw))));
                        setErrorMsg(null);
                      }
                    }}
                    onBlur={() => {
                      setFocusedField(null);
                      setHrText(String(hours).padStart(2, '0'));
                    }}
                    className="w-11 py-1 rounded-lg bg-[#26262B] border border-white/10 text-center text-[13px] font-semibold tabular-nums text-white focus:outline-none focus:border-[#00ACC1]"
                  />
                  <span className="text-[#6E6E73] font-bold">:</span>
                  <input
                    type="text"
                    inputMode="numeric"
                    maxLength={2}
                    aria-label="Minutes"
                    value={minText}
                    onFocus={(e) => {
                      setFocusedField('min');
                      e.currentTarget.select();
                    }}
                    onChange={(e) => {
                      const raw = e.target.value.replace(/\D/g, '').slice(0, 2);
                      setMinText(raw);
                      if (raw !== '') {
                        setMinutes(Math.min(59, Math.max(0, Number(raw))));
                        setErrorMsg(null);
                      }
                    }}
                    onBlur={() => {
                      setFocusedField(null);
                      setMinText(String(minutes).padStart(2, '0'));
                    }}
                    className="w-11 py-1 rounded-lg bg-[#26262B] border border-white/10 text-center text-[13px] font-semibold tabular-nums text-white focus:outline-none focus:border-[#00ACC1]"
                  />
                  <span className="text-[#6E6E73] font-bold">:</span>
                  <input
                    type="text"
                    inputMode="numeric"
                    maxLength={2}
                    aria-label="Seconds"
                    value={secText}
                    onFocus={(e) => {
                      setFocusedField('sec');
                      e.currentTarget.select();
                    }}
                    onChange={(e) => {
                      const raw = e.target.value.replace(/\D/g, '').slice(0, 2);
                      setSecText(raw);
                      if (raw !== '') {
                        setSeconds(Math.min(59, Math.max(0, Number(raw))));
                        setErrorMsg(null);
                      }
                    }}
                    onBlur={() => {
                      setFocusedField(null);
                      setSecText(String(seconds).padStart(2, '0'));
                    }}
                    className="w-11 py-1 rounded-lg bg-[#26262B] border border-white/10 text-center text-[13px] font-semibold tabular-nums text-white focus:outline-none focus:border-[#00ACC1]"
                  />
                </div>
              </div>
            ) : (
              <div className="grid grid-cols-2 gap-2">
                <input
                  type="date"
                  aria-label="Date"
                  value={dateIso}
                  min={dateEntries[0].iso}
                  max={dateEntries[dateEntries.length - 1].iso}
                  onChange={(e) => {
                    const idx = dateEntries.findIndex((d) => d.iso === e.target.value);
                    if (idx >= 0) {
                      setDayIdx(idx);
                      setErrorMsg(null);
                    }
                  }}
                  className="w-full px-2.5 py-1.5 rounded-xl bg-[#26262B] border border-white/10 text-[12px] font-medium text-white [color-scheme:dark] focus:outline-none focus:border-[#00ACC1]"
                />
                <input
                  type="time"
                  aria-label="Time"
                  value={timeIso}
                  onChange={(e) => {
                    const [hStr, mStr] = e.target.value.split(':');
                    const h = Number(hStr);
                    const m = Number(mStr);
                    if (!Number.isNaN(h) && !Number.isNaN(m)) {
                      setPickedHour24(Math.max(0, Math.min(23, h)));
                      setPickedMinute(Math.max(0, Math.min(59, m)));
                      setErrorMsg(null);
                    }
                  }}
                  className="w-full px-2.5 py-1.5 rounded-xl bg-[#26262B] border border-white/10 text-[12px] font-medium text-white [color-scheme:dark] focus:outline-none focus:border-[#00ACC1]"
                />
              </div>
            )}

            <input
              type="text"
              maxLength={48}
              value={note}
              onChange={(e) => setNote(e.target.value)}
              placeholder="Reminder note (optional)"
              className="w-full px-3 py-2 rounded-xl bg-[#26262B] border border-white/8 text-[13px] text-white placeholder-[#7C7C82] focus:outline-none focus:border-[#00ACC1]"
            />
          </div>

          {initialMode === 'delay' && hours + minutes + seconds > 0 && !errorMsg && (
            <div className="text-[11px] text-[#00ACC1] font-medium text-center">
              Rings {formatReminderTarget(delayPreviewMs, is24Hour)}
            </div>
          )}

          {errorMsg && (
            <div className="text-[11px] text-[#FF5252] text-center font-medium">{errorMsg}</div>
          )}

          <button
            type="button"
            onClick={handleSave}
            className="w-full py-2.5 rounded-2xl bg-[#00ACC1] hover:bg-[#14BFD4] text-black text-[13px] font-bold cursor-pointer transition-colors"
          >
            Set Reminder
          </button>
        </div>
      </div>
    </div>
  );
};

interface ReminderAlertOverlayProps {
  reminder: ReminderItem | null;
  is24Hour: boolean;
  onSnooze: (id: string) => void;
  onDismiss: (id: string) => void;
}

export const ReminderAlertOverlay: React.FC<ReminderAlertOverlayProps> = ({
  reminder,
  is24Hour,
  onSnooze,
  onDismiss,
}) => {
  if (!reminder) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/75 backdrop-blur-md"
      role="alertdialog"
      aria-modal="true"
      aria-label="Reminder Ringing"
      onClick={() => onDismiss(reminder.id)}
    >
      <div
        className="animate-popup-in w-full max-w-[340px] rounded-[24px] bg-[#18181B] border border-white/14 p-5 flex flex-col items-center text-center gap-3.5 shadow-[0_24px_80px_rgba(0,0,0,0.85)]"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="w-12 h-12 rounded-2xl bg-[#00ACC1]/15 text-[#00ACC1] flex items-center justify-center">
          <BellRing className="w-6 h-6" />
        </div>
        <div className="flex flex-col gap-1">
          <span className="text-[11px] font-semibold uppercase tracking-[0.12em] text-[#00ACC1]">
            Reminder
          </span>
          <h3 className="text-[18px] font-bold text-white leading-snug">{reminder.title}</h3>
          <span className="text-[12px] text-[#8E8E93] tabular-nums">
            {formatReminderTarget(reminder.triggerAtMs, is24Hour)}
          </span>
        </div>
        <div className="w-full grid grid-cols-2 gap-2.5 pt-1">
          <button
            type="button"
            onClick={() => onSnooze(reminder.id)}
            className="py-2.5 rounded-xl bg-[#28282C] hover:bg-[#323237] text-[#E5E5EA] text-[13px] font-semibold cursor-pointer transition-colors"
          >
            +10m Snooze
          </button>
          <button
            type="button"
            onClick={() => onDismiss(reminder.id)}
            className="py-2.5 rounded-xl bg-[#00ACC1] hover:bg-[#14BFD4] text-black text-[13px] font-bold cursor-pointer transition-colors"
          >
            Dismiss
          </button>
        </div>
      </div>
    </div>
  );
};
