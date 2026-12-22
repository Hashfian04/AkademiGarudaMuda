package id.akademigaruda.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import id.akademigaruda.app.model.User;

public class SessionManager {

    private static final String PREF_NAME = "garuda_muda_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_NAMA = "nama";
    private static final String KEY_ROLE = "role";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveUser(User user) {
        if (user == null) return;
        prefs.edit()
                .putString(KEY_USER_ID, user.getId())
                .putString(KEY_EMAIL, user.getEmail())
                .putString(KEY_NAMA, user.getNama())
                .putString(KEY_ROLE, user.getRole())
                .apply();
    }

    public User getUser() {
        String id = prefs.getString(KEY_USER_ID, null);
        String role = prefs.getString(KEY_ROLE, null);
        if (id == null || role == null) return null;
        return new User(
                id,
                prefs.getString(KEY_EMAIL, ""),
                prefs.getString(KEY_NAMA, ""),
                role
        );
    }

    public String getUserId() {
        return prefs.getString(KEY_USER_ID, "");
    }

    public String getNama() {
        return prefs.getString(KEY_NAMA, "");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "");
    }

    public boolean isAdmin() {
        return User.ROLE_ADMIN.equalsIgnoreCase(getRole());
    }

    public boolean isPelatih() {
        return User.ROLE_PELATIH.equalsIgnoreCase(getRole());
    }

    public boolean isOrtu() {
        return User.ROLE_ORTU.equalsIgnoreCase(getRole());
    }

    public boolean isPemain() {
        return User.ROLE_PEMAIN.equalsIgnoreCase(getRole());
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
