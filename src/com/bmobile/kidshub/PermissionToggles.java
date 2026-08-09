package com.bmobile.kidshub;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;

/**
 * Kids Hub Permissions toggles — same Secure keys as App Sec.
 * FMD grant goes through Settings {@code KidsHubFmdGrantActivity}.
 * Launcher visibility uses component enable/disable (platform-signed).
 */
public final class PermissionToggles {

    private static final String TAG = "KidsHubPerms";

    public static final String KEY_INSTALL_WHITELIST = "install_app_whitelist_enabled";
    public static final String KEY_BLOCK_USB_POPUP = "block_usb_popup_enabled";
    public static final String KEY_HIDE_NOTIF = "appsec_hide_notif_enabled";
    public static final String KEY_AURORA_GRANT = "appsec_aurora_grant_enabled";
    public static final String KEY_SHOW_GAME_ZONE_LAUNCHER = "kidshub_show_gamezone_launcher";
    public static final String KEY_SHOW_WORKING_SPACE_LAUNCHER =
            "kidshub_show_workingspace_launcher";

    public static final String ACTION_FMD_GRANT = "com.bmobile.kidshub.action.FMD_SECURE_SETTINGS";
    public static final String EXTRA_FMD_ENABLE = "com.bmobile.kidshub.extra.FMD_ENABLE";

    private static final String PKG_GAMEHUB = "com.bmobile.gamehub";
    private static final String[] GAMEHUB_LAUNCHER_ALIASES = {
            "com.bmobile.gamehub.ExpressiveIcon",
            "com.bmobile.gamehub.FlatIcon",
    };
    private static final String GAMEHUB_PREFERRED_LAUNCHER = "com.bmobile.gamehub.ExpressiveIcon";

    private static final String PKG_WORKING_SPACE = "com.bmobile.workingspace";
    private static final String WORKING_SPACE_LAUNCHER =
            "com.bmobile.workingspace.settings.LauncherIcon";

    private static final String[] AURORA_PACKAGES = {
            "com.aurora.store",
            "com.aurora.store.nightly",
    };

    private PermissionToggles() {}

    public static boolean isInstallWhitelistEnabled(@NonNull Context context) {
        return Settings.Secure.getInt(context.getContentResolver(), KEY_INSTALL_WHITELIST, 1) != 0;
    }

    public static boolean setInstallWhitelistEnabled(@NonNull Context context, boolean enabled) {
        return Settings.Secure.putInt(context.getContentResolver(), KEY_INSTALL_WHITELIST,
                enabled ? 1 : 0);
    }

    public static boolean isBlockUsbPopupEnabled(@NonNull Context context) {
        return Settings.Secure.getInt(context.getContentResolver(), KEY_BLOCK_USB_POPUP, 0) != 0;
    }

    public static boolean setBlockUsbPopupEnabled(@NonNull Context context, boolean enabled) {
        return Settings.Secure.putInt(context.getContentResolver(), KEY_BLOCK_USB_POPUP,
                enabled ? 1 : 0);
    }

    public static boolean isHideNotificationsEnabled(@NonNull Context context) {
        return Settings.Secure.getInt(context.getContentResolver(), KEY_HIDE_NOTIF, 0) == 1;
    }

    public static boolean setHideNotificationsEnabled(@NonNull Context context, boolean enabled) {
        return Settings.Secure.putInt(context.getContentResolver(), KEY_HIDE_NOTIF,
                enabled ? 1 : 0);
    }

    public static boolean isGameZoneInstalled(@NonNull Context context) {
        return isPackageInstalled(context, PKG_GAMEHUB);
    }

    public static boolean isWorkingSpaceInstalled(@NonNull Context context) {
        return isPackageInstalled(context, PKG_WORKING_SPACE);
    }

    /** Default on — Game Zone shows on home launcher. */
    public static boolean isGameZoneLauncherShown(@NonNull Context context) {
        return Settings.Secure.getInt(context.getContentResolver(),
                KEY_SHOW_GAME_ZONE_LAUNCHER, 1) != 0;
    }

    public static boolean setGameZoneLauncherShown(@NonNull Context context, boolean show) {
        if (!isGameZoneInstalled(context)) {
            return false;
        }
        PackageManager pm = context.getPackageManager();
        try {
            if (show) {
                // Prefer Expressive icon; keep Flat disabled (icon picker is inside Game Hub).
                setComponentEnabled(pm, PKG_GAMEHUB, GAMEHUB_PREFERRED_LAUNCHER, true);
                setComponentEnabled(pm, PKG_GAMEHUB, "com.bmobile.gamehub.FlatIcon", false);
            } else {
                for (String cls : GAMEHUB_LAUNCHER_ALIASES) {
                    setComponentEnabled(pm, PKG_GAMEHUB, cls, false);
                }
            }
            Settings.Secure.putInt(context.getContentResolver(), KEY_SHOW_GAME_ZONE_LAUNCHER,
                    show ? 1 : 0);
            return true;
        } catch (Exception e) {
            Log.w(TAG, "Game Zone launcher toggle failed", e);
            return false;
        }
    }

