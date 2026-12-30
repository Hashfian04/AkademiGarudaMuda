package id.akademigaruda.app.utils;

import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BottomNavHelper {

    /**
     * Slices & scales the center item (Beranda) to make it slightly larger than other icons.
     */
    public static void setupBottomNav(BottomNavigationView bottomNav) {
        if (bottomNav == null) return;

        bottomNav.post(() -> {
            try {
                View menuView = bottomNav.getChildAt(0);
                if (menuView instanceof ViewGroup) {
                    ViewGroup vg = (ViewGroup) menuView;
                    int count = vg.getChildCount();
                    if (count > 0) {
                        int centerIndex = count / 2; // Index 2 for 5 items, Index 1 for 3 items
                        View itemView = vg.getChildAt(centerIndex);
                        if (itemView != null) {
                            View iconContainer = itemView.findViewById(
                                    com.google.android.material.R.id.navigation_bar_item_icon_container);
                            if (iconContainer != null) {
                                iconContainer.setScaleX(1.30f);
                                iconContainer.setScaleY(1.30f);
                            } else {
                                View iconView = itemView.findViewById(android.R.id.icon);
                                if (iconView != null) {
                                    iconView.setScaleX(1.30f);
                                    iconView.setScaleY(1.30f);
                                }
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
                // Ignore any layout animation edge case
            }
        });
    }
}
