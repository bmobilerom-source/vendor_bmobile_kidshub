package com.bmobile.kidshub.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.bmobile.kidshub.FeatureLauncher;
import com.bmobile.kidshub.FeatureLauncher.Feature;
import com.bmobile.kidshub.R;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Kids Hub home. */
public class HomeActivity extends AppCompatActivity {

    private static final HubRow[] HUB_ROWS = new HubRow[] {
            new HubRow(R.string.row_duress, Feature.DURESS),
            new HubRow(R.string.row_password_lock, Feature.PASSWORD_LOCK),
            new HubRow(R.string.row_accounts, Feature.ACCOUNTS),
            new HubRow(R.string.row_default_apps, Feature.DEFAULT_APPS),
            new HubRow(R.string.row_fmd, Feature.FMD),
            new HubRow(R.string.row_safe_alert, Feature.SAFE_ALERT),
            // Working Space / Game Zone / Journal: not listed — use Permissions or Settings.
            new HubRow(R.string.row_app_security, Feature.APP_SECURITY),
            new HubRow(R.string.row_permissions, Feature.PERMISSIONS),
    };

    private List<HubRow> mSortedRows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_home);

        View root = findViewById(R.id.homeRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), bars.top + dp(12),
                    v.getPaddingRight(), bars.bottom + dp(8));
            return insets;
        });

        LottieAnimationView lottie = findViewById(R.id.heroLottie);
        if (lottie != null) {
            lottie.playAnimation();
        }

        bind(R.id.funTimeBanner, Feature.FRAMEWORK_MICROG);
        bind(R.id.storeAction, Feature.STORE);
        bind(R.id.chatAction, Feature.CHAT);
        bind(R.id.systemAiAction, Feature.SYSTEM_AI);
        bind(R.id.dashboardAction, Feature.DASHBOARD);
        bind(R.id.bmobileFxAction, Feature.BMOBILE_FX);
        bind(R.id.zenithAction, Feature.ZENITH);

        mSortedRows = sortedHubRows();

        RecyclerView list = findViewById(R.id.hubFeatureList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setNestedScrollingEnabled(false);
        list.setAdapter(new HubAdapter());
    }

    private List<HubRow> sortedHubRows() {
        List<HubRow> rows = new ArrayList<>(Arrays.asList(HUB_ROWS));
        final Collator collator = Collator.getInstance(Locale.getDefault());
        collator.setStrength(Collator.PRIMARY);
        rows.sort((a, b) -> collator.compare(getString(a.titleRes), getString(b.titleRes)));
        return rows;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void bind(int id, Feature feature) {
        View v = findViewById(id);
        if (v != null) {
            v.setOnClickListener(view -> FeatureLauncher.launch(this, feature));
        }
    }

    private static final class HubRow {
        final int titleRes;
        final Feature feature;

        HubRow(int titleRes, Feature feature) {
            this.titleRes = titleRes;
            this.feature = feature;
        }
    }

    private final class HubAdapter extends RecyclerView.Adapter<HubAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_hub_feature, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            HubRow row = mSortedRows.get(position);
            holder.title.setText(row.titleRes);
            holder.itemView.setOnClickListener(v ->
                    FeatureLauncher.launch(HomeActivity.this, row.feature));
        }

        @Override
        public int getItemCount() {
            return mSortedRows.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final TextView title;

            VH(@NonNull View itemView) {
                super(itemView);
                title = itemView.findViewById(R.id.featureTitle);
            }
        }
    }
}
