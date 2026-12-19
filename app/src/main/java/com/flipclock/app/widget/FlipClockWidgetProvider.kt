package com.flipclock.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.flipclock.app.MainActivity
import com.flipclock.app.R
import com.flipclock.app.model.ClockSettings
import com.flipclock.app.model.ClockTheme
import com.flipclock.app.model.SettingsRepository
import kotlin.math.min
import kotlin.math.roundToInt

private data class WidgetThemePalette(
    val containerBgRes: Int,
    val cardBgRes: Int,
    val dotRes: Int,
    val digitColor: Int,
    val ampmColor: Int,
    val dateColor: Int,
    val seamColor: Int
)

private fun resolveWidgetThemePalette(theme: ClockTheme): WidgetThemePalette = when (theme) {
    ClockTheme.CLASSIC_PAIRED -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg,
        cardBgRes = R.drawable.widget_card_bg,
        dotRes = R.drawable.widget_dot,
        digitColor = 0xFFE8E8EC.toInt(),
        ampmColor = 0xFF8E8E93.toInt(),
        dateColor = 0xFFA0A0A8.toInt(),
        seamColor = 0xCC000000.toInt()
    )
    ClockTheme.CLASSIC_DARK -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_classic_dark,
        cardBgRes = R.drawable.widget_card_bg_classic_dark,
        dotRes = R.drawable.widget_dot_classic_dark,
        digitColor = 0xFFF2F2F5.toInt(),
        ampmColor = 0xFF8E919A.toInt(),
        dateColor = 0xFF8E919A.toInt(),
        seamColor = 0xCC0D0E10.toInt()
    )
    ClockTheme.MINIMALIST_LIGHT -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_minimalist_light,
        cardBgRes = R.drawable.widget_card_bg_minimalist_light,
        dotRes = R.drawable.widget_dot_minimalist_light,
        digitColor = 0xFF252524.toInt(),
        ampmColor = 0xFF767268.toInt(),
        dateColor = 0xFF58554E.toInt(),
        seamColor = 0x88C9C3B6.toInt()
    )
    ClockTheme.RETRO_VINTAGE -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_retro_vintage,
        cardBgRes = R.drawable.widget_card_bg_retro_vintage,
        dotRes = R.drawable.widget_dot_retro_vintage,
        digitColor = 0xFF3A2416.toInt(),
        ampmColor = 0xFF7D5A38.toInt(),
        dateColor = 0xFFD6B88D.toInt(),
        seamColor = 0x773B281B.toInt()
    )
    ClockTheme.CYBERPUNK_NEON -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_cyberpunk_neon,
        cardBgRes = R.drawable.widget_card_bg_cyberpunk_neon,
        dotRes = R.drawable.widget_dot_cyberpunk_neon,
        digitColor = 0xFF68EEFF.toInt(),
        ampmColor = 0xFF7C74E8.toInt(),
        dateColor = 0xFF67C6FF.toInt(),
        seamColor = 0xCC070A16.toInt()
    )
    ClockTheme.FOREST_BOTANICAL -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_forest_botanical,
        cardBgRes = R.drawable.widget_card_bg_forest_botanical,
        dotRes = R.drawable.widget_dot_forest_botanical,
        digitColor = 0xFFEDE7D5.toInt(),
        ampmColor = 0xFFBCC8B8.toInt(),
        dateColor = 0xFF1F2C21.toInt(),
        seamColor = 0xAA1E2A20.toInt()
    )
}

abstract class BaseFlipClockWidgetProvider(
    private val widgetTheme: ClockTheme
) : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        FlipClockWidgetProvider.updateAllWidgets(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            FlipClockWidgetProvider.updateWidget(
                context = context,
                appWidgetManager = appWidgetManager,
                appWidgetId = appWidgetId,
                widgetTheme = widgetTheme,
                optionsOverride = null
            )
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        FlipClockWidgetProvider.updateWidget(
            context = context,
            appWidgetManager = appWidgetManager,
            appWidgetId = appWidgetId,
            widgetTheme = widgetTheme,
            optionsOverride = newOptions
        )
    }
}

class FlipClockWidgetProvider : BaseFlipClockWidgetProvider(ClockTheme.CLASSIC_PAIRED) {

