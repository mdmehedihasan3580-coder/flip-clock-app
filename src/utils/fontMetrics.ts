import { useEffect, useState } from 'react';
import { ClockFontMeta } from '../types/clock';

export interface OpticalShift {
  xEm: number;
  yEm: number;
}

let measureCtx: CanvasRenderingContext2D | null = null;

function getMeasureContext(): CanvasRenderingContext2D | null {
  if (typeof document === 'undefined') return null;
  if (!measureCtx) {
    const canvas = document.createElement('canvas');
    measureCtx = canvas.getContext('2d');
  }
  return measureCtx;
}

/**
 * Measures the exact vertical ink midpoint of numerals inside a 1em CSS box.
 * Uses CSS box model: card center is at -(A - D)/2 from baseline; ink center is at -(a - d)/2.
 * Returns normalized offsets in `em` units so shifting by (xEm, yEm) centers ink 50/50.
 */
export function measureFontOpticalShift(font: ClockFontMeta): OpticalShift {
  const ctx = getMeasureContext();
  if (!ctx) {
    return { xEm: font.fallbackOffsetXEm, yEm: font.fallbackOffsetYEm };
  }

  const size = 100;
  ctx.font = `${font.fontStyle} 700 ${size}px ${font.fontFamily}`;
  ctx.textBaseline = 'alphabetic';
  ctx.textAlign = 'center';

  const digitMetrics = ctx.measureText('02345689');

  const fontAscent = digitMetrics.fontBoundingBoxAscent;
  const fontDescent = digitMetrics.fontBoundingBoxDescent;
  const inkAscent = digitMetrics.actualBoundingBoxAscent;
  const inkDescent = digitMetrics.actualBoundingBoxDescent;

  let yEm = font.fallbackOffsetYEm;
  if (
    typeof fontAscent === 'number' &&
    typeof fontDescent === 'number' &&
    typeof inkAscent === 'number' &&
    typeof inkDescent === 'number' &&
    fontAscent + fontDescent > 0
  ) {
    const yCard = -((fontAscent - fontDescent) / 2);
    const yInk = -((inkAscent - inkDescent) / 2);
    yEm = Math.max(-0.18, Math.min(0.18, (yCard - yInk) / size));
  }

  return {
    xEm: font.fallbackOffsetXEm,
    yEm,
  };
}

export function useFontsLoadedVersion(): number {
  const [version, setVersion] = useState(0);

  useEffect(() => {
    if (typeof document === 'undefined' || !('fonts' in document)) return;
    let active = true;
    document.fonts.ready.then(() => {
      if (active) setVersion((v) => v + 1);
    });
    const onLoadingDone = () => {
      if (active) setVersion((v) => v + 1);
    };
    document.fonts.addEventListener?.('loadingdone', onLoadingDone);
    return () => {
      active = false;
      document.fonts.removeEventListener?.('loadingdone', onLoadingDone);
    };
  }, []);

  return version;
}
