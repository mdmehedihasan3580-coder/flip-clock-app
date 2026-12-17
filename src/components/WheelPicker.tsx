import React, { useCallback, useEffect, useRef, useState } from 'react';

interface WheelColumnProps {
  items: string[];
  selectedIndex: number;
  onChange: (index: number) => void;
  loop?: boolean;
  label?: string;
  className?: string;
  itemHeight?: number;
}

const VISIBLE_ROWS = 5;

export const WheelColumn: React.FC<WheelColumnProps> = ({
  items,
  selectedIndex,
  onChange,
  loop = true,
  label,
  className = '',
  itemHeight = 44,
}) => {
  const count = items.length;
  const containerRef = useRef<HTMLDivElement | null>(null);

  const normalize = useCallback(
    (idx: number): number => {
      if (count <= 0) return 0;
      if (loop) {
        return ((idx % count) + count) % count;
      }
      return Math.max(0, Math.min(count - 1, idx));
    },
    [count, loop]
  );

  const posRef = useRef<number>(selectedIndex);
  const targetRef = useRef<number>(selectedIndex);
  const velRef = useRef<number>(0);
  const draggingRef = useRef<boolean>(false);
  const dragStartYRef = useRef<number>(0);
  const dragStartPosRef = useRef<number>(0);
  const dragMovedRef = useRef<boolean>(false);
  const lastPointerRef = useRef<{ y: number; t: number }>({ y: 0, t: 0 });
  const rafRef = useRef<number | null>(null);
  const lastFrameRef = useRef<number>(0);
  const wheelSnapTimerRef = useRef<number | null>(null);
  const wheelBurstRef = useRef<{ lastTime: number; accum: number }>({ lastTime: 0, accum: 0 });
  const lastEmittedRef = useRef<number>(selectedIndex);
  const onChangeRef = useRef(onChange);
  onChangeRef.current = onChange;

  const [renderPos, setRenderPos] = useState<number>(selectedIndex);

  const clampTarget = useCallback(
    (val: number): number => {
      if (loop || count <= 0) return val;
      return Math.max(0, Math.min(count - 1, val));
    },
    [loop, count]
  );

  const emitIfChanged = useCallback(
    (pos: number) => {
      const idx = normalize(Math.round(pos));
      if (idx !== lastEmittedRef.current) {
        lastEmittedRef.current = idx;
        onChangeRef.current(idx);
      }
    },
    [normalize]
  );

  const startLoop = useCallback(() => {
    if (rafRef.current !== null) return;
    lastFrameRef.current = performance.now();

    const step = (now: number) => {
      const dt = Math.min(0.05, Math.max(0.001, (now - lastFrameRef.current) / 1000));
      lastFrameRef.current = now;

      if (draggingRef.current) {
        setRenderPos(posRef.current);
        rafRef.current = requestAnimationFrame(step);
        return;
      }

      if (Math.abs(velRef.current) > 0.35) {
        const nextPos = posRef.current + velRef.current * dt;
        const clamped = clampTarget(nextPos);
        posRef.current = clamped;
        targetRef.current = clamped;
        if (!loop && clamped !== nextPos) {
          velRef.current = 0;
        } else {
          velRef.current *= Math.pow(0.025, dt);
        }
        emitIfChanged(posRef.current);

        if (Math.abs(velRef.current) <= 0.35) {
          velRef.current = 0;
          targetRef.current = clampTarget(Math.round(posRef.current));
        }
        setRenderPos(posRef.current);
        rafRef.current = requestAnimationFrame(step);
        return;
      }

      const diff = targetRef.current - posRef.current;
      if (Math.abs(diff) > 0.003) {
        posRef.current += diff * Math.min(1, dt * 18);
        emitIfChanged(posRef.current);
        setRenderPos(posRef.current);
        rafRef.current = requestAnimationFrame(step);
      } else {
        posRef.current = targetRef.current;
        emitIfChanged(posRef.current);
        setRenderPos(posRef.current);
        rafRef.current = null;
      }
    };

    rafRef.current = requestAnimationFrame(step);
  }, [clampTarget, emitIfChanged, loop]);

  useEffect(() => {
    return () => {
      if (rafRef.current !== null) cancelAnimationFrame(rafRef.current);
      if (wheelSnapTimerRef.current !== null) window.clearTimeout(wheelSnapTimerRef.current);
    };
  }, []);

  // Sync external changes (e.g. manual typing) smoothly without fighting active drag/wheel
  useEffect(() => {
    if (count <= 0) return;
    const currentNorm = normalize(Math.round(targetRef.current));
    if (currentNorm === selectedIndex && lastEmittedRef.current === selectedIndex) return;
    lastEmittedRef.current = selectedIndex;

    if (draggingRef.current) return;

    if (loop) {
      const base = Math.round(posRef.current);
      const baseNorm = normalize(base);
      let delta = selectedIndex - baseNorm;
      if (delta > count / 2) delta -= count;
      if (delta < -count / 2) delta += count;
      targetRef.current = base + delta;
    } else {
      targetRef.current = clampTarget(selectedIndex);
    }
    velRef.current = 0;
    startLoop();
  }, [selectedIndex, count, loop, normalize, clampTarget, startLoop]);

  // Native non-passive wheel listener for silky PC desktop scrolling (precision + fast spin momentum)
  useEffect(() => {
    const el = containerRef.current;
    if (!el || count <= 0) return;

    const handleWheel = (e: WheelEvent) => {
      e.preventDefault();
      e.stopPropagation();

      let dy = e.deltaY;
      if (e.deltaMode === 1) dy *= 32;
      else if (e.deltaMode === 2) dy *= 160;
      if (Math.abs(dy) < 0.5) return;

      const now = performance.now();
      const dtMs = now - wheelBurstRef.current.lastTime;
      wheelBurstRef.current.lastTime = now;

      if (dtMs > 180) {
        wheelBurstRef.current.accum = 0;
      }

      // Deliberate single mouse-wheel click (~100-120px) moves 1 item;
      // rapid spinning accumulates momentum and advances smoothly at high speed.
      const isMouseNotch = Math.abs(dy) >= 60 && dtMs > 90;
      if (isMouseNotch) {
        targetRef.current = clampTarget(Math.round(targetRef.current) + Math.sign(dy));
        velRef.current = 0;
      } else {
        const speedBoost = dtMs < 45 ? 1.55 : dtMs < 95 ? 1.2 : 1.0;
        const deltaItems = (dy / 46) * speedBoost;
        targetRef.current = clampTarget(targetRef.current + deltaItems);
        velRef.current = 0;
      }

      emitIfChanged(targetRef.current);
      startLoop();

      if (wheelSnapTimerRef.current !== null) {
        window.clearTimeout(wheelSnapTimerRef.current);
      }
      wheelSnapTimerRef.current = window.setTimeout(() => {
        targetRef.current = clampTarget(Math.round(targetRef.current));
        startLoop();
      }, 90);
    };

    el.addEventListener('wheel', handleWheel, { passive: false });
    return () => el.removeEventListener('wheel', handleWheel);
  }, [count, clampTarget, emitIfChanged, startLoop]);

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (count <= 0) return;
    e.currentTarget.setPointerCapture(e.pointerId);
    draggingRef.current = true;
    dragMovedRef.current = false;
    dragStartYRef.current = e.clientY;
    dragStartPosRef.current = posRef.current;
    velRef.current = 0;
    lastPointerRef.current = { y: e.clientY, t: performance.now() };
    startLoop();
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!draggingRef.current) return;
    const dy = e.clientY - dragStartYRef.current;
    if (Math.abs(dy) > 4) {
      dragMovedRef.current = true;
    }
    const nextPos = clampTarget(dragStartPosRef.current - dy / itemHeight);
    const now = performance.now();
    const dt = (now - lastPointerRef.current.t) / 1000;
    if (dt > 0.004) {
      const instVel = -((e.clientY - lastPointerRef.current.y) / itemHeight) / dt;
      velRef.current = velRef.current * 0.45 + Math.max(-28, Math.min(28, instVel)) * 0.55;
      lastPointerRef.current = { y: e.clientY, t: now };
    }
    posRef.current = nextPos;
    targetRef.current = nextPos;
    emitIfChanged(nextPos);
    setRenderPos(nextPos);
  };

  const finishDrag = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!draggingRef.current) return;
    draggingRef.current = false;
    if (e.currentTarget.hasPointerCapture(e.pointerId)) {
      e.currentTarget.releasePointerCapture(e.pointerId);
    }

    if (!dragMovedRef.current) {
      const rect = e.currentTarget.getBoundingClientRect();
      const relY = e.clientY - (rect.top + rect.height / 2);
      const clickedOffset = Math.round(relY / itemHeight);
      if (clickedOffset !== 0) {
        velRef.current = 0;
        targetRef.current = clampTarget(Math.round(posRef.current) + clickedOffset);
      } else {
        targetRef.current = clampTarget(Math.round(posRef.current));
      }
    } else if (Math.abs(velRef.current) < 1.2) {
      velRef.current = 0;
      targetRef.current = clampTarget(Math.round(posRef.current));
    }

    startLoop();
  };

  const totalHeight = itemHeight * VISIBLE_ROWS;
  const centerIndex = Math.round(renderPos);
  const visibleSlots: { slotPos: number; labelText: string }[] = [];

  for (let offset = -3; offset <= 3; offset++) {
    const slotPos = centerIndex + offset;
    if (!loop && (slotPos < 0 || slotPos >= count)) continue;
    const itemIdx = normalize(slotPos);
    visibleSlots.push({
      slotPos,
      labelText: items[itemIdx] ?? '',
    });
  }

  return (
    <div className={`flex flex-col items-center select-none ${className}`}>
      {label && (
        <span className="text-[10px] font-semibold tracking-[0.12em] uppercase text-[#6E6E73] mb-1">
          {label}
        </span>
      )}
      <div
        ref={containerRef}
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={finishDrag}
        onPointerCancel={finishDrag}
        style={{ height: `${totalHeight}px` }}
        className="relative w-full overflow-hidden touch-none cursor-grab active:cursor-grabbing"
      >
        {visibleSlots.map(({ slotPos, labelText }) => {
          const offsetFromCenter = slotPos - renderPos;
          const dist = Math.abs(offsetFromCenter);
          const yPx = offsetFromCenter * itemHeight;
          const scale = Math.max(0.56, 1 - dist * 0.21);
          const opacity = Math.max(0, 1 - Math.pow(dist / 2.65, 1.35));
          const isCenter = dist < 0.45;
          const isNear = dist < 1.45;

          return (
            <div
              key={slotPos}
              style={{
                height: `${itemHeight}px`,
                top: '50%',
                marginTop: `${-itemHeight / 2}px`,
                transform: `translate3d(0, ${yPx.toFixed(2)}px, 0) scale(${scale.toFixed(3)})`,
                opacity: Number(opacity.toFixed(3)),
                color: isCenter ? '#FFFFFF' : isNear ? '#8E8E93' : '#4A4A50',
                fontWeight: isCenter ? 500 : 400,
              }}
              className="absolute inset-x-0 flex items-center justify-center text-[30px] leading-none tabular-nums whitespace-nowrap pointer-events-none will-change-transform"
            >
              {labelText}
            </div>
          );
        })}

        {/* Soft edge fades matching OLED dark drum */}
        <div
          className="pointer-events-none absolute inset-x-0 top-0 h-11"
          style={{
            background: 'linear-gradient(to bottom, rgba(16,16,18,0.92), rgba(16,16,18,0))',
          }}
        />
        <div
          className="pointer-events-none absolute inset-x-0 bottom-0 h-11"
          style={{
            background: 'linear-gradient(to top, rgba(16,16,18,0.92), rgba(16,16,18,0))',
          }}
        />
      </div>
    </div>
  );
};
