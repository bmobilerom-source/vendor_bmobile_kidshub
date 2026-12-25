package com.bmobile.kidshub;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/**
 * Maps Kids Hub home actions onto BMobile destinations.
 * Settings fragments go through {@code KidsHubSettingsBridgeActivity}.
 */
public final class FeatureLauncher {

    private static final String TAG = "KidsHubLaunch";

    private static final String SETTINGS_PKG = "com.android.settings";
    private static final String BRIDGE =
            "com.bmobile.fragments.KidsHubSettingsBridgeActivity";
    private static final String EXTRA_FRAGMENT = "com.bmobile.kidshub.extra.FRAGMENT";
    private static final String EXTRA_TITLE = "com.bmobile.kidshub.extra.TITLE";

    public static final String FMD_PACKAGE = "de.nulide.findmydevice";
    public static final String FMD_ACTIVITY = "de.nulide.findmydevice.ui.MainActivity";

    public enum Feature {
        FRAMEWORK_MICROG,
        STORE,
        CHAT,
        SYSTEM_AI,
        DASHBOARD,
        BMOBILE_FX,
        ZENITH,
        WORKING_SPACE,
        GAME_ZONE,
        JOURNAL,
        DURESS,
        PASSWORD_LOCK,
        ACCOUNTS,
        DEFAULT_APPS,
        FMD,
        SAFE_ALERT,
        APP_SECURITY,
        PERMISSIONS,
        OVERLAY_APPS,
        OPENING_LINKS
    }

    private FeatureLauncher() {}

    public static void launch(@NonNull Context context, @NonNull Feature feature) {
        try {
            switch (feature) {
                case FRAMEWORK_MICROG:
                    launchMicroG(context);
                    break;
                case STORE:
                    launchPackage(context, "com.aurora.store", null, R.string.err_aurora);
                    break;
                case CHAT:
                    // Arcane Chat (chat.delta.lite) — same entry as Settings Your chat
                    launchComponent(context, "chat.delta.lite",
                            "org.thoughtcrime.securesms.RoutingActivity",
                            R.string.err_chat);
                    break;
                case SYSTEM_AI:
                    launchSystemAi(context);
                    break;
                case DASHBOARD:
                    launchAction(context, "com.android.settings.CUSTOM_DASHBOARD_SETTINGS",
                            R.string.err_dashboard);
                    break;
                case BMOBILE_FX:
                    launchComponent(context, "com.android.axion.axionfx",
                            "com.android.axion.axionfx.AxionFxActivity",
                            R.string.err_bmobile_fx);
                    break;
                case ZENITH:
                    launchPackage(context, "nethical.digipaws",
                            "nethical.digipaws.ui.activity.MainActivity",
                            R.string.err_zenith);
                    break;
                case WORKING_SPACE:
                    launchComponent(context, "com.bmobile.workingspace",
                            "com.bmobile.workingspace.settings.SettingsActivity",
                            R.string.err_working_space);
                    break;
                case GAME_ZONE:
                    launchGameZone(context);
                    break;
                case JOURNAL:
                    launchComponent(context, "com.demizo.daily_you",
                            "com.demizo.daily_you.MainActivity", R.string.err_journal);
                    break;
                case DURESS:
                    launchSettingsFragment(context,
                            "com.bmobile.fragments.AntiForensicSettings",
                            R.string.title_duress);
                    break;
                case PASSWORD_LOCK:
                    launchSettingsFragment(context,
                            "com.bmobile.fragments.AppLockSettings",
                            R.string.title_password_lock);
                    break;
                case ACCOUNTS:
                    launchSettingsFragment(context,
                            "com.android.settings.accounts.AccountDashboardFragment",
                            R.string.title_accounts);
                    break;
                case DEFAULT_APPS:
                    launchDefaultApps(context);
                    break;
                case FMD:
                    launchFmd(context);
                    break;
                case SAFE_ALERT:
                    launchComponent(context, "com.android.emergency",
                            "com.bmobile.safealert.ui.SafeAlertSettingsActivity",
                            R.string.err_safealert);
                    break;
                case APP_SECURITY:
                    launchSettingsFragment(context,
                            "com.android.settings.applications.specialaccess.AppSecSettings",
                            R.string.title_app_security);
                    break;
                case PERMISSIONS:
                    context.startActivity(new Intent(context,
                            com.bmobile.kidshub.ui.PermissionsActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    break;
                case OVERLAY_APPS:
                    launchOverlaySettings(context);
                    break;
                case OPENING_LINKS:
                    launchOpeningLinks(context);
                    break;
                default:
                    Toast.makeText(context, R.string.err_generic, Toast.LENGTH_SHORT).show();
                    break;
            }
        } catch (Exception e) {
            Log.e(TAG, "Launch failed: " + feature, e);
            Toast.makeText(context, R.string.err_generic, Toast.LENGTH_SHORT).show();
        }
    }

    public static boolean isFmdInstalled(@NonNull Context context) {
        try {
            context.getPackageManager().getPackageInfo(FMD_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private static void launchGameZone(Context context) {
        // Prefer launcher alias, then WelcomeActivity
        Intent alias = new Intent();
        alias.setComponent(new ComponentName("com.bmobile.gamehub",
                "com.bmobile.gamehub.ExpressiveIcon"));
        alias.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(alias);
            return;
        } catch (Exception ignored) {
        }
        launchComponent(context, "com.bmobile.gamehub",
                "com.bmobile.gamehub.WelcomeActivity", R.string.err_game_zone);
    }

    private static void launchFmd(Context context) {
        // Kids Hub "Location" opens BLocation (hosts FMD + related tools).
        launchSettingsFragment(context,
                "com.android.settings.location.BLocationSettings",
                R.string.title_fmd_location);
    }

    private static void launchOverlaySettings(Context context) {
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            launchComponent(context, SETTINGS_PKG,
                    "com.android.settings.Settings$OverlaySettingsActivity",
                    R.string.err_overlay);
        }
    }

    private static void launchOpeningLinks(Context context) {
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_DOMAIN_URLS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, R.string.err_opening_links, Toast.LENGTH_SHORT).show();
        }
    }

    private static void launchMicroG(Context context) {
        Intent settings = new Intent();
        settings.setComponent(new ComponentName("com.google.android.gms",
                "org.microg.gms.ui.SettingsActivity"));
        settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(settings);
            return;
        } catch (Exception ignored) {
        }
        launchComponent(context, "com.google.android.gms",
                "org.microg.gms.ui.MainSettingsActivity", R.string.err_microg);
    }

