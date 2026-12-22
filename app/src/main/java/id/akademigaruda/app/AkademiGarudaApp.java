package id.akademigaruda.app;

import android.app.Application;

import com.google.firebase.FirebaseApp;

public class AkademiGarudaApp extends Application {

    private static boolean firebaseReady = false;

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                firebaseReady = FirebaseApp.initializeApp(this) != null;
            } else {
                firebaseReady = true;
            }
        } catch (Exception e) {
            firebaseReady = false;
        }
    }

    public static boolean isFirebaseReady() {
        return firebaseReady;
    }
}
