package com.flipclock.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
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
    val previewLayoutRes: Int,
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
        previewLayoutRes = R.layout.widget_preview_classic_paired,
        digitColor = 0xFFF1F1F5.toInt(),
        ampmColor = 0xFF9A9AA4.toInt(),
        dateColor = 0xFFA8A8B2.toInt(),
        seamColor = 0xE0000000.toInt()
    )
    ClockTheme.CLASSIC_DARK -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_classic_dark,
        cardBgRes = R.drawable.widget_card_bg_classic_dark,
        dotRes = R.drawable.widget_dot_classic_dark,
        previewLayoutRes = R.layout.widget_preview_classic_dark,
        digitColor = 0xFFF4F5F8.toInt(),
        ampmColor = 0xFF9397A2.toInt(),
        dateColor = 0xFF9A9EA8.toInt(),
        seamColor = 0xE0090A0C.toInt()
    )
    ClockTheme.MINIMALIST_LIGHT -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_minimalist_light,
        cardBgRes = R.drawable.widget_card_bg_minimalist_light,
        dotRes = R.drawable.widget_dot_minimalist_light,
        previewLayoutRes = R.layout.widget_preview_minimalist_light,
        digitColor = 0xFF252524.toInt(),
        ampmColor = 0xFF767268.toInt(),
        dateColor = 0xFF58554E.toInt(),
        seamColor = 0x666E685C.toInt()
    )
    ClockTheme.RETRO_VINTAGE -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_retro_vintage,
        cardBgRes = R.drawable.widget_card_bg_retro_vintage,
        dotRes = R.drawable.widget_dot_retro_vintage,
        previewLayoutRes = R.layout.widget_preview_retro_vintage,
        digitColor = 0xFF3A2416.toInt(),
        ampmColor = 0xFF7D5A38.toInt(),
        dateColor = 0xFFDFC092.toInt(),
        seamColor = 0x6B3B281B.toInt()
    )
    ClockTheme.CYBERPUNK_NEON -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_cyberpunk_neon,
        cardBgRes = R.drawable.widget_card_bg_cyberpunk_neon,
        dotRes = R.drawable.widget_dot_cyberpunk_neon,
        previewLayoutRes = R.layout.widget_preview_cyberpunk_neon,
        digitColor = 0xFF74F1FF.toInt(),
        ampmColor = 0xFF9289F5.toInt(),
        dateColor = 0xFF6BCBFF.toInt(),
        seamColor = 0xEB040712.toInt()
    )
    ClockTheme.FOREST_BOTANICAL -> WidgetThemePalette(
        containerBgRes = R.drawable.widget_bg_forest_botanical,
        cardBgRes = R.drawable.widget_card_bg_forest_botanical,
        dotRes = R.drawable.widget_dot_forest_botanical,
        previewLayoutRes = R.layout.widget_preview_forest_botanical,
        digitColor = 0xFFF1EBD9.toInt(),
        ampmColor = 0xFFC2CEBD.toInt(),
        dateColor = 0xFF1F2C21.toInt(),
        seamColor = 0xC7141E16.toInt()
    )
}

