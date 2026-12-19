/*
 * Copyright (C) 2023-2024 the risingOS Android Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.infinity.suite.fragments;

import android.content.Context;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.TextUtils;
import androidx.preference.ListPreference;
import com.infinity.support.colorpicker.ColorPickerPreference;
import com.android.settings.display.TopLevelWallpaperPreferenceController;
import android.os.Bundle;

import androidx.preference.Preference;

import com.android.internal.logging.nano.MetricsProto;
import com.infinity.suite.utils.SystemUtils;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

import com.infinity.support.preferences.CustomSeekBarPreference;

import java.util.List;

@SearchIndexable
public class Wallpaper extends SettingsPreferenceFragment
            implements Preference.OnPreferenceChangeListener {

    public static final String TAG = "Wallpaper";

    private static final String KEY_CLOCK_COLOR_MODE = "lock_screen_custom_clock_color_mode";
    private static final String KEY_CLOCK_CUSTOM_COLOR = "lock_screen_custom_clock_custom_color";
    private static final String COLOR_MODE_CUSTOM = "custom";
    private ListPreference mClockColorMode;
    private ColorPickerPreference mClockCustomColor;
    private Preference mBlurWpPref;
    private Preference mDimPref;
    private Preference mDimLvlPref;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        addPreferencesFromResource(R.xml.wallpaper_styles);
        Preference picker = findPreference("fluid_wallpaper_picker");
        picker.setOnPreferenceClickListener(pref -> {
            new TopLevelWallpaperPreferenceController(requireContext(), "top_level_wallpaper")
                    .launchPicker(requireContext());
            return true;
        });
        mClockCustomColor = findPreference(KEY_CLOCK_CUSTOM_COLOR);
        initClockCustomColorPreference();

        mClockColorMode = findPreference(KEY_CLOCK_COLOR_MODE);
        if (mClockColorMode != null) {
            String colorMode = Settings.Secure.getStringForUser(
                    getContext().getContentResolver(),
                    KEY_CLOCK_COLOR_MODE,
                    UserHandle.USER_CURRENT);
            if (TextUtils.isEmpty(colorMode)) {
                colorMode = mClockColorMode.getValue();
            }
            if (TextUtils.isEmpty(colorMode)) {
                colorMode = "default";
            }
            mClockColorMode.setValue(colorMode);
            mClockColorMode.setOnPreferenceChangeListener(this);
            updateCustomColorPickerVisibility(colorMode);
        }

        mBlurWpPref = findPreference("persist.sys.wallpaper.blur_enabled");
        mBlurWpPref.setOnPreferenceChangeListener(this);
        mDimPref = findPreference("persist.sys.wallpaper.dim_enabled");
        mDimPref.setOnPreferenceChangeListener(this);
        mDimLvlPref = findPreference("persist.sys.wallpaper.dim_level");
        mDimLvlPref.setOnPreferenceChangeListener(this);
    }

    private void initClockCustomColorPreference() {
        if (mClockCustomColor == null) {
            return;
        }

        int currentColor = Settings.Secure.getIntForUser(
                getContext().getContentResolver(),
                KEY_CLOCK_CUSTOM_COLOR,
                0xFFFFFFFF,
                UserHandle.USER_CURRENT);
        mClockCustomColor.setNewPreviewColor(currentColor);
        mClockCustomColor.setSummary(String.format("#%08x", currentColor));
        mClockCustomColor.setOnPreferenceChangeListener(this);
    }

    private void updateCustomColorPickerVisibility(String colorMode) {
        if (mClockCustomColor != null) {
            mClockCustomColor.setVisible(COLOR_MODE_CUSTOM.equals(colorMode));
        }
    }

    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (preference == mBlurWpPref
                || preference == mDimPref
                || preference == mDimLvlPref) {
          if (preference == mDimLvlPref) {
              android.os.SystemProperties.set("persist.sys.wallpaper.dim_level", newValue.toString());
          }
          SystemUtils.showSystemUiRestartDialog(getContext());
          return true;
        } else if (preference == mClockColorMode) {
            updateCustomColorPickerVisibility((String) newValue);
            return true;
        } else if (preference == mClockCustomColor) {
            String hex = ColorPickerPreference.convertToARGB(
                    Integer.valueOf(String.valueOf(newValue)));
            preference.setSummary(hex);
            Settings.Secure.putIntForUser(
                    getContext().getContentResolver(),
                    KEY_CLOCK_CUSTOM_COLOR,
                    ColorPickerPreference.convertToColorInt(hex),
                    UserHandle.USER_CURRENT);
            return true;
        }
        return false;
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.INFINITY;
    }

    /**
     * For search
     */
    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.wallpaper_styles) {

                @Override
                public List<String> getNonIndexableKeys(Context context) {
                    List<String> keys = super.getNonIndexableKeys(context);

                    return keys;
                }
            };
}
