package id.akademigaruda.app.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseUser;

import id.akademigaruda.app.AkademiGarudaApp;
import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ActivityLoginBinding;
import id.akademigaruda.app.firebase.FirebaseAuthHelper;
import id.akademigaruda.app.model.User;
import id.akademigaruda.app.utils.RoleRouter;
import id.akademigaruda.app.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

        // Jika sudah login, langsung cek role di Firestore & arahkan ke dashboard
        if (!AkademiGarudaApp.isFirebaseReady()) {
            showError(getString(R.string.login_error_firebase_missing));
        } else {
            FirebaseUser current = FirebaseAuthHelper.getCurrentFirebaseUser();
            if (current != null) {
                setLoading(true);
                FirebaseAuthHelper.fetchUserProfile(current.getUid(), new FirebaseAuthHelper.AuthCallback() {
                    @Override
                    public void onSuccess(User user) {
                        sessionManager.saveUser(user);
                        if (!RoleRouter.routeByRole(LoginActivity.this, user.getRole())) {
                            setLoading(false);
                            showError(getString(R.string.login_error_no_role));
                        }
                    }

                    @Override
                    public void onError(String message) {
                        setLoading(false);
                        // Biarkan user login ulang jika profil gagal dimuat
                    }
                });
            }
        }

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        hideError();
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        String email = binding.etEmail.getText() != null
                ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null
                ? binding.etPassword.getText().toString() : "";

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            showError(getString(R.string.login_error_empty));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError(getString(R.string.login_error_email));
            return;
        }
        if (!AkademiGarudaApp.isFirebaseReady()) {
            showError(getString(R.string.login_error_firebase_missing));
            return;
        }

        setLoading(true);
        FirebaseAuthHelper.signIn(email, password, new FirebaseAuthHelper.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                sessionManager.saveUser(user);
                if (!RoleRouter.routeByRole(LoginActivity.this, user.getRole())) {
                    setLoading(false);
                    showError(getString(R.string.login_error_no_role));
                }
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message);
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!loading);
        binding.etEmail.setEnabled(!loading);
        binding.etPassword.setEnabled(!loading);
    }

    private void showError(String message) {
        binding.tvError.setText(message);
        binding.tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        binding.tvError.setVisibility(View.GONE);
    }
}
