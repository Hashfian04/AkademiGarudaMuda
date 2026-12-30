package id.akademigaruda.app.utils;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import id.akademigaruda.app.R;
import id.akademigaruda.app.ui.admin.DaftarPemainActivity;
import id.akademigaruda.app.ui.jadwal.DaftarJadwalActivity;
import id.akademigaruda.app.ui.pelatih.DashboardPelatihActivity;
import id.akademigaruda.app.ui.pelatih.InputPenilaianActivity;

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

    /**
     * Configures the coach (pelatih) bottom navigation bar with consistent tab routing.
     */
    public static void setupPelatihBottomNav(Activity activity, BottomNavigationView bottomNav, int selectedItemId) {
        if (bottomNav == null) return;
        bottomNav.setOnItemSelectedListener(null);
        if (bottomNav.getMenu().findItem(R.id.nav_pelatih_beranda) == null) {
            bottomNav.getMenu().clear();
            bottomNav.inflateMenu(R.menu.menu_bottom_pelatih);
        }
        setupBottomNav(bottomNav);
        bottomNav.setSelectedItemId(selectedItemId);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_pelatih_logout) {
                RoleRouter.showLogoutDialog(activity);
                return false;
            }
            Class<?> target = null;
            if (id == R.id.nav_pelatih_beranda) {
                target = DashboardPelatihActivity.class;
            } else if (id == R.id.nav_pelatih_pemain) {
                target = DaftarPemainActivity.class;
            } else if (id == R.id.nav_pelatih_jadwal) {
                target = DaftarJadwalActivity.class;
            } else if (id == R.id.nav_pelatih_penilaian) {
                target = InputPenilaianActivity.class;
            }
            if (target != null) {
                if (!activity.getClass().equals(target)) {
                    Intent intent = new Intent(activity, target);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    activity.startActivity(intent);
                    activity.overridePendingTransition(0, 0);
                }
                return true;
            }
            return false;
        });
    }
}
