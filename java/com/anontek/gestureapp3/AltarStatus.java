package com.anontek.gestureapp3;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;

import java.util.List;

/** One-line state of the circle, shared by the compass and the settings screen. */
final class AltarStatus {

    private AltarStatus() {
    }

    static boolean accessibility(Context c) {
        AccessibilityManager am = (AccessibilityManager) c.getSystemService(
                Context.ACCESSIBILITY_SERVICE);
        if (am == null) return false;
        List<AccessibilityServiceInfo> list =
                am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
        for (AccessibilityServiceInfo info : list) {
            if (info.getResolveInfo() != null
                    && info.getResolveInfo().serviceInfo != null
                    && c.getPackageName().equals(info.getResolveInfo().serviceInfo.packageName)) {
                return true;
            }
        }
        return false;
    }

    static boolean overlay(Context c) {
        return Settings.canDrawOverlays(c);
    }

    static String summary(Context c) {
        int on = (accessibility(c) ? 1 : 0) + (overlay(c) ? 1 : 0);
        if (on == 2) return "the circle is complete · draw a bound sigil anywhere";
        if (on == 0) return "the circle needs its permits · west";
        return on + " of 2 permits given · west for the rest";
    }
}
