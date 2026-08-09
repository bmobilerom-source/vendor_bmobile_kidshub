package com.bmobile.kidshub;

import android.app.Application;

/**
 * Kids Hub keeps a fixed family palette (teal / coral). Monet DynamicColors are
 * intentionally not applied so branding stays consistent.
 */
public class KidsHubApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
    }
}
