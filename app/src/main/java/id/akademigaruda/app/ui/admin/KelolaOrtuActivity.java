package id.akademigaruda.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import id.akademigaruda.app.R;
import id.akademigaruda.app.adapter.OrtuAdapter;
import id.akademigaruda.app.databinding.ActivityKelolaOrtuBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.User;

public class KelolaOrtuActivity extends AppCompatActivity {

    private ActivityKelolaOrtuBinding binding;
    private AcademyRepository repository;
    private OrtuAdapter adapter;
    private User editingOrtu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKelolaOrtuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnBack.setOnClickListener(v -> finish());

        adapter = new OrtuAdapter(new OrtuAdapter.OnOrtuActionListener() {
            @Override
            public void onEdit(User ortu) {
                populateForm(ortu);
            }

            @Override
            public void onDelete(User ortu) {
                confirmDelete(ortu);
            }
        });

        binding.rvOrtu.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrtu.setAdapter(adapter);

        binding.btnSimpan.setOnClickListener(v -> saveOrtu());
        binding.btnResetForm.setOnClickListener(v -> resetForm());

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadOrtu);

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.bottomNav.setSelectedItemId(R.id.nav_admin_ortu);
        loadOrtu();
    }

    private void setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin_ortu) {
                return true;
            } else if (id == R.id.nav_admin_beranda) {
                navigateTab(DashboardAdminActivity.class);
                return true;
            } else if (id == R.id.nav_admin_pemain) {
                navigateTab(DaftarPemainActivity.class);
                return true;
            } else if (id == R.id.nav_admin_pelatih) {
                navigateTab(KelolaPelatihActivity.class);
                return true;
            } else if (id == R.id.nav_admin_tim) {
                navigateTab(KelolaTimActivity.class);
                return true;
            }
            return false;
        });
    }

    private void navigateTab(Class<?> target) {
        Intent intent = new Intent(this, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    private void loadOrtu() {
        binding.swipeRefresh.setRefreshing(true);
        repository.getUsersByRole(User.ROLE_ORTU, new AcademyRepository.DataCallback<List<User>>() {
            @Override
            public void onSuccess(List<User> data) {
                binding.swipeRefresh.setRefreshing(false);
                adapter.submitList(data);
                binding.tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(KelolaOrtuActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateForm(User ortu) {
        editingOrtu = ortu;
        binding.tvFormTitle.setText("Edit Orang Tua");
        binding.btnResetForm.setVisibility(View.VISIBLE);
        binding.btnSimpan.setText("Perbarui Orang Tua");
        binding.tilPassword.setVisibility(View.GONE);
        binding.etNama.setText(ortu.getNama());
        binding.etEmail.setText(ortu.getEmail());
    }

    private void resetForm() {
        editingOrtu = null;
        binding.tvFormTitle.setText("Tambah Orang Tua Baru");
        binding.btnResetForm.setVisibility(View.GONE);
        binding.btnSimpan.setText(R.string.btn_simpan_ortu);
        binding.tilPassword.setVisibility(View.VISIBLE);
        binding.etNama.setText("");
        binding.etEmail.setText("");
        binding.etPassword.setText("");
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

        binding.btnSimpan.setEnabled(false);
        repository.saveOrtu(ortu, password, new AcademyRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User data) {
                binding.btnSimpan.setEnabled(true);
                String msg = isNewUser
                        ? "Orang tua & akun login tersimpan"
                        : "Data orang tua diperbarui";
                Toast.makeText(KelolaOrtuActivity.this, msg, Toast.LENGTH_SHORT).show();
                resetForm();
                loadOrtu();
            }

            @Override
            public void onError(String message) {
                binding.btnSimpan.setEnabled(true);
                Toast.makeText(KelolaOrtuActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(User ortu) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Orang Tua")
                .setMessage("Hapus akun orang tua " + ortu.getNama() + "?")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) ->
                        repository.deleteOrtu(ortu.getId(), new AcademyRepository.VoidCallback() {
                            @Override
                            public void onSuccess() {
                                Toast.makeText(KelolaOrtuActivity.this, "Orang tua dihapus", Toast.LENGTH_SHORT).show();
                                loadOrtu();
                            }

                            @Override
                            public void onError(String message) {
                                Toast.makeText(KelolaOrtuActivity.this, message, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .show();
    }

    private String textOf(android.widget.EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