    private static void launchSystemAi(Context context) {
        try {
            Intent intent = new Intent("com.bmobile.action.OPEN_SYSTEM_AI_HUB");
            intent.setPackage(SETTINGS_PKG);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            launchComponent(context, SETTINGS_PKG,
                    "com.bmobile.fragments.SystemAiHubActivity", R.string.err_system_ai);
        }
    }

    private static void launchDefaultApps(Context context) {
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Default apps failed", e);
            Toast.makeText(context, R.string.err_default_apps, Toast.LENGTH_SHORT).show();
        }
    }

    private static void launchSettingsFragment(Context context, String fragment,
            @StringRes int titleRes) {
        Intent intent = new Intent();
        intent.setClassName(SETTINGS_PKG, BRIDGE);
        intent.putExtra(EXTRA_FRAGMENT, fragment);
        intent.putExtra(EXTRA_TITLE, context.getString(titleRes));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Bridge failed for " + fragment, e);
            Toast.makeText(context, R.string.err_generic, Toast.LENGTH_SHORT).show();
        }
    }

    private static void launchAction(Context context, String action, @StringRes int missingToast) {
        try {
            Intent intent = new Intent(action);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Action failed " + action, e);
            Toast.makeText(context, missingToast, Toast.LENGTH_SHORT).show();
        }
    }

    private static void launchPackage(Context context, String pkg,
            @Nullable String activityClass, @StringRes int missingToast) {
        PackageManager pm = context.getPackageManager();
        Intent intent = pm.getLaunchIntentForPackage(pkg);
        if (intent == null && activityClass != null) {
            intent = new Intent();
            intent.setClassName(pkg, activityClass);
        }
        if (intent == null) {
            Toast.makeText(context, missingToast, Toast.LENGTH_SHORT).show();
            return;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Failed package " + pkg, e);
            Toast.makeText(context, missingToast, Toast.LENGTH_SHORT).show();
        }
    }

    private static void launchComponent(Context context, String pkg, String cls,
            @StringRes int missingToast) {
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName(pkg, cls));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Failed component " + pkg + "/" + cls, e);
            Toast.makeText(context, missingToast, Toast.LENGTH_SHORT).show();
        }
    }
}
