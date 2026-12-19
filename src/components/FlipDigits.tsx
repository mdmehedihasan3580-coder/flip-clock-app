import React, { useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react';
import {
  ClockFont,
  ClockTheme,
  ClockThemeAtmosphere,
  FlipCardStyle,
  getClockFontMeta,
  getClockThemeMeta,
  hexToRgb,
  resolveEffectiveCardStyle,
} from '../types/clock';
import { measureFontOpticalShift, useFontsLoadedVersion } from '../utils/fontMetrics';

interface ThemeCardVisuals {
  isPairedCard: boolean;
  isLightSurface: boolean;
  fallbackReadableInk: string;
  topCardBg: string;
  bottomCardBg: string;
  borderColor: string | null;
  cornerRadiusMax: number;
  showSideHinges: boolean;
  hingeGradient: string;
  cardShadow: string;
  digitGlow: string;
  fontFamily: string;
  fontStyle: 'normal' | 'italic';
  letterSpacing: string;
  opticalOffsetXEm: number;
  opticalOffsetYEm: number;
}

function ensureReadableCardDigitColor(
  digitColorHex: string,
  showCardBacking: boolean,
  isLightSurface: boolean,
  fallbackInk: string
): string {
  if (!showCardBacking) return digitColorHex;
  const { r, g, b } = hexToRgb(digitColorHex);
  const max = Math.max(r, g, b) / 255;
  const min = Math.min(r, g, b) / 255;
  const saturation = max === 0 ? 0 : (max - min) / max;
  const luminance = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255;

  if (isLightSurface && luminance > 0.52 && saturation < 0.3) {
    return fallbackInk;
  }
  if (!isLightSurface && luminance < 0.18) {
    return fallbackInk;
  }
  return digitColorHex;
}

function resolveThemeVisuals(
  theme: ClockTheme,
  cardStyle: FlipCardStyle | null,
  digitFont: ClockFont,
  showCardBacking: boolean
): ThemeCardVisuals {
  const fontMeta = getClockFontMeta(digitFont);
  const shift = measureFontOpticalShift(fontMeta);
  const effectiveStyle = resolveEffectiveCardStyle(theme, cardStyle);
  const base = {
    fontFamily: fontMeta.fontFamily,
    fontStyle: fontMeta.fontStyle,
    letterSpacing: fontMeta.letterSpacing,
    opticalOffsetXEm: shift.xEm,
    opticalOffsetYEm: shift.yEm,
  };

  switch (effectiveStyle) {
    case FlipCardStyle.CLASSIC_SPLIT:
      return {
        ...base,
        isPairedCard: false,
        isLightSurface: false,
        fallbackReadableInk: '#F2F2F5',
        topCardBg: showCardBacking ? '#232428' : 'transparent',
        bottomCardBg: showCardBacking ? '#191A1D' : 'transparent',
        borderColor: showCardBacking ? '#32343B' : null,
        cornerRadiusMax: 18,
        showSideHinges: showCardBacking,
        hingeGradient: 'linear-gradient(to bottom, #545864, #282B33)',
        cardShadow: showCardBacking ? '0 10px 26px rgba(0, 0, 0, 0.55)' : 'none',
        digitGlow: 'none',
      };
    case FlipCardStyle.NORDIC_PAIRED:
    case FlipCardStyle.NORDIC_SPLIT: {
      const isPaired = effectiveStyle === FlipCardStyle.NORDIC_PAIRED;
      return {
        ...base,
        isPairedCard: isPaired,
        isLightSurface: true,
        fallbackReadableInk: '#252524',
        topCardBg: showCardBacking ? '#F2EFE8' : 'transparent',
        bottomCardBg: showCardBacking ? '#E6E2D7' : 'transparent',
        borderColor: showCardBacking ? '#D7D1C4' : null,
        cornerRadiusMax: isPaired ? 20 : 18,
        showSideHinges: showCardBacking,
        hingeGradient: 'linear-gradient(to bottom, #C8C1B4, #8D877B)',
        cardShadow: showCardBacking ? '0 8px 24px rgba(37, 37, 36, 0.12)' : 'none',
        digitGlow: 'none',
      };
    }
    case FlipCardStyle.RETRO_PAIRED:
    case FlipCardStyle.RETRO_SPLIT: {
      const isPaired = effectiveStyle === FlipCardStyle.RETRO_PAIRED;
      return {
        ...base,
        isPairedCard: isPaired,
        isLightSurface: true,
        fallbackReadableInk: '#3A2416',
        topCardBg: showCardBacking ? '#F6EEDC' : 'transparent',
        bottomCardBg: showCardBacking ? '#EAE0C6' : 'transparent',
        borderColor: showCardBacking ? '#CBB994' : null,
        cornerRadiusMax: isPaired ? 18 : 16,
        showSideHinges: showCardBacking,
        hingeGradient: 'linear-gradient(to bottom, #E4B76A, #8A5D20)',
        cardShadow: showCardBacking ? '0 12px 28px rgba(14, 7, 3, 0.62)' : 'none',
        digitGlow: 'none',
      };
    }
    case FlipCardStyle.NEON_PAIRED:
    case FlipCardStyle.NEON_SPLIT: {
      const isPaired = effectiveStyle === FlipCardStyle.NEON_PAIRED;
      return {
        ...base,
        isPairedCard: isPaired,
        isLightSurface: false,
        fallbackReadableInk: '#68EEFF',
        topCardBg: showCardBacking ? '#111C3D' : 'transparent',
        bottomCardBg: showCardBacking ? '#18143B' : 'transparent',
        borderColor: showCardBacking ? '#2E6FFF' : null,
        cornerRadiusMax: isPaired ? 20 : 18,
        showSideHinges: showCardBacking,
        hingeGradient: 'linear-gradient(to bottom, #66EEFF, #7A4BFF)',
        cardShadow: showCardBacking
          ? '0 0 24px rgba(56, 232, 255, 0.24), 0 12px 28px rgba(0, 0, 0, 0.65)'
          : 'none',
        digitGlow: '0 0 16px rgba(86, 232, 255, 0.48)',
      };
    }
    case FlipCardStyle.PINE_PAIRED:
    case FlipCardStyle.PINE_SPLIT: {
      const isPaired = effectiveStyle === FlipCardStyle.PINE_PAIRED;
      return {
        ...base,
        isPairedCard: isPaired,
        isLightSurface: false,
        fallbackReadableInk: '#EDE7D5',
        topCardBg: showCardBacking ? '#2E3D30' : 'transparent',
        bottomCardBg: showCardBacking ? '#233025' : 'transparent',
        borderColor: showCardBacking ? '#405342' : null,
        cornerRadiusMax: isPaired ? 20 : 18,
        showSideHinges: showCardBacking,
        hingeGradient: 'linear-gradient(to bottom, #C8A973, #7D633A)',
        cardShadow: showCardBacking ? '0 10px 24px rgba(26, 36, 28, 0.26)' : 'none',
        digitGlow: 'none',
      };
    }
    case FlipCardStyle.CLASSIC_PAIRED:
    default:
      return {
        ...base,
        isPairedCard: true,
        isLightSurface: false,
        fallbackReadableInk: '#DCDCDC',
        topCardBg: showCardBacking ? '#1F1F1F' : 'transparent',
        bottomCardBg: showCardBacking ? '#161616' : 'transparent',
        borderColor: showCardBacking ? '#282828' : null,
        cornerRadiusMax: 22,
        showSideHinges: false,
        hingeGradient: 'none',
        cardShadow: 'none',
        digitGlow: 'none',
      };
  }
}

interface FlipDigitPairProps {
  value: string;
  digitColor: string;
  backgroundColor: string;
  showCardBacking: boolean;
  animateFlip: boolean;
  cardWidth: number;
  cardHeight: number;
  fontSize: number;
  clockTheme?: ClockTheme;
  cardStyle?: FlipCardStyle | null;
  digitFont?: ClockFont;
  splitThickness?: number;
  onFlip?: () => void;
  className?: string;
}

export const FlipDigitPair: React.FC<FlipDigitPairProps> = ({
  value,
  digitColor,
  backgroundColor,
  showCardBacking,
  animateFlip,
  cardWidth,
  cardHeight,
  fontSize,
  clockTheme = ClockTheme.CLASSIC_PAIRED,
  cardStyle = null,
  digitFont,
  splitThickness = 4,
  onFlip,
  className = '',
}) => {
  const fontsVersion = useFontsLoadedVersion();
  const themeMeta = getClockThemeMeta(clockTheme);
  const resolvedFont = digitFont ?? themeMeta.defaultFont;
  const visuals = useMemo(
    () => resolveThemeVisuals(clockTheme, cardStyle, resolvedFont, showCardBacking),
    [clockTheme, cardStyle, resolvedFont, showCardBacking, fontsVersion]
  );
  const effectiveDigitColor = ensureReadableCardDigitColor(
    digitColor,
    showCardBacking,
    visuals.isLightSurface,
    visuals.fallbackReadableInk
  );

  if (visuals.isPairedCard) {
    const radius = Math.min(
      visuals.cornerRadiusMax,
      Math.max(8, Math.round(cardHeight * 0.11))
    );
    return (
      <div className={`flex items-center justify-center ${className}`}>
        <FlipCardUnit
          text={value}
          digitColor={effectiveDigitColor}
          backgroundColor={backgroundColor}
          visuals={visuals}
          animateFlip={animateFlip}
          width={Math.round(cardWidth)}
          height={cardHeight}
          fontSize={fontSize}
          splitThickness={splitThickness}
          radius={radius}
          onFlip={onFlip}
        />
      </div>
    );
  }

  const chars = value.split('');
  const gap = Math.max(2, Math.round(cardWidth * 0.055));
  const singleWidth = Math.max(1, (cardWidth - gap * Math.max(0, chars.length - 1)) / Math.max(1, chars.length));
  const radius = Math.min(
    visuals.cornerRadiusMax,
    Math.max(6, Math.round(cardHeight * 0.09))
  );

  return (
    <div
      className={`flex items-center justify-center ${className}`}
      style={{ gap: `${gap}px` }}
    >
      {chars.map((ch, idx) => (
        <FlipCardUnit
          key={`${chars.length}-${idx}`}
          text={ch}
          digitColor={effectiveDigitColor}
          backgroundColor={backgroundColor}
          visuals={visuals}
          animateFlip={animateFlip}
          width={singleWidth}
          height={cardHeight}
          fontSize={fontSize}
          splitThickness={splitThickness}
          radius={radius}
          onFlip={onFlip}
        />
      ))}
    </div>
  );
};

interface FlipCardUnitProps {
  text: string;
  digitColor: string;
  backgroundColor: string;
  visuals: ThemeCardVisuals;
  animateFlip: boolean;
  width: number;
  height: number;
  fontSize: number;
  splitThickness: number;
  radius: number;
  onFlip?: () => void;
}

const FlipCardUnit: React.FC<FlipCardUnitProps> = ({
  text,
  digitColor,
  backgroundColor,
  visuals,
  animateFlip,
  width,
  height,
  fontSize,
  splitThickness,
  radius,
  onFlip,
}) => {
  const [previousText, setPreviousText] = useState(text);
  const [currentText, setCurrentText] = useState(text);
  const [flipKey, setFlipKey] = useState(0);
  const [isFlipping, setIsFlipping] = useState(false);
  const timerRef = useRef<number | null>(null);
  const soundTimerRef = useRef<number | null>(null);
  const onFlipRef = useRef(onFlip);
  onFlipRef.current = onFlip;
  const currentTextRef = useRef(text);

  const finishFlip = () => {
    if (timerRef.current !== null) {
      window.clearTimeout(timerRef.current);
      timerRef.current = null;
    }
    setIsFlipping(false);
    setPreviousText(currentTextRef.current);
  };

  useLayoutEffect(() => {
    if (text === currentTextRef.current) return;

    const prev = currentTextRef.current;
    currentTextRef.current = text;

    if (timerRef.current !== null) {
      window.clearTimeout(timerRef.current);
      timerRef.current = null;
    }
    if (soundTimerRef.current !== null) {
      window.clearTimeout(soundTimerRef.current);
      soundTimerRef.current = null;
    }

    setPreviousText(prev);
    setCurrentText(text);

    const reducedMotion =
      typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;

    if (animateFlip && !reducedMotion) {
      setIsFlipping(true);
      setFlipKey((k) => k + 1);
      soundTimerRef.current = window.setTimeout(() => {
        soundTimerRef.current = null;
        onFlipRef.current?.();
      }, 375);
      timerRef.current = window.setTimeout(() => {
        timerRef.current = null;
        setIsFlipping(false);
        setPreviousText(currentTextRef.current);
      }, 450);
    } else {
      setIsFlipping(false);
      setPreviousText(text);
      onFlipRef.current?.();
    }
  }, [text, animateFlip]);

  useEffect(() => {
    if (!animateFlip && isFlipping) {
      finishFlip();
    }
  }, [animateFlip, isFlipping]);

  useEffect(() => {
    return () => {
      if (timerRef.current !== null) {
        window.clearTimeout(timerRef.current);
      }
      if (soundTimerRef.current !== null) {
        window.clearTimeout(soundTimerRef.current);
      }
    };
  }, []);

  const digitTextStyle: React.CSSProperties = {
    color: digitColor,
    fontFamily: visuals.fontFamily,
    fontWeight: 700,
    fontStyle: visuals.fontStyle,
    fontSize: `${fontSize}px`,
    lineHeight: 1,
    letterSpacing: visuals.letterSpacing,
    fontVariantNumeric: 'tabular-nums',
    display: 'inline-block',
    textAlign: 'center',
    textShadow: visuals.digitGlow,
    transform: `translate(${visuals.opticalOffsetXEm.toFixed(4)}em, ${visuals.opticalOffsetYEm.toFixed(4)}em)`,
  };

  return (
    <div
      className="flip-digit-perspective relative overflow-hidden flex items-center justify-center shrink-0"
      style={{
        width: `${width}px`,
        height: `${height}px`,
        borderRadius: `${radius}px`,
        border: visuals.borderColor ? `1px solid ${visuals.borderColor}` : 'none',
        boxShadow: visuals.cardShadow,
      }}
    >
      {/* Static Top Half: shows new value */}
      <div
        className="flip-half-top absolute inset-0 flex items-center justify-center"
        style={{ backgroundColor: visuals.topCardBg }}
      >
        <span style={digitTextStyle}>{currentText}</span>
      </div>

      {/* Static Bottom Half: shows previous value while flipping, else current */}
      <div
        className="flip-half-bottom absolute inset-0 flex items-center justify-center"
        style={{ backgroundColor: visuals.bottomCardBg }}
      >
        <span style={digitTextStyle}>{isFlipping ? previousText : currentText}</span>
      </div>

      {/* Active 3D Top Flap (folds down 0deg -> -90deg during 0%..50%) */}
      {animateFlip && isFlipping && (
        <div
          key={`top-${flipKey}`}
          className="animate-flip-top flip-half-top absolute inset-0 flex items-center justify-center z-10 pointer-events-none"
          style={{
            backgroundColor:
              visuals.topCardBg === 'transparent' ? backgroundColor : visuals.topCardBg,
          }}
        >
          <span style={digitTextStyle}>{previousText}</span>
        </div>
      )}

      {/* Active 3D Bottom Flap (unfolds 90deg -> 0deg during 50%..100%) */}
      {animateFlip && isFlipping && (
        <div
          key={`bot-${flipKey}`}
          onAnimationEnd={(e) => {
            if (e.animationName === 'flipBottomLeaf') {
              finishFlip();
            }
          }}
          className="animate-flip-bottom flip-half-bottom absolute inset-0 flex items-center justify-center z-10 pointer-events-none"
          style={{
            backgroundColor:
              visuals.bottomCardBg === 'transparent' ? backgroundColor : visuals.bottomCardBg,
          }}
        >
          <span style={digitTextStyle}>{currentText}</span>
        </div>
      )}

      {/* Signature center horizontal split gap */}
      <div
        className="absolute left-0 right-0 top-1/2 -translate-y-1/2 z-20 pointer-events-none"
        style={{
          height: `${splitThickness}px`,
          backgroundColor,
        }}
      />

      {/* Subtle mechanical side hinges */}
      {visuals.showSideHinges && (
        <>
          <div
            className="absolute left-0 top-1/2 -translate-y-1/2 z-30 pointer-events-none rounded-r-[2px]"
            style={{
              width: `${Math.max(2, Math.min(4, Math.round(height * 0.025)))}px`,
              height: `${Math.max(6, Math.min(12, Math.round(height * 0.08)))}px`,
              background: visuals.hingeGradient,
            }}
          />
          <div
            className="absolute right-0 top-1/2 -translate-y-1/2 z-30 pointer-events-none rounded-l-[2px]"
            style={{
              width: `${Math.max(2, Math.min(4, Math.round(height * 0.025)))}px`,
              height: `${Math.max(6, Math.min(12, Math.round(height * 0.08)))}px`,
              background: visuals.hingeGradient,
            }}
          />
        </>
      )}
    </div>
  );
};

interface FlipColonDotsProps {
  atmosphere: ClockThemeAtmosphere;
  cardHeight: number;
  isHorizontal?: boolean;
  className?: string;
}

export const FlipColonDots: React.FC<FlipColonDotsProps> = ({
  atmosphere,
  cardHeight,
  isHorizontal = false,
  className = '',
}) => {
  const dotSize = Math.max(6, Math.min(13, Math.round(cardHeight * 0.05)));
  const dotGap = Math.max(12, Math.min(36, Math.round(cardHeight * 0.145)));
  const dotStyle: React.CSSProperties = {
    width: `${dotSize}px`,
    height: `${dotSize}px`,
    borderRadius: '9999px',
    background: `linear-gradient(180deg, ${atmosphere.colonDotTop} 0%, ${atmosphere.colonDotBottom} 100%)`,
    border: `1px solid ${atmosphere.colonDotBorder}`,
    boxShadow: atmosphere.colonDotGlow,
  };

  return (
    <div
      className={`flex ${isHorizontal ? 'flex-row' : 'flex-col'} items-center justify-center shrink-0 pointer-events-none ${className}`}
      style={{ gap: `${dotGap}px` }}
      aria-hidden="true"
    >
      <span style={dotStyle} />
      <span style={dotStyle} />
    </div>
  );
};
