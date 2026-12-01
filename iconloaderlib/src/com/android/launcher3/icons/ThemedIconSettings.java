/*
 * SPDX-FileCopyrightText: 2026 Lunaris-AOSP
 * SPDX-FileCopyrightText: 2026 The PenguinOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.launcher3.icons;

import android.content.Context;
import android.content.res.Configuration;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Themed icon customization: color presets and glyph scale, stored in secure settings. Nothing
 * changes until the user turns on {@link #KEY_THEMED_ICONS}.
 */
public final class ThemedIconSettings {

    public static final String KEY_ICON_SCALE = "themed_icon_scale";
    public static final String KEY_BACKGROUND_COLOR = "themed_icon_background_color";
    public static final String KEY_FOREGROUND_COLOR = "themed_icon_foreground_color";
    public static final String KEY_COLOR_PRESET = "themed_icon_color_preset";
    public static final String KEY_THEMED_ICONS = "themed_icons";

    /** Neutral background with an accent glyph, the look themed icons had before. */
    public static final String COLOR_PRESET_AXICONS = "axicons";
    public static final String COLOR_PRESET_AOSP = "aosp";
    public static final String COLOR_PRESET_CUSTOM = "custom";

    public static final int DEFAULT_ICON_SCALE = 100;
    public static final int MIN_ICON_SCALE = 48;
    public static final int MAX_ICON_SCALE = 100;

    private ThemedIconSettings() { }

    /** A string that changes whenever themed icons have to be drawn again. */
    @NonNull
    public static String getState(@Nullable Context context) {
        if (context == null || !isThemedIconsEnabled(context)) {
            return "";
        }
        return "," + getIconScale(context)
                + "," + getBackgroundColor(context)
                + "," + getForegroundColor(context)
                + "," + getColorPreset(context);
    }

    public static boolean isThemedIconsEnabled(@Nullable Context context) {
        return context != null && Settings.Secure.getInt(
                context.getContentResolver(), KEY_THEMED_ICONS, 0) == 1;
    }

    public static int getIconScale(@NonNull Context context) {
        if (!isThemedIconsEnabled(context)) {
            return DEFAULT_ICON_SCALE;
        }
        return clamp(Settings.Secure.getInt(
                context.getContentResolver(), KEY_ICON_SCALE, DEFAULT_ICON_SCALE),
                MIN_ICON_SCALE, MAX_ICON_SCALE);
    }

    /** Extra inset on each side of the glyph for the chosen scale, as a fraction of the size. */
    public static float getIconInsetFraction(@NonNull Context context) {
        return (1f - (getIconScale(context) / 100f)) / 2f;
    }

    public static int getBackgroundColor(@NonNull Context context) {
        String preset = getColorPreset(context);
        if (COLOR_PRESET_AOSP.equals(preset)) {
            return getAospBackgroundColor(context);
        }
        if (COLOR_PRESET_CUSTOM.equals(preset)) {
            return getColor(context, KEY_BACKGROUND_COLOR, getAxBackgroundColor(context));
        }
        return getAxBackgroundColor(context);
    }

    public static int getForegroundColor(@NonNull Context context) {
        String preset = getColorPreset(context);
        if (COLOR_PRESET_AOSP.equals(preset)) {
            return getAospForegroundColor(context);
        }
        if (COLOR_PRESET_CUSTOM.equals(preset)) {
            return getColor(context, KEY_FOREGROUND_COLOR, getAxForegroundColor(context));
        }
        return getAxForegroundColor(context);
    }

    public static int getAdaptiveBackgroundColor(@NonNull Context context) {
        String preset = getColorPreset(context);
        if (COLOR_PRESET_AXICONS.equals(preset)) {
            return context.getResources().getColor(R.color.ax_themed_icon_adaptive_background_color);
        }
        if (COLOR_PRESET_AOSP.equals(preset)) {
            return context.getResources().getColor(R.color.themed_icon_adaptive_background_color);
        }
        return getBackgroundColor(context);
    }

    public static int getAxBackgroundColor(@NonNull Context context) {
        return context.getResources().getColor(R.color.ax_themed_icon_background_color);
    }

    public static int getAxForegroundColor(@NonNull Context context) {
        return context.getResources().getColor(R.color.ax_themed_icon_color);
    }

    public static int getAospBackgroundColor(@NonNull Context context) {
        return context.getResources().getColor(R.color.themed_icon_background_color);
    }

    public static int getAospForegroundColor(@NonNull Context context) {
        return context.getResources().getColor(R.color.themed_icon_color);
    }

    /** The chosen preset. Without customization this is AOSP, the default look. */
    @NonNull
    public static String getColorPreset(@NonNull Context context) {
        if (!isThemedIconsEnabled(context)) {
            return COLOR_PRESET_AOSP;
        }
        String preset = Settings.Secure.getString(context.getContentResolver(), KEY_COLOR_PRESET);
        if (COLOR_PRESET_AXICONS.equals(preset)
                || COLOR_PRESET_AOSP.equals(preset)
                || COLOR_PRESET_CUSTOM.equals(preset)) {
            return preset;
        }
        return COLOR_PRESET_AXICONS;
    }

    private static int getColor(@NonNull Context context, @NonNull String key, int defaultColor) {
        Integer value = parseColor(Settings.Secure.getString(context.getContentResolver(), key));
        return value != null ? value : defaultColor;
    }

    @Nullable
    private static Integer parseColor(@Nullable String value) {
        try {
            return value != null ? (int) Long.parseLong(value) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** The color of [resId] in light or dark mode, whatever mode the context is in. */
    public static int getResourceColor(@NonNull Context context, int resId, boolean night) {
        Configuration configuration = new Configuration(context.getResources().getConfiguration());
        configuration.uiMode = (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                | (night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO);
        return context.createConfigurationContext(configuration).getResources().getColor(resId);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }
}
