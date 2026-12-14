import React, { useEffect, useRef, useState } from 'react';

interface FlipDigitPairProps {
  value: string;
  digitColor: string;
  backgroundColor: string;
  showCardBacking: boolean;
  animateFlip: boolean;
  cardWidth: number;
  cardHeight: number;
  fontSize: number;
  splitThickness?: number;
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
  splitThickness = 4,
  className = '',
}) => {
  const chars = value.split('');
  const gap = Math.max(2, Math.round(cardWidth * 0.06));
  const singleWidth = cardWidth / 2;

  return (
    <div
      className={`flex items-center justify-center ${className}`}
      style={{ gap: `${gap}px` }}
    >
      {chars.map((ch, idx) => (
        <FlipSingleDigit
          key={idx}
          digit={ch}
          digitColor={digitColor}
          backgroundColor={backgroundColor}
          showCardBacking={showCardBacking}
          animateFlip={animateFlip}
          width={singleWidth}
          height={cardHeight}
          fontSize={fontSize}
          splitThickness={splitThickness}
        />
      ))}
    </div>
  );
};

interface FlipSingleDigitProps {
  digit: string;
  digitColor: string;
  backgroundColor: string;
  showCardBacking: boolean;
  animateFlip: boolean;
  width: number;
  height: number;
  fontSize: number;
  splitThickness?: number;
}

export const FlipSingleDigit: React.FC<FlipSingleDigitProps> = ({
  digit,
  digitColor,
  backgroundColor,
  showCardBacking,
  animateFlip,
  width,
  height,
  fontSize,
  splitThickness = 4,
}) => {
  const [previousDigit, setPreviousDigit] = useState(digit);
  const [currentDigit, setCurrentDigit] = useState(digit);
  const [flipKey, setFlipKey] = useState(0);
  const [isFlipping, setIsFlipping] = useState(false);
  const timerRef = useRef<number | null>(null);

  useEffect(() => {
    if (digit !== currentDigit) {
      if (timerRef.current !== null) {
        window.clearTimeout(timerRef.current);
      }

      setPreviousDigit(currentDigit);
      setCurrentDigit(digit);

      if (animateFlip) {
        setIsFlipping(true);
        setFlipKey((k) => k + 1);
        timerRef.current = window.setTimeout(() => {
          setIsFlipping(false);
          setPreviousDigit(digit);
        }, 430);
      } else {
        setIsFlipping(false);
        setPreviousDigit(digit);
      }
    }
  }, [digit, currentDigit, animateFlip]);

  useEffect(() => {
    return () => {
      if (timerRef.current !== null) {
        window.clearTimeout(timerRef.current);
      }
    };
  }, []);

  const cardBg = showCardBacking ? '#141414' : 'transparent';
  const radius = Math.min(14, Math.max(6, Math.round(height * 0.08)));

  const digitTextStyle: React.CSSProperties = {
    color: digitColor,
    fontFamily: 'var(--font-display)',
    fontWeight: 700,
    fontSize: `${fontSize}px`,
    lineHeight: 1,
    fontVariantNumeric: 'tabular-nums',
  };

  return (
    <div
      className="flip-digit-perspective relative overflow-hidden flex items-center justify-center shrink-0"
      style={{
        width: `${width}px`,
        height: `${height}px`,
        borderRadius: `${radius}px`,
        backgroundColor: cardBg,
      }}
    >
      {/* Static Top Half: shows new digit */}
      <div
        className="flip-half-top absolute inset-0 flex items-center justify-center"
        style={{ backgroundColor: cardBg }}
      >
        <span style={digitTextStyle}>{currentDigit}</span>
      </div>

      {/* Static Bottom Half: shows previous digit while flipping, else current */}
      <div
        className="flip-half-bottom absolute inset-0 flex items-center justify-center"
        style={{ backgroundColor: cardBg }}
      >
        <span style={digitTextStyle}>{isFlipping ? previousDigit : currentDigit}</span>
      </div>

      {/* Active 3D Top Flap (folds down 0deg -> -90deg) */}
      {animateFlip && isFlipping && (
        <div
          key={`top-${flipKey}`}
          className="animate-flip-top flip-half-top absolute inset-0 flex items-center justify-center z-10"
          style={{ backgroundColor: showCardBacking ? '#141414' : backgroundColor }}
        >
          <span style={digitTextStyle}>{previousDigit}</span>
        </div>
      )}

      {/* Active 3D Bottom Flap (unfolds 90deg -> 0deg) */}
      {animateFlip && isFlipping && (
        <div
          key={`bot-${flipKey}`}
          className="animate-flip-bottom flip-half-bottom absolute inset-0 flex items-center justify-center z-10"
          style={{ backgroundColor: showCardBacking ? '#141414' : backgroundColor }}
        >
          <span style={digitTextStyle}>{currentDigit}</span>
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
    </div>
  );
};