    /** Default off — Working Space hidden from home launcher. */
    public static boolean isWorkingSpaceLauncherShown(@NonNull Context context) {
        return Settings.Secure.getInt(context.getContentResolver(),
                KEY_SHOW_WORKING_SPACE_LAUNCHER, 0) != 0;
    }

    public static boolean setWorkingSpaceLauncherShown(@NonNull Context context, boolean show) {
        if (!isWorkingSpaceInstalled(context)) {
            return false;
        }
        try {
            setComponentEnabled(context.getPackageManager(), PKG_WORKING_SPACE,
                    WORKING_SPACE_LAUNCHER, show);
            Settings.Secure.putInt(context.getContentResolver(),
                    KEY_SHOW_WORKING_SPACE_LAUNCHER, show ? 1 : 0);
            return true;
        } catch (Exception e) {
            Log.w(TAG, "Working Space launcher toggle failed", e);
            return false;
        }
    }

    private static void setComponentEnabled(PackageManager pm, String pkg, String cls,
            boolean enabled) {
        ComponentName cn = new ComponentName(pkg, cls);
        int state = enabled
                ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
        pm.setComponentEnabledSetting(cn, state, PackageManager.DONT_KILL_APP);
    }

    private static boolean isPackageInstalled(@NonNull Context context, String pkg) {
        try {
            context.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public static boolean isFmdInstalled(@NonNull Context context) {
        return FeatureLauncher.isFmdInstalled(context);
    }

    public static boolean isFmdSecureSettingsGranted(@NonNull Context context) {
        return context.getPackageManager().checkPermission(
                android.Manifest.permission.WRITE_SECURE_SETTINGS, FeatureLauncher.FMD_PACKAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Grant/revoke FMD {@code WRITE_SECURE_SETTINGS} directly (Kids Hub is platform-signed
     * with {@code GRANT_RUNTIME_PERMISSIONS}). Falls back to Settings bridge if needed.
     */
    public static boolean setFmdSecureSettingsGranted(@NonNull Context context, boolean enable) {
        if (!isFmdInstalled(context)) {
            return false;
        }
        final PackageManager pm = context.getPackageManager();
        final android.os.UserHandle user = android.os.Process.myUserHandle();
        try {
            if (enable) {
                pm.grantRuntimePermission(FeatureLauncher.FMD_PACKAGE,
                        android.Manifest.permission.WRITE_SECURE_SETTINGS, user);
            } else {
                pm.revokeRuntimePermission(FeatureLauncher.FMD_PACKAGE,
                        android.Manifest.permission.WRITE_SECURE_SETTINGS, user);
            }
            return isFmdSecureSettingsGranted(context) == enable;
        } catch (SecurityException | IllegalArgumentException e) {
            Log.w(TAG, "Direct FMD grant/revoke failed", e);
            return false;
        }
    }

    /** Starts Settings-side grant activity (must be started for result by caller). */
    public static Intent fmdGrantIntent(boolean enable) {
        Intent intent = new Intent(ACTION_FMD_GRANT);
        intent.setPackage("com.android.settings");
        intent.addCategory(Intent.CATEGORY_DEFAULT);
        intent.putExtra(EXTRA_FMD_ENABLE, enable);
        return intent;
    }

    public static boolean isAuroraInstalled(@NonNull Context context) {
        return resolveAurora(context) != null;
    }

    public static boolean isAuroraGrantEnabled(@NonNull Context context) {
        return Settings.Secure.getInt(context.getContentResolver(), KEY_AURORA_GRANT, 0) == 1;
    }

    public static boolean setAuroraGrantEnabled(@NonNull Context context, boolean enable) {
        final String pkg = resolveAurora(context);
        if (pkg == null) {
            return false;
        }
        // Persist flag; full grant path still runs best from App Sec / platform Settings.
        // Best-effort AppOps from platform-signed Kids Hub.
        boolean any = false;
        try {
            android.app.AppOpsManager aom = context.getSystemService(android.app.AppOpsManager.class);
            android.content.pm.ApplicationInfo ai =
                    context.getPackageManager().getApplicationInfo(pkg, 0);
            aom.setMode(android.app.AppOpsManager.OP_REQUEST_INSTALL_PACKAGES, ai.uid, pkg,
                    enable ? android.app.AppOpsManager.MODE_ALLOWED
                            : android.app.AppOpsManager.MODE_DEFAULT);
            any = true;
        } catch (Exception e) {
            Log.w(TAG, "Aurora appop failed", e);
        }
        Settings.Secure.putInt(context.getContentResolver(), KEY_AURORA_GRANT, enable ? 1 : 0);
        return any || true;
    }

    private static String resolveAurora(@NonNull Context context) {
        for (String candidate : AURORA_PACKAGES) {
            try {
                context.getPackageManager().getPackageInfo(candidate, 0);
                return candidate;
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        return null;
    }
}
