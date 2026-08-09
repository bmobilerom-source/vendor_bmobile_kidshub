package com.bmobile.kidshub.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.bmobile.kidshub.FeatureLauncher;
import com.bmobile.kidshub.PermissionToggles;
import com.bmobile.kidshub.R;
import com.google.android.material.appbar.MaterialToolbar;

/** Family permission toggles + link-outs. */
public class PermissionsActivity extends AppCompatActivity {

    private SwitchCompat mFmd;
    private SwitchCompat mWhitelist;
    private SwitchCompat mAurora;
    private SwitchCompat mUsb;
    private SwitchCompat mHideNotif;
    private SwitchCompat mGameZoneLauncher;
    private SwitchCompat mWorkingSpaceLauncher;
    private ActivityResultLauncher<Intent> mFmdGrantLauncher;
    private boolean mUpdatingUi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_permissions);

        mFmdGrantLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    refresh();
                    if (result.getResultCode() != RESULT_OK) {
                        toast(R.string.err_fmd_toggle);
                    }
                });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.permissionsRoot),
                (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(v.getPaddingLeft(), bars.top,
                            v.getPaddingRight(), bars.bottom);
                    return insets;
                });

        MaterialToolbar toolbar = findViewById(R.id.permissionsToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        LottieAnimationView lottie = findViewById(R.id.permissionsLottie);
        if (lottie != null) {
            lottie.playAnimation();
        }

        mFmd = findViewById(R.id.toggleFmd);
        mWhitelist = findViewById(R.id.toggleInstallWhitelist);
        mAurora = findViewById(R.id.toggleAurora);
        mUsb = findViewById(R.id.toggleBlockUsb);
        mHideNotif = findViewById(R.id.toggleHideNotif);
        mGameZoneLauncher = findViewById(R.id.toggleGameZoneLauncher);
        mWorkingSpaceLauncher = findViewById(R.id.toggleWorkingSpaceLauncher);

        findViewById(R.id.rowOverlay).setOnClickListener(v ->
                FeatureLauncher.launch(this, FeatureLauncher.Feature.OVERLAY_APPS));
        findViewById(R.id.rowOpeningLinks).setOnClickListener(v ->
                FeatureLauncher.launch(this, FeatureLauncher.Feature.OPENING_LINKS));

        bindToggle(mFmd, checked -> {
            if (!PermissionToggles.isFmdInstalled(this)) {
                toast(R.string.err_fmd);
                return false;
            }
            if (PermissionToggles.setFmdSecureSettingsGranted(this, checked)) {
                return true;
            }
            // Fallback: Settings privileged bridge
            try {
                mFmdGrantLauncher.launch(PermissionToggles.fmdGrantIntent(checked));
                return true; // refresh() after result
            } catch (Exception e) {
                toast(R.string.err_fmd_toggle);
                return false;
            }
        });

        bindToggle(mWhitelist, checked ->
                PermissionToggles.setInstallWhitelistEnabled(this, checked)
                        || toastFail(R.string.err_perm_write));

        bindToggle(mAurora, checked -> {
            if (!PermissionToggles.isAuroraInstalled(this)) {
                toast(R.string.err_aurora);
                return false;
            }
            if (!PermissionToggles.setAuroraGrantEnabled(this, checked)) {
                toast(R.string.err_aurora_toggle);
                return false;
            }
            toast(checked ? R.string.aurora_grant_on : R.string.aurora_grant_off);
            return true;
        });

        bindToggle(mUsb, checked ->
                PermissionToggles.setBlockUsbPopupEnabled(this, checked)
                        || toastFail(R.string.err_perm_write));

        bindToggle(mHideNotif, checked ->
                PermissionToggles.setHideNotificationsEnabled(this, checked)
                        || toastFail(R.string.err_perm_write));

        bindToggle(mGameZoneLauncher, checked -> {
            if (!PermissionToggles.isGameZoneInstalled(this)) {
                toast(R.string.err_game_zone);
                return false;
            }
            return PermissionToggles.setGameZoneLauncherShown(this, checked)
                    || toastFail(R.string.err_perm_write);
        });

        bindToggle(mWorkingSpaceLauncher, checked -> {
            if (!PermissionToggles.isWorkingSpaceInstalled(this)) {
                toast(R.string.err_working_space);
                return false;
            }
            return PermissionToggles.setWorkingSpaceLauncherShown(this, checked)
                    || toastFail(R.string.err_perm_write);
        });

        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private interface ToggleAction {
        /** @return true if the new checked state should stick */
        boolean apply(boolean checked);
    }

    private void bindToggle(SwitchCompat sw, ToggleAction action) {
        sw.setOnCheckedChangeListener((button, checked) -> {
            if (mUpdatingUi) {
                return;
            }
            if (!action.apply(checked)) {
                mUpdatingUi = true;
                button.setChecked(!checked);
                mUpdatingUi = false;
            }
        });
    }

    private boolean toastFail(int res) {
        toast(res);
        return false;
    }

    private void refresh() {
        mUpdatingUi = true;
        try {
            boolean fmdInstalled = PermissionToggles.isFmdInstalled(this);
            mFmd.setEnabled(fmdInstalled);
            mFmd.setChecked(fmdInstalled && PermissionToggles.isFmdSecureSettingsGranted(this));

            mWhitelist.setChecked(PermissionToggles.isInstallWhitelistEnabled(this));

            boolean auroraInstalled = PermissionToggles.isAuroraInstalled(this);
            mAurora.setEnabled(auroraInstalled);
            mAurora.setChecked(auroraInstalled && PermissionToggles.isAuroraGrantEnabled(this));

            mUsb.setChecked(PermissionToggles.isBlockUsbPopupEnabled(this));
            mHideNotif.setChecked(PermissionToggles.isHideNotificationsEnabled(this));

            boolean gameZoneInstalled = PermissionToggles.isGameZoneInstalled(this);
            mGameZoneLauncher.setEnabled(gameZoneInstalled);
            mGameZoneLauncher.setChecked(gameZoneInstalled
                    && PermissionToggles.isGameZoneLauncherShown(this));

            boolean workingSpaceInstalled = PermissionToggles.isWorkingSpaceInstalled(this);
            mWorkingSpaceLauncher.setEnabled(workingSpaceInstalled);
            mWorkingSpaceLauncher.setChecked(workingSpaceInstalled
                    && PermissionToggles.isWorkingSpaceLauncherShown(this));
        } finally {
            mUpdatingUi = false;
        }
    }

    private void toast(int res) {
        Toast.makeText(this, res, Toast.LENGTH_SHORT).show();
    }
}
