/*
 * Copyright 2025-2026 AxionOS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.launcher3.settings.compose

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.android.axion.compose.color.ColorPickerDialog
import com.android.axion.compose.preferences.ClickablePreference
import com.android.axion.compose.preferences.ListPreference
import com.android.axion.compose.preferences.PreferenceGroup
import com.android.launcher3.AxWorkspaceGesturePrefs
import com.android.launcher3.Flags
import com.android.launcher3.LauncherPrefs
import com.android.launcher3.LauncherPrefsExt
import com.android.launcher3.R
import com.android.launcher3.display.DisplayController
import com.android.launcher3.graphics.DockBackgroundStyle

@Composable
internal fun HomeScreen(
    activity: Activity,
    onNavigate: (String) -> Unit,
) {
    val showRotation = remember { shouldShowRotationPreference(activity) }
    val googleSearchVisible = rememberPackageEnabled(SEARCH_PACKAGE)
    val showDock = rememberLauncherPreference(LauncherPrefsExt.WORKSPACE_SHOW_DOCK)
    val showDockBackground = rememberLauncherPreference(LauncherPrefsExt.WORKSPACE_DOCK_BACKGROUND)
    val dockStyle = rememberLauncherPreference(LauncherPrefsExt.WORKSPACE_DOCK_STYLE)
    val dockColorSource = rememberLauncherPreference(LauncherPrefsExt.WORKSPACE_DOCK_COLOR_SOURCE)
    val dockColor = rememberLauncherPreference(LauncherPrefsExt.WORKSPACE_DOCK_COLOR)
    val context = LocalContext.current
    var pickerVisible by remember { mutableStateOf(false) }

    if (pickerVisible) {
        ColorPickerDialog(
            initialColor = Color(DockBackgroundStyle.customColorOrFallback(context)),
            title = stringResource(R.string.home_dock_color_title),
            onDismiss = { pickerVisible = false },
            onColorSelected = { color ->
                dockColor.onChange(color.toArgb())
                dockColorSource.onChange(DockBackgroundStyle.COLOR_SOURCE_CUSTOM)
                pickerVisible = false
            },
        )
    }

    PreferenceGroup(title = stringResource(R.string.home_settings_layout_category)) {
        item {
            CategoryPreference(
                titleRes = R.string.home_grid_title,
                summaryRes = R.string.home_grid_summary,
                onClick = { onNavigate(HomeSettingsRoutes.HOME_GRID) },
            )
        }
    }
    PreferenceGroup(title = stringResource(R.string.home_settings_dock_category)) {
        item {
            BooleanPreference(
                item = LauncherPrefsExt.WORKSPACE_SHOW_DOCK,
                titleRes = R.string.home_show_dock_title,
                summaryRes = R.string.home_show_dock_summary,
            )
        }
        if (showDock.value) {
            item {
                BooleanPreference(
                    item = LauncherPrefsExt.WORKSPACE_DOCK_BACKGROUND,
                    titleRes = R.string.home_dock_background_title,
                    summaryRes = R.string.home_dock_background_summary,
                )
            }
            if (showDockBackground.value) {
                item {
                    ListPreference(
                        title = stringResource(R.string.home_dock_style_title),
                        options = listOf(
                            DockBackgroundStyle.STYLE_BLUR to
                                stringResource(R.string.home_dock_style_blur),
                            DockBackgroundStyle.STYLE_SOLID to
                                stringResource(R.string.home_dock_style_solid),
                        ),
                        value = dockStyle.value,
                        onValueChange = dockStyle.onChange,
                    )
                }
                item {
                    ListPreference(
                        title = stringResource(R.string.home_dock_color_title),
                        options = listOf(
                            DockBackgroundStyle.COLOR_SOURCE_MONET to
                                stringResource(R.string.home_dock_color_monet),
                            DockBackgroundStyle.COLOR_SOURCE_CUSTOM to
                                stringResource(R.string.home_dock_color_custom),
                        ),
                        value = dockColorSource.value,
                        onValueChange = { source ->
                            dockColorSource.onChange(source)
                            if (source == DockBackgroundStyle.COLOR_SOURCE_CUSTOM) {
                                pickerVisible = true
                            }
                        },
                    )
                }
                if (dockColorSource.value == DockBackgroundStyle.COLOR_SOURCE_MONET) {
                    item {
                        BooleanPreference(
                            item = LauncherPrefsExt.WORKSPACE_DOCK_MATCH_DRAWER,
                            titleRes = R.string.home_dock_match_drawer_title,
                            summaryRes = R.string.home_dock_match_drawer_summary,
                        )
                    }
                }
                if (dockColorSource.value == DockBackgroundStyle.COLOR_SOURCE_CUSTOM) {
                    item {
                        ClickablePreference(
                            title = stringResource(R.string.home_dock_custom_color_title),
                            summary = String.format(
                                "#%06X",
                                0xFFFFFF and DockBackgroundStyle.customColorOrFallback(context),
                            ),
                            onClick = { pickerVisible = true },
                        )
                    }
                }
                item {
                    IntSliderPreference(
                        item = LauncherPrefsExt.WORKSPACE_DOCK_OPACITY,
                        titleRes = R.string.home_dock_opacity_title,
                        min = DockBackgroundStyle.MIN_OPACITY,
                        max = DockBackgroundStyle.MAX_OPACITY,
                        defaultValue = DockBackgroundStyle.DEFAULT_OPACITY,
                        interval = 1,
                        valueLabel = { stringResource(R.string.home_settings_percent_value, it) },
                    )
                }
                item {
                    IntSliderPreference(
                        item = LauncherPrefsExt.WORKSPACE_DOCK_RADIUS,
                        titleRes = R.string.home_dock_radius_title,
                        min = DockBackgroundStyle.MIN_RADIUS_DP,
                        max = DockBackgroundStyle.MAX_RADIUS_DP,
                        defaultValue = DockBackgroundStyle.DEFAULT_RADIUS_DP,
                        interval = 1,
                        valueLabel = { stringResource(R.string.home_dock_radius_value, it) },
                    )
                }
                item {
                    BooleanPreference(
                        item = LauncherPrefsExt.WORKSPACE_DOCK_BORDER,
                        titleRes = R.string.home_dock_border_title,
                        summaryRes = R.string.home_dock_border_summary,
                    )
                }
            }
        }
    }
    PreferenceGroup(title = stringResource(R.string.home_settings_labels_category)) {
        item {
            PercentSliderPreference(
                item = LauncherPrefsExt.WORKSPACE_ICON_SCALE,
                titleRes = R.string.home_icon_size_title,
            )
        }
        item {
            BooleanPreference(
                item = LauncherPrefsExt.SHOW_DESKTOP_LABELS,
                titleRes = R.string.desktop_show_labels,
            )
        }
        item {
            PercentSliderPreference(
                item = LauncherPrefsExt.WORKSPACE_LABEL_SCALE,
                titleRes = R.string.home_label_size_title,
            )
        }
    }
    PreferenceGroup(title = stringResource(R.string.home_settings_style_category)) {
        item {
            BooleanPreference(
                item = LauncherPrefsExt.WORKSPACE_WALLPAPER_SCROLLING,
                titleRes = R.string.home_wallpaper_scrolling_title,
            )
        }
        item {
            BooleanPreference(
                item = LauncherPrefsExt.DISABLE_WALLPAPER_ZOOM,
                titleRes = R.string.pref_disable_wallpaper_zoom_title,
                summaryRes = R.string.pref_disable_wallpaper_zoom_summary,
            )
        }
        item {
            BooleanPreference(
                item = LauncherPrefsExt.WORKSPACE_SHOW_TOP_SHADOW,
                titleRes = R.string.home_top_bar_shadow_title,
            )
        }
    }
    PreferenceGroup(title = stringResource(R.string.widget_button_text)) {
        item {
            BooleanPreference(
                item = LauncherPrefsExt.WORKSPACE_ROUNDED_WIDGETS,
                titleRes = R.string.home_widgets_rounded_title,
                summaryRes = R.string.home_widgets_rounded_summary,
            )
        }
        item {
            BooleanPreference(
                item = LauncherPrefsExt.WORKSPACE_ALLOW_WIDGET_OVERLAP,
                titleRes = R.string.home_widgets_overlap_title,
                summaryRes = R.string.home_widgets_overlap_summary,
            )
        }
        item {
            BooleanPreference(
                item = LauncherPrefsExt.WORKSPACE_WIDGET_UNLIMITED_SIZE,
                titleRes = R.string.home_widgets_unlimited_size_title,
                summaryRes = R.string.home_widgets_unlimited_size_summary,
            )
        }
        item {
            BooleanPreference(
                item = LauncherPrefsExt.WORKSPACE_FORCE_WIDGET_RESIZE,
                titleRes = R.string.home_widgets_force_resize_title,
                summaryRes = R.string.home_widgets_force_resize_summary,
            )
        }
    }
    PreferenceGroup(title = stringResource(R.string.home_settings_gestures_category)) {
        item {
            DoubleTapActionPreference()
        }
    }
    PreferenceGroup(title = stringResource(R.string.home_settings_behavior_category)) {
        item {
            BooleanPreference(
                item = LauncherPrefsExt.WORKSPACE_LOCK,
                titleRes = R.string.settings_lock_layout_title,
                summaryOnRes = R.string.settings_lock_layout_summary_on,
                summaryOffRes = R.string.settings_lock_layout_summary_off,
            )
        }
        item {
            BooleanPreference(
                item = LauncherPrefsExt.ADD_ICON_TO_HOME,
                titleRes = R.string.auto_add_shortcuts_label,
                summaryRes = R.string.auto_add_shortcuts_description,
            )
        }
        if (googleSearchVisible) {
            item {
                BooleanPreference(
                    item = LauncherPrefsExt.ENABLE_MINUS_ONE,
                    titleRes = R.string.title_show_google_app,
                    summaryRes = R.string.pref_show_google_now_summary,
                )
            }
        }
        if (showRotation) {
            item {
                BooleanPreference(
                    item = LauncherPrefs.ALLOW_ROTATION,
                    titleRes = R.string.allow_rotation_title,
                    summaryRes = R.string.allow_rotation_desc,
                )
            }
        }
    }
}

@Composable
private fun DoubleTapActionPreference() {
    val actionPreference = rememberLauncherPreference(LauncherPrefsExt.WORKSPACE_DOUBLE_TAP_ACTION)
    val sleepPreference = rememberLauncherPreference(LauncherPrefsExt.SLEEP_GESTURE)
    val storedAction = if (actionPreference.value == AxWorkspaceGesturePrefs.ACTION_NONE ||
        actionPreference.value == AxWorkspaceGesturePrefs.ACTION_SLEEP) {
        actionPreference.value
    } else {
        AxWorkspaceGesturePrefs.ACTION_NONE
    }
    val value = when {
        sleepPreference.value ->
            AxWorkspaceGesturePrefs.ACTION_SLEEP
        storedAction == AxWorkspaceGesturePrefs.ACTION_SLEEP ->
            AxWorkspaceGesturePrefs.ACTION_NONE
        else -> storedAction
    }
    ListPreference(
        title = stringResource(R.string.home_double_tap_action_title),
        options = listOf(
            AxWorkspaceGesturePrefs.ACTION_NONE to
                stringResource(R.string.home_double_tap_action_none),
            AxWorkspaceGesturePrefs.ACTION_SLEEP to
                stringResource(R.string.home_double_tap_action_sleep),
        ),
        value = value,
        onValueChange = {
            actionPreference.onChange(it)
            sleepPreference.onChange(it == AxWorkspaceGesturePrefs.ACTION_SLEEP)
        },
    )
}

private fun shouldShowRotationPreference(context: Context): Boolean {
    val info = DisplayController.INSTANCE.get(context).info
    if (Flags.oneGridSpecs() && !context.resources.getBoolean(R.bool.config_allowRotation)) {
        return false
    }
    if (info.isLargeScreen(info.realBounds)) {
        return false
    }
    return true
}
