package id.akademigaruda.app.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import id.akademigaruda.app.AkademiGarudaApp;
import id.akademigaruda.app.model.User;

public final class FirebaseAuthHelper {

    public interface AuthCallback {
        void onSuccess(User user);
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
}