abstract class BaseFlipClockWidgetProvider(
    private val widgetTheme: ClockTheme
) : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        FlipClockWidgetProvider.updateAllWidgets(context)
        FlipClockWidgetProvider.publishDynamicPreviews(context)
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

        // Fallback responsive ladder used on API 31+ when a launcher doesn't supply OPTION_APPWIDGET_SIZES
        private val RESPONSIVE_SIZE_BUCKETS: List<SizeF> = listOf(
            SizeF(96f, 48f),    // tiny phone 2x1
            SizeF(130f, 60f),   // standard 2x1
            SizeF(185f, 64f),   // 3x1 banner
            SizeF(255f, 68f),   // 4x1 wide strip
            SizeF(130f, 115f),  // small phone 2x2
            SizeF(195f, 118f),  // 3x2 medium
            SizeF(255f, 128f),  // 4x2 default
            SizeF(330f, 138f),  // 5x2 wide
            SizeF(260f, 200f),  // 4x3 tall
            SizeF(340f, 220f),  // 5x3 large
            SizeF(420f, 300f)   // tablet / huge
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

        /**
         * Pushes live widget previews to Android 15+ (API 35+) system widget pickers.
         * Older OS versions rely on android:previewLayout (API 31-34) and android:previewImage (API 24+).
         */
        fun publishDynamicPreviews(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
            runCatching {
                val manager = AppWidgetManager.getInstance(context)
                for ((providerClass, theme) in ALL_PROVIDERS) {
                    val component = ComponentName(context, providerClass)
                    val previewViews = buildPreviewRemoteViews(context, theme)
                    manager.setWidgetPreview(
                        component,
                        AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN,
                        previewViews
                    )
                }
            }
        }

        fun buildPreviewRemoteViews(
            context: Context,
            theme: ClockTheme
        ): RemoteViews {
            val palette = resolveWidgetThemePalette(theme)
            return RemoteViews(context.packageName, palette.previewLayoutRes)
        }

        fun requestPinWidget(
            context: Context,
            theme: ClockTheme = ClockTheme.CLASSIC_PAIRED
        ): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = context.getSystemService(AppWidgetManager::class.java) ?: return false
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, providerClassFor(theme))
            val previewViews = buildPreviewRemoteViews(context, theme)
            val extras = Bundle().apply {
                putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, previewViews)
            }
            return manager.requestPinAppWidget(provider, extras, null)
        }

        private fun extractReportedSizes(options: Bundle?): List<SizeF> {
            if (options == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return emptyList()
            val raw: ArrayList<SizeF>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                options.getParcelableArrayList(
                    AppWidgetManager.OPTION_APPWIDGET_SIZES,
                    SizeF::class.java
                )
            } else {
                @Suppress("DEPRECATION")
                options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES)
            }
            return raw.orEmpty().filter { it.width > 0f && it.height > 0f }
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
                ?.takeIf { it > 0 } ?: 130
            val landscapeW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
                ?.takeIf { it > 0 } ?: portraitW
            val landscapeH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
                ?.takeIf { it > 0 } ?: portraitH

            val finalViews = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val reportedSizes = extractReportedSizes(options)
                val sizeMap = linkedMapOf<SizeF, RemoteViews>()
                if (reportedSizes.isNotEmpty()) {
                    for (size in reportedSizes.take(12)) {
                        sizeMap[size] = buildSizedRemoteViews(
                            context = context,
                            widthDp = size.width,
                            heightDp = size.height,
                            settings = settings,
                            widgetTheme = widgetTheme
                        )
                    }
                } else {
                    for (bucket in RESPONSIVE_SIZE_BUCKETS) {
                        sizeMap[bucket] = buildSizedRemoteViews(
                            context = context,
                            widthDp = bucket.width,
                            heightDp = bucket.height,
                            settings = settings,
                            widgetTheme = widgetTheme
                        )
                    }
                    val pSize = SizeF(portraitW.toFloat(), portraitH.toFloat())
                    val lSize = SizeF(landscapeW.toFloat(), landscapeH.toFloat())
                    if (!sizeMap.containsKey(pSize)) {
                        sizeMap[pSize] = buildSizedRemoteViews(
                            context = context,
                            widthDp = pSize.width,
                            heightDp = pSize.height,
                            settings = settings,
                            widgetTheme = widgetTheme
                        )
                    }
                    if (!sizeMap.containsKey(lSize)) {
                        sizeMap[lSize] = buildSizedRemoteViews(
                            context = context,
                            widthDp = lSize.width,
                            heightDp = lSize.height,
                            settings = settings,
                            widgetTheme = widgetTheme
                        )
                    }
                }
                RemoteViews(sizeMap)
            } else {
                val portraitViews = buildSizedRemoteViews(
                    context = context,
                    widthDp = portraitW.toFloat(),
                    heightDp = portraitH.toFloat(),
                    settings = settings,
                    widgetTheme = widgetTheme
                )
                if (landscapeW != portraitW || landscapeH != portraitH) {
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

            val showDate = (settings?.showDate ?: true) && heightDp >= 82f && widthDp >= 145f
            views.setViewVisibility(
                R.id.widget_date,
                if (showDate) View.VISIBLE else View.GONE
            )

            // Adaptive padding and strictly bounded card geometry for every screen size (tiny 2x1 -> tablet)
            val padXDp = (widthDp * 0.04f).coerceIn(4f, 18f)
            val padYDp = (heightDp * 0.05f).coerceIn(3f, 16f)
            val availW = (widthDp - padXDp * 2f).coerceAtLeast(72f)
            val availH = (heightDp - padYDp * 2f).coerceAtLeast(36f)

            val dateSpaceDp = if (showDate) (availH * 0.20f).coerceIn(14f, 28f) else 0f
            val cardsAvailH = (availH - dateSpaceDp).coerceAtLeast(34f)

            // Account for exact colon width (2 * margin + dot <= 0.26 * cardW) so cards never overflow horizontally
            val maxCardWByWidth = availW / 2.30f
            val cardH = min(cardsAvailH, maxCardWByWidth * 1.12f).coerceIn(34f, 220f)
            val cardW = min(maxCardWByWidth, cardH * 1.18f).coerceIn(36f, 240f)
            val minCardDim = min(cardW, cardH)

            val digitSizeDp = min(cardH * 0.65f, cardW * 0.64f).coerceIn(20f, 130f)
            val ampmSizeDp = (minCardDim * 0.115f).coerceIn(6.5f, 15.5f)
            val ampmMarginX = (cardW * 0.068f).coerceIn(3f, 12f)
            val ampmMarginY = (cardH * 0.058f).coerceIn(2.5f, 10f)
            val colonMarginX = (minCardDim * 0.085f).coerceIn(3f, 16f)
            val dotSizeDp = (minCardDim * 0.070f).coerceIn(3.5f, 12f)
            val dotGapDp = (minCardDim * 0.105f).coerceIn(4f, 18f)
            val seamHeightDp = (cardH * 0.017f).coerceIn(1f, 3f)
            val dateSizeDp = (minCardDim * 0.12f).coerceIn(8f, 15.5f)
            val dateTopMarginDp = if (showDate) {
                (dateSpaceDp - dateSizeDp * 1.15f).coerceIn(2f, 11f)
            } else {
                0f
            }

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
                views.setViewLayoutWidth(R.id.widget_card_hour, cardW, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutHeight(R.id.widget_card_hour, cardH, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutWidth(R.id.widget_card_minute, cardW, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutHeight(R.id.widget_card_minute, cardH, TypedValue.COMPLEX_UNIT_DIP)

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
