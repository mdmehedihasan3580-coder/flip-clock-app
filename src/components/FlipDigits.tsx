import React, { useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react';
import {
  ClockFont,
  ClockTheme,
  ClockThemeAtmosphere,
  FlipCardStyle,
  FlipMotionMode,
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
  flipMotionMode?: FlipMotionMode;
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
  flipMotionMode,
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
  const resolvedMotionMode =
    flipMotionMode ?? (animateFlip ? FlipMotionMode.CARD : FlipMotionMode.OFF);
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
          showCardBacking={showCardBacking}
          visuals={visuals}
          motionMode={resolvedMotionMode}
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
          showCardBacking={showCardBacking}
          visuals={visuals}
          motionMode={resolvedMotionMode}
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
  showCardBacking: boolean;
  visuals: ThemeCardVisuals;
  motionMode: FlipMotionMode;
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
  showCardBacking,
  visuals,
  motionMode,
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

  const isAnimated = motionMode !== FlipMotionMode.OFF;
  const isCardMode = motionMode === FlipMotionMode.CARD;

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

    if (isAnimated && !reducedMotion) {
      setIsFlipping(true);
      setFlipKey((k) => k + 1);
      const soundDelayMs = isCardMode ? 515 : 375;
      const totalDurationMs = isCardMode ? 660 : 440;
      soundTimerRef.current = window.setTimeout(() => {
        soundTimerRef.current = null;
        onFlipRef.current?.();
      }, soundDelayMs);
      timerRef.current = window.setTimeout(() => {
        timerRef.current = null;
        setIsFlipping(false);
        setPreviousText(currentTextRef.current);
      }, totalDurationMs);
    } else {
      setIsFlipping(false);
      setPreviousText(text);
      onFlipRef.current?.();
    }
  }, [text, isAnimated, isCardMode]);

  useEffect(() => {
    if (!isAnimated && isFlipping) {
      finishFlip();
    }
  }, [isAnimated, isFlipping]);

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

  // Realistic full-plate mechanical split-flap mode
  if (isCardMode) {
    const halfGap = splitThickness / 2;
    const perspectivePx = Math.max(360, Math.round(height * 3.6));
    const innerCorner = Math.max(1, Math.min(3, Math.round(height * 0.012)));
    const hasPlate = showCardBacking && visuals.topCardBg !== 'transparent';
    const topPlateBg = hasPlate ? visuals.topCardBg : 'transparent';
    const bottomPlateBg = hasPlate ? visuals.bottomCardBg : 'transparent';
    const flapTopBg = hasPlate ? visuals.topCardBg : backgroundColor;
    const flapBottomBg = hasPlate ? visuals.bottomCardBg : backgroundColor;
    const topSurfaceSheen = visuals.isLightSurface
      ? 'linear-gradient(180deg, rgba(255,255,255,0.28) 0%, rgba(255,255,255,0.06) 58%, rgba(0,0,0,0.05) 100%)'
      : 'linear-gradient(180deg, rgba(255,255,255,0.075) 0%, rgba(255,255,255,0.015) 55%, rgba(0,0,0,0.16) 100%)';
    const bottomSurfaceSheen = visuals.isLightSurface
      ? 'linear-gradient(180deg, rgba(0,0,0,0.07) 0%, rgba(0,0,0,0.01) 40%, rgba(255,255,255,0.14) 100%)'
      : 'linear-gradient(180deg, rgba(0,0,0,0.22) 0%, rgba(0,0,0,0.04) 42%, rgba(255,255,255,0.03) 100%)';
    const borderStyle = visuals.borderColor ? `1px solid ${visuals.borderColor}` : 'none';
    const topLipColor = visuals.isLightSurface ? 'rgba(0,0,0,0.12)' : 'rgba(0,0,0,0.42)';
    const bottomLipColor = visuals.isLightSurface ? 'rgba(255,255,255,0.5)' : 'rgba(255,255,255,0.08)';
    const topHalfRadius = `${radius}px ${radius}px ${innerCorner}px ${innerCorner}px`;
    const bottomHalfRadius = `${innerCorner}px ${innerCorner}px ${radius}px ${radius}px`;
    const halfHeightCss = `calc(50% - ${halfGap}px)`;

    const renderTopPlate = (label: string, isFlap: boolean, extra?: React.ReactNode) => (
      <div
        className="w-full h-full relative overflow-hidden"
        style={{
          backgroundColor: isFlap ? flapTopBg : topPlateBg,
          borderRadius: topHalfRadius,
          borderTop: borderStyle,
          borderLeft: borderStyle,
          borderRight: borderStyle,
          borderBottom: hasPlate ? `1px solid ${topLipColor}` : 'none',
          boxShadow: isFlap && hasPlate ? '0 2px 6px rgba(0,0,0,0.28)' : undefined,
        }}
      >
        {hasPlate && (
          <div
            className="absolute inset-0 pointer-events-none"
            style={{ background: topSurfaceSheen }}
          />
        )}
        <div
          className="absolute left-0 right-0 top-0 flex items-center justify-center"
          style={{ height: `${height}px` }}
        >
          <span style={digitTextStyle}>{label}</span>
        </div>
        {extra}
      </div>
    );

    const renderBottomPlate = (label: string, isFlap: boolean, extra?: React.ReactNode) => (
      <div
        className="w-full h-full relative overflow-hidden"
        style={{
          backgroundColor: isFlap ? flapBottomBg : bottomPlateBg,
          borderRadius: bottomHalfRadius,
          borderBottom: borderStyle,
          borderLeft: borderStyle,
          borderRight: borderStyle,
          borderTop: hasPlate ? `1px solid ${bottomLipColor}` : 'none',
          boxShadow: isFlap && hasPlate ? '0 6px 14px rgba(0,0,0,0.34)' : undefined,
        }}
      >
        {hasPlate && (
          <div
            className="absolute inset-0 pointer-events-none"
            style={{ background: bottomSurfaceSheen }}
          />
        )}
        <div
          className="absolute left-0 right-0 bottom-0 flex items-center justify-center"
          style={{ height: `${height}px` }}
        >
          <span style={digitTextStyle}>{label}</span>
        </div>
        {extra}
      </div>
    );

    return (
      <div
        className="relative overflow-visible shrink-0"
        style={{
          width: `${width}px`,
          height: `${height}px`,
          perspective: `${perspectivePx}px`,
          borderRadius: `${radius}px`,
          boxShadow: visuals.cardShadow,
        }}
      >
        {/* Subtle recessed hinge backing behind center gap */}
        {hasPlate && (
          <div
            className="absolute left-[2px] right-[2px] top-1/2 -translate-y-1/2 z-[1] pointer-events-none"
            style={{
              height: `${Math.max(splitThickness + 4, 6)}px`,
              backgroundColor,
              opacity: 0.92,
            }}
          />
        )}

        {/* Static Top Half Plate (new digit waiting underneath) */}
        <div
          className="absolute left-0 right-0 top-0 z-[2]"
          style={{ height: halfHeightCss }}
        >
          {renderTopPlate(
            currentText,
            false,
            isFlipping ? (
              <div
                key={`ut-${flipKey}`}
                className="animate-flip-card-under-top-dim absolute inset-0 pointer-events-none"
                style={{
                  background:
                    'linear-gradient(180deg, rgba(0,0,0,0.08) 0%, rgba(0,0,0,0.68) 100%)',
                }}
              />
            ) : null
          )}
        </div>

        {/* Static Bottom Half Plate (old digit until flap passes midpoint, then new) */}
        <div
          className="absolute left-0 right-0 bottom-0 z-[2]"
          style={{ height: halfHeightCss }}
        >
          {renderBottomPlate(
            isFlipping ? previousText : currentText,
            false,
            isFlipping ? (
              <div
                key={`ub-${flipKey}`}
                className="animate-flip-card-under-bottom-cast absolute inset-0 pointer-events-none"
                style={{
                  background:
                    'linear-gradient(180deg, rgba(0,0,0,0.72) 0%, rgba(0,0,0,0.28) 58%, rgba(0,0,0,0) 100%)',
                }}
              />
            ) : null
          )}
        </div>

        {/* Active 3D Falling Top Card Plate (swings physically 0deg -> -90deg around exact center hinge) */}
        {isFlipping && (
          <div
            key={`ct-${flipKey}`}
            className="animate-flip-card-top absolute left-0 right-0 top-0 z-[10] pointer-events-none"
            style={{
              height: halfHeightCss,
              transformOrigin: `50% calc(100% + ${halfGap}px)`,
            }}
          >
            {renderTopPlate(
              previousText,
              true,
              <>
                <div
                  className="animate-flip-card-top-shade absolute inset-0 pointer-events-none"
                  style={{
                    background:
                      'linear-gradient(180deg, rgba(0,0,0,0.34) 0%, rgba(0,0,0,0.85) 100%)',
                  }}
                />
                {hasPlate && (
                  <div
                    className="animate-flip-card-top-rim absolute left-0 right-0 bottom-0 pointer-events-none"
                    style={{
                      height: '2.5px',
                      background: visuals.isLightSurface
                        ? 'linear-gradient(180deg, rgba(255,255,255,0.65) 0%, rgba(160,152,138,0.5) 100%)'
                        : 'linear-gradient(180deg, rgba(255,255,255,0.34) 0%, rgba(255,255,255,0.08) 100%)',
                    }}
                  />
                )}
              </>
            )}
          </div>
        )}

        {/* Active 3D Unfolding Bottom Card Plate (swings physically 90deg -> 0deg with subtle forward rebound) */}
        {isFlipping && (
          <div
            key={`cb-${flipKey}`}
            onAnimationEnd={(e) => {
              if (e.animationName === 'flipCardBottomLand') {
                finishFlip();
              }
            }}
            className="animate-flip-card-bottom absolute left-0 right-0 bottom-0 z-[11] pointer-events-none"
            style={{
              height: halfHeightCss,
              transformOrigin: `50% ${-halfGap}px`,
            }}
          >
            {renderBottomPlate(
              currentText,
              true,
              <>
                <div
                  className="animate-flip-card-bottom-sheen absolute inset-0 pointer-events-none"
                  style={{
                    background:
                      'linear-gradient(180deg, rgba(255,255,255,0.62) 0%, rgba(255,255,255,0.18) 55%, rgba(255,255,255,0) 100%)',
                  }}
                />
                <div
                  className="animate-flip-card-bottom-shade absolute inset-0 pointer-events-none"
                  style={{
                    background:
                      'linear-gradient(180deg, rgba(0,0,0,0.75) 0%, rgba(0,0,0,0.28) 65%, rgba(0,0,0,0.08) 100%)',
                  }}
                />
                {hasPlate && (
                  <div
                    className="animate-flip-card-bottom-rim absolute left-0 right-0 top-0 pointer-events-none"
                    style={{
                      height: '2.5px',
                      background: visuals.isLightSurface
                        ? 'linear-gradient(180deg, rgba(255,255,255,0.78) 0%, rgba(0,0,0,0.08) 100%)'
                        : 'linear-gradient(180deg, rgba(255,255,255,0.34) 0%, rgba(255,255,255,0.06) 100%)',
                    }}
                  />
                )}
              </>
            )}
          </div>
        )}

        {/* Side Mechanical Pivot Hinges */}
        {visuals.showSideHinges && (
          <>
            <div
              className="absolute left-0 top-1/2 -translate-y-1/2 z-[20] pointer-events-none rounded-r-[2px]"
              style={{
                width: `${Math.max(2, Math.min(4, Math.round(height * 0.025)))}px`,
                height: `${Math.max(6, Math.min(12, Math.round(height * 0.08)))}px`,
                background: visuals.hingeGradient,
              }}
            />
            <div
              className="absolute right-0 top-1/2 -translate-y-1/2 z-[20] pointer-events-none rounded-l-[2px]"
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
  }

  // Mode 1 (OFF) & Mode 2 (DIGIT): Static card plates; only the digit rotates in DIGIT mode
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
      {/* Static Top Half */}
      <div
        className="flip-half-top absolute inset-0 flex items-center justify-center"
        style={{ backgroundColor: visuals.topCardBg }}
      >
        <span style={digitTextStyle}>{currentText}</span>
      </div>

      {/* Static Bottom Half */}
      <div
        className="flip-half-bottom absolute inset-0 flex items-center justify-center"
        style={{ backgroundColor: visuals.bottomCardBg }}
      >
        <span style={digitTextStyle}>{isFlipping ? previousText : currentText}</span>
      </div>

      {/* Active Digit-Only Top Flip (0deg -> -90deg) */}
      {isAnimated && isFlipping && (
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

      {/* Active Digit-Only Bottom Flip (90deg -> 0deg) */}
      {isAnimated && isFlipping && (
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