    companion object {
        private val ALL_PROVIDERS: List<Pair<Class<out AppWidgetProvider>, ClockTheme>> = listOf(
            FlipClockWidgetProvider::class.java to ClockTheme.CLASSIC_PAIRED,
            ClassicDarkWidgetProvider::class.java to ClockTheme.CLASSIC_DARK,
            MinimalistLightWidgetProvider::class.java to ClockTheme.MINIMALIST_LIGHT,
            RetroVintageWidgetProvider::class.java to ClockTheme.RETRO_VINTAGE,
            CyberpunkNeonWidgetProvider::class.java to ClockTheme.CYBERPUNK_NEON,
            ForestBotanicalWidgetProvider::class.java to ClockTheme.FOREST_BOTANICAL
        )

        fun providerClassFor(theme: ClockTheme): Class<out AppWidgetProvider> = when (theme) {
            ClockTheme.CLASSIC_PAIRED -> FlipClockWidgetProvider::class.java
            ClockTheme.CLASSIC_DARK -> ClassicDarkWidgetProvider::class.java
            ClockTheme.MINIMALIST_LIGHT -> MinimalistLightWidgetProvider::class.java
            ClockTheme.RETRO_VINTAGE -> RetroVintageWidgetProvider::class.java
            ClockTheme.CYBERPUNK_NEON -> CyberpunkNeonWidgetProvider::class.java
            ClockTheme.FOREST_BOTANICAL -> ForestBotanicalWidgetProvider::class.java
        }

        fun updateAllWidgets(context: Context) {
            runCatching {
                val manager = AppWidgetManager.getInstance(context)
                for ((providerClass, theme) in ALL_PROVIDERS) {
                    val component = ComponentName(context, providerClass)
                    val ids = manager.getAppWidgetIds(component)
                    for (id in ids) {
                        updateWidget(
                            context = context,
                            appWidgetManager = manager,
                            appWidgetId = id,
                            widgetTheme = theme,
                            optionsOverride = null
                        )
                    }
                }
            }
        }

        fun requestPinWidget(
            context: Context,
            theme: ClockTheme = ClockTheme.CLASSIC_PAIRED
        ): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = context.getSystemService(AppWidgetManager::class.java) ?: return false
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, providerClassFor(theme))
            return manager.requestPinAppWidget(provider, null, null)
        }

        internal fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            widgetTheme: ClockTheme,
            optionsOverride: Bundle?
        ) {
            val settings = runCatching { SettingsRepository(context).load() }.getOrNull()
            val options = optionsOverride ?: runCatching {
                appWidgetManager.getAppWidgetOptions(appWidgetId)
            }.getOrNull()

            val portraitW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
                ?.takeIf { it > 0 } ?: 260
            val portraitH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
                ?.takeIf { it > 0 } ?: 135
            val landscapeW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
                ?.takeIf { it > 0 } ?: portraitW
            val landscapeH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
                ?.takeIf { it > 0 } ?: portraitH

            val portraitViews = buildSizedRemoteViews(
                context = context,
                widthDp = portraitW.toFloat(),
                heightDp = portraitH.toFloat(),
                settings = settings,
                widgetTheme = widgetTheme
            )

            val finalViews = if (landscapeW != portraitW || landscapeH != portraitH) {
                val landscapeViews = buildSizedRemoteViews(
                    context = context,
                    widthDp = landscapeW.toFloat(),
                    heightDp = landscapeH.toFloat(),
                    settings = settings,
                    widgetTheme = widgetTheme
                )
                RemoteViews(landscapeViews, portraitViews)
            } else {
                portraitViews
            }

            appWidgetManager.updateAppWidget(appWidgetId, finalViews)
        }

        private fun buildSizedRemoteViews(
            context: Context,
            widthDp: Float,
            heightDp: Float,
            settings: ClockSettings?,
            widgetTheme: ClockTheme
        ): RemoteViews {
            val is24h = settings?.is24Hour == true
            val leadingZero = settings?.leadingZeroHour ?: true
            val layoutId = when {
                is24h -> R.layout.widget_flip_clock_24h
                leadingZero -> R.layout.widget_flip_clock
                else -> R.layout.widget_flip_clock_12h_nozero
            }

            val views = RemoteViews(context.packageName, layoutId)
            val palette = resolveWidgetThemePalette(widgetTheme)

            // Apply theme drawables & colors (all RemoteViews API-1 safe)
            views.setInt(R.id.widget_root, "setBackgroundResource", palette.containerBgRes)
            views.setInt(R.id.widget_card_hour, "setBackgroundResource", palette.cardBgRes)
            views.setInt(R.id.widget_card_minute, "setBackgroundResource", palette.cardBgRes)
            views.setImageViewResource(R.id.widget_dot_top, palette.dotRes)
            views.setImageViewResource(R.id.widget_dot_bottom, palette.dotRes)
            views.setInt(R.id.widget_seam_hour, "setBackgroundColor", palette.seamColor)
            views.setInt(R.id.widget_seam_minute, "setBackgroundColor", palette.seamColor)
            views.setTextColor(R.id.widget_hour, palette.digitColor)
            views.setTextColor(R.id.widget_minute, palette.digitColor)
            views.setTextColor(R.id.widget_date, palette.dateColor)
            if (!is24h) {
                views.setTextColor(R.id.widget_ampm, palette.ampmColor)
            }

            val showDate = (settings?.showDate ?: true) && heightDp >= 78f
            views.setViewVisibility(
                R.id.widget_date,
                if (showDate) View.VISIBLE else View.GONE
            )

            val padXDp = (widthDp * 0.045f).coerceIn(8f, 18f)
            val padYDp = (heightDp * 0.05f).coerceIn(6f, 16f)
            val availW = (widthDp - padXDp * 2f).coerceAtLeast(88f)
            val availH = (heightDp - padYDp * 2f).coerceAtLeast(44f)

            val maxCardByWidth = availW / 2.25f
            val heightDivisor = if (showDate) 1.28f else 1.0f
            val maxCardByHeight = (availH - 4f).coerceAtLeast(36f) / heightDivisor
            val cardSize = min(maxCardByWidth, maxCardByHeight).coerceIn(42f, 180f)

            val digitSizeDp = (cardSize * 0.58f).coerceIn(24f, 104f)
            val ampmSizeDp = (cardSize * 0.115f).coerceIn(8f, 15f)
            val ampmMarginX = (cardSize * 0.065f).coerceIn(4f, 10f)
            val ampmMarginY = (cardSize * 0.055f).coerceIn(3f, 8f)
            val colonMarginX = (cardSize * 0.09f).coerceIn(5f, 16f)
            val dotSizeDp = (cardSize * 0.07f).coerceIn(4f, 11f)
            val dotGapDp = (cardSize * 0.11f).coerceIn(6f, 18f)
            val seamHeightDp = (cardSize * 0.018f).coerceIn(1f, 3f)
            val dateSizeDp = (cardSize * 0.13f).coerceIn(9f, 16f)
            val dateTopMarginDp = (cardSize * 0.085f).coerceIn(4f, 14f)

            val density = context.resources.displayMetrics.density
            val padXPx = (padXDp * density).roundToInt()
            val padYPx = (padYDp * density).roundToInt()
            views.setViewPadding(R.id.widget_root, padXPx, padYPx, padXPx, padYPx)

            views.setTextViewTextSize(R.id.widget_hour, TypedValue.COMPLEX_UNIT_DIP, digitSizeDp)
            views.setTextViewTextSize(R.id.widget_minute, TypedValue.COMPLEX_UNIT_DIP, digitSizeDp)
            if (!is24h) {
                views.setTextViewTextSize(R.id.widget_ampm, TypedValue.COMPLEX_UNIT_DIP, ampmSizeDp)
            }
            if (showDate) {
                views.setTextViewTextSize(R.id.widget_date, TypedValue.COMPLEX_UNIT_DIP, dateSizeDp)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                views.setViewLayoutWidth(R.id.widget_card_hour, cardSize, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutHeight(R.id.widget_card_hour, cardSize, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutWidth(R.id.widget_card_minute, cardSize, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutHeight(R.id.widget_card_minute, cardSize, TypedValue.COMPLEX_UNIT_DIP)

                views.setViewLayoutHeight(R.id.widget_seam_hour, seamHeightDp, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutHeight(R.id.widget_seam_minute, seamHeightDp, TypedValue.COMPLEX_UNIT_DIP)

                views.setViewLayoutMargin(
                    R.id.widget_colon,
                    RemoteViews.MARGIN_START,
                    colonMarginX,
                    TypedValue.COMPLEX_UNIT_DIP
                )
                views.setViewLayoutMargin(
                    R.id.widget_colon,
                    RemoteViews.MARGIN_END,
                    colonMarginX,
                    TypedValue.COMPLEX_UNIT_DIP
                )
                views.setViewLayoutWidth(R.id.widget_dot_top, dotSizeDp, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutHeight(R.id.widget_dot_top, dotSizeDp, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutWidth(R.id.widget_dot_bottom, dotSizeDp, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutHeight(R.id.widget_dot_bottom, dotSizeDp, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutMargin(
                    R.id.widget_dot_top,
                    RemoteViews.MARGIN_BOTTOM,
                    dotGapDp,
                    TypedValue.COMPLEX_UNIT_DIP
                )

                if (!is24h) {
                    views.setViewLayoutMargin(
                        R.id.widget_ampm,
                        RemoteViews.MARGIN_START,
                        ampmMarginX,
                        TypedValue.COMPLEX_UNIT_DIP
                    )
                    views.setViewLayoutMargin(
                        R.id.widget_ampm,
                        RemoteViews.MARGIN_TOP,
                        ampmMarginY,
                        TypedValue.COMPLEX_UNIT_DIP
                    )
                }

                if (showDate) {
                    views.setViewLayoutMargin(
                        R.id.widget_date,
                        RemoteViews.MARGIN_TOP,
                        dateTopMarginDp,
                        TypedValue.COMPLEX_UNIT_DIP
                    )
                }
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                widgetTheme.ordinal,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            return views
        }
    }
}

class ClassicDarkWidgetProvider : BaseFlipClockWidgetProvider(ClockTheme.CLASSIC_DARK)
class MinimalistLightWidgetProvider : BaseFlipClockWidgetProvider(ClockTheme.MINIMALIST_LIGHT)
class RetroVintageWidgetProvider : BaseFlipClockWidgetProvider(ClockTheme.RETRO_VINTAGE)
class CyberpunkNeonWidgetProvider : BaseFlipClockWidgetProvider(ClockTheme.CYBERPUNK_NEON)
class ForestBotanicalWidgetProvider : BaseFlipClockWidgetProvider(ClockTheme.FOREST_BOTANICAL)
