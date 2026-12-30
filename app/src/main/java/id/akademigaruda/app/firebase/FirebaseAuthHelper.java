package id.akademigaruda.app.firebase;

import android.text.TextUtils;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import id.akademigaruda.app.AkademiGarudaApp;
import id.akademigaruda.app.model.User;

public final class FirebaseAuthHelper {

    public static final String DEFAULT_PASSWORD = "garuda123";
    private static final String SECONDARY_APP_NAME = "SecondaryAuthApp";

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    public interface CreateAccountCallback {
        void onSuccess(String uid);
        void onError(String message);
    }

    private FirebaseAuthHelper() {
    }

    public static FirebaseUser getCurrentFirebaseUser() {
        if (!AkademiGarudaApp.isFirebaseReady()) return null;
        return FirebaseAuth.getInstance().getCurrentUser();
    }

    public static void signIn(String email, String password, AuthCallback callback) {
        if (!AkademiGarudaApp.isFirebaseReady()) {
            callback.onError("Konfigurasi Firebase (google-services.json) belum terpasang.");
            return;
        }
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser fbUser = result.getUser();
                    if (fbUser == null) {
                        callback.onError("Gagal mendapatkan data akun.");
                        return;
                    }
                    fetchUserProfile(fbUser.getUid(), callback);
                })
                .addOnFailureListener(e ->
                        callback.onError("Email atau kata sandi tidak sesuai")
                );
    }

    public static void fetchUserProfile(String uid, AuthCallback callback) {
        if (!AkademiGarudaApp.isFirebaseReady()) {
            callback.onError("Konfigurasi Firebase belum siap.");
            return;
        }
        FirebaseFirestore.getInstance()
                .collection(FirestoreCollections.USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        callback.onError("Profil pengguna tidak ditemukan di database.");
                        return;
                    }
                    User user = doc.toObject(User.class);
                    if (user == null || user.getRole() == null || user.getRole().trim().isEmpty()) {
                        callback.onError("Akun belum memiliki peran (role) di sistem.");
                        return;
                    }
                    if (user.getId() == null || user.getId().isEmpty()) {
                        user.setId(doc.getId());
                    }
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e ->
                        callback.onError("Gagal memuat profil: " + e.getLocalizedMessage())
                );
    }

    public static void signOut() {
        if (AkademiGarudaApp.isFirebaseReady()) {
            FirebaseAuth.getInstance().signOut();
        }
    }

    /**
     * Membuat akun login Firebase Authentication tanpa mengeluarkan sesi Admin yang sedang aktif,
     * menggunakan instance FirebaseApp sekunder.
     */
    public static void createAuthAccount(String email, String password, CreateAccountCallback callback) {
        if (!AkademiGarudaApp.isFirebaseReady()) {
            callback.onError("Konfigurasi Firebase (google-services.json) belum terpasang.");
            return;
        }
        String cleanEmail = email != null ? email.trim() : "";
        String finalPassword = TextUtils.isEmpty(password) ? DEFAULT_PASSWORD : password.trim();
        if (TextUtils.isEmpty(cleanEmail)) {
            callback.onError("Email akun wajib diisi.");
            return;
        }
        if (finalPassword.length() < 6) {
            callback.onError("Kata sandi minimal 6 karakter.");
            return;
        }

        FirebaseApp secondaryApp;
        try {
            FirebaseApp primaryApp = FirebaseApp.getInstance();
            FirebaseApp existing = null;
            for (FirebaseApp app : FirebaseApp.getApps(primaryApp.getApplicationContext())) {
                if (SECONDARY_APP_NAME.equals(app.getName())) {
                    existing = app;
                    break;
                }
            }
            secondaryApp = existing != null
                    ? existing
                    : FirebaseApp.initializeApp(
                            primaryApp.getApplicationContext(),
                            primaryApp.getOptions(),
                            SECONDARY_APP_NAME);
        } catch (Exception e) {
            callback.onError("Gagal menyiapkan layanan pembuatan akun: " + e.getLocalizedMessage());
            return;
        }

        FirebaseAuth secondaryAuth = FirebaseAuth.getInstance(secondaryApp);
        secondaryAuth.createUserWithEmailAndPassword(cleanEmail, finalPassword)
                .addOnSuccessListener(result -> {
                    FirebaseUser created = result.getUser();
                    String uid = created != null ? created.getUid() : null;
                    secondaryAuth.signOut();
                    if (uid == null || uid.isEmpty()) {
                        callback.onError("Gagal mendapatkan UID akun baru.");
                        return;
                    }
                    callback.onSuccess(uid);
                })
                .addOnFailureListener(e -> {
                    secondaryAuth.signOut();
                    if (e instanceof FirebaseAuthUserCollisionException) {
                        callback.onError("Email sudah terdaftar di sistem login.");
                    } else if (e instanceof FirebaseAuthWeakPasswordException) {
                        callback.onError("Kata sandi minimal 6 karakter.");
                    } else if (e instanceof FirebaseAuthInvalidCredentialsException) {
                        callback.onError("Format email tidak valid.");
                    } else {
                        callback.onError("Gagal membuat akun login: " + e.getLocalizedMessage());
                    }
                });
    }
}
