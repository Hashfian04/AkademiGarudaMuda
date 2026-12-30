package id.akademigaruda.app.ui.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ActivityFormOrtuBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.User;
import id.akademigaruda.app.utils.Constants;

public class FormOrtuActivity extends AppCompatActivity {

    private ActivityFormOrtuBinding binding;
    private AcademyRepository repository;
    private User editingOrtu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormOrtuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnBack.setOnClickListener(v -> finish());

        editingOrtu = (User) getIntent().getSerializableExtra(Constants.EXTRA_ORTU);
        if (editingOrtu != null) {
            binding.tvTitle.setText("Edit Orang Tua");
            binding.btnSimpan.setText("Perbarui Orang Tua");
            binding.btnHapus.setVisibility(View.VISIBLE);
            binding.tilPassword.setVisibility(View.GONE);

            binding.etNama.setText(editingOrtu.getNama());
            binding.etEmail.setText(editingOrtu.getEmail());
        } else {
            binding.tvTitle.setText("Tambah Orang Tua");
            binding.btnSimpan.setText(R.string.btn_simpan_ortu);
            binding.btnHapus.setVisibility(View.GONE);
            binding.tilPassword.setVisibility(View.VISIBLE);
        }

        binding.btnSimpan.setOnClickListener(v -> saveOrtu());
        binding.btnHapus.setOnClickListener(v -> confirmDelete());
    }

    private void saveOrtu() {
        String nama = textOf(binding.etNama);
        String email = textOf(binding.etEmail);
        String password = textOf(binding.etPassword);

        if (TextUtils.isEmpty(nama) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Nama dan email wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.login_error_email, Toast.LENGTH_SHORT).show();
            return;
        }
        boolean isNewUser = editingOrtu == null || TextUtils.isEmpty(editingOrtu.getId());
        if (isNewUser && !password.isEmpty() && password.length() < 6) {
            Toast.makeText(this, "Kata sandi minimal 6 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        User ortu = editingOrtu != null ? editingOrtu : new User();
        ortu.setNama(nama);
        ortu.setEmail(email);
        ortu.setRole(User.ROLE_ORTU);

        setLoading(true);
        repository.saveOrtu(ortu, password, new AcademyRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User data) {
                setLoading(false);
                String msg = isNewUser
                        ? "Orang tua & akun login tersimpan"
                        : "Data orang tua diperbarui";
                Toast.makeText(FormOrtuActivity.this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(FormOrtuActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete() {
        if (editingOrtu == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Orang Tua")
                .setMessage("Hapus akun orang tua " + editingOrtu.getNama() + "?")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    setLoading(true);
                    repository.deleteOrtu(editingOrtu.getId(), new AcademyRepository.VoidCallback() {
                        @Override
                        public void onSuccess() {
                            setLoading(false);
                            Toast.makeText(FormOrtuActivity.this, "Orang tua dihapus", Toast.LENGTH_SHORT).show();
                            finish();
                        }

                        @Override
                        public void onError(String message) {
                            setLoading(false);
                            Toast.makeText(FormOrtuActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSimpan.setEnabled(!loading);
        binding.btnHapus.setEnabled(!loading);
    }

    private String textOf(android.widget.EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
