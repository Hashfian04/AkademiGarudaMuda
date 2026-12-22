package id.akademigaruda.app.utils;

import android.app.Activity;
import android.content.Intent;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import id.akademigaruda.app.R;
import id.akademigaruda.app.firebase.FirebaseAuthHelper;
import id.akademigaruda.app.model.User;
import id.akademigaruda.app.ui.admin.DashboardAdminActivity;
import id.akademigaruda.app.ui.auth.LoginActivity;
import id.akademigaruda.app.ui.pelatih.DashboardPelatihActivity;
import id.akademigaruda.app.ui.pemain.BerandaPemainOrtuActivity;

/**
 * Mengatur pengalihan layar berdasarkan role Firebase Firestore & proses logout.
 */
public final class RoleRouter {

    private RoleRouter() {
    }

    public static boolean routeByRole(Activity activity, String role) {
        if (role == null) return false;
        Intent intent;
        switch (role.trim().toLowerCase()) {
            case User.ROLE_ADMIN:
                intent = new Intent(activity, DashboardAdminActivity.class);
                break;
            case User.ROLE_PELATIH:
                intent = new Intent(activity, DashboardPelatihActivity.class);
                break;
            case User.ROLE_PEMAIN:
            case User.ROLE_ORTU:
                intent = new Intent(activity, BerandaPemainOrtuActivity.class);
                break;
            default:
                return false;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
        return true;
    }

    public static void showLogoutDialog(Activity activity) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_confirm)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_logout, (dialog, which) -> {
                    FirebaseAuthHelper.signOut();
                    new SessionManager(activity).clear();
                    Intent intent = new Intent(activity, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    activity.startActivity(intent);
                    activity.finish();
                })
                .show();
    }
}
