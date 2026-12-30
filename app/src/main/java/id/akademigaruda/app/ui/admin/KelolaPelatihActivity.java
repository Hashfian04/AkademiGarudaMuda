package id.akademigaruda.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import id.akademigaruda.app.R;
import id.akademigaruda.app.adapter.PelatihAdapter;
import id.akademigaruda.app.databinding.ActivityKelolaPelatihBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Pelatih;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.RoleRouter;

public class KelolaPelatihActivity extends AppCompatActivity {

    private ActivityKelolaPelatihBinding binding;
    private AcademyRepository repository;
    private PelatihAdapter adapter;
    private Pelatih editingPelatih;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKelolaPelatihBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));

        // Dropdown Lisensi AFC A/B/C/PSSI D
        ArrayAdapter<String> lisensiAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, Constants.LISENSI_LIST);
        binding.actLisensi.setAdapter(lisensiAdapter);
        binding.actLisensi.setText(Constants.LISENSI_LIST[2], false);

        adapter = new PelatihAdapter(new PelatihAdapter.OnPelatihActionListener() {
            @Override
            public void onEdit(Pelatih pelatih) {
                populateForm(pelatih);
            }

            @Override
            public void onDelete(Pelatih pelatih) {
                confirmDelete(pelatih);
            }
        });

        binding.rvPelatih.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPelatih.setAdapter(adapter);

        binding.btnSimpan.setOnClickListener(v -> savePelatih());
        binding.btnResetForm.setOnClickListener(v -> resetForm());

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadPelatih);

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.bottomNav.setSelectedItemId(R.id.nav_admin_pelatih);
        loadPelatih();
    }

    private void setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin_pelatih) {
                return true;
            } else if (id == R.id.nav_admin_beranda) {
                navigateTab(DashboardAdminActivity.class);
                return true;
            } else if (id == R.id.nav_admin_pemain) {
                navigateTab(DaftarPemainActivity.class);
                return true;
            } else if (id == R.id.nav_admin_tim) {
                navigateTab(KelolaTimActivity.class);
                return true;
            } else if (id == R.id.nav_admin_ortu) {
                navigateTab(KelolaOrtuActivity.class);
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

    private void loadPelatih() {
        binding.swipeRefresh.setRefreshing(true);
        repository.getAllPelatih(new AcademyRepository.DataCallback<List<Pelatih>>() {
            @Override
            public void onSuccess(List<Pelatih> data) {
                binding.swipeRefresh.setRefreshing(false);
                adapter.submitList(data);
                binding.tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(KelolaPelatihActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateForm(Pelatih p) {
        editingPelatih = p;
        binding.tvFormTitle.setText("Edit Pelatih");
        binding.btnResetForm.setVisibility(View.VISIBLE);
        binding.btnSimpan.setText("Perbarui Pelatih");
        binding.tilPassword.setVisibility(View.GONE);
        binding.etNama.setText(p.getNama());
        binding.etEmail.setText(p.getEmail());
        binding.etNoHp.setText(p.getNoHp());
        binding.actLisensi.setText(p.getLisensi(), false);
    }

    private void resetForm() {
        editingPelatih = null;
        binding.tvFormTitle.setText("Tambah Pelatih Baru");
        binding.btnResetForm.setVisibility(View.GONE);
        binding.btnSimpan.setText(R.string.btn_simpan_pelatih);
        binding.tilPassword.setVisibility(View.VISIBLE);
        binding.etNama.setText("");
        binding.etEmail.setText("");
        binding.etPassword.setText("");
        binding.etNoHp.setText("");
        binding.actLisensi.setText(Constants.LISENSI_LIST[2], false);
    }

    private void savePelatih() {
        String nama = textOf(binding.etNama);
        String email = textOf(binding.etEmail);
        String password = textOf(binding.etPassword);
        String noHp = textOf(binding.etNoHp);
        String lisensi = binding.actLisensi.getText().toString().trim();

        if (TextUtils.isEmpty(nama) || TextUtils.isEmpty(email) || TextUtils.isEmpty(noHp)) {
            Toast.makeText(this, "Nama, email, dan nomor HP wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.login_error_email, Toast.LENGTH_SHORT).show();
            return;
        }
        boolean isNewUser = editingPelatih == null || TextUtils.isEmpty(editingPelatih.getUserId());
        if (isNewUser && !password.isEmpty() && password.length() < 6) {
            Toast.makeText(this, "Kata sandi minimal 6 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        Pelatih pelatih = editingPelatih != null ? editingPelatih : new Pelatih();
        pelatih.setNoHp(noHp);
        pelatih.setLisensi(lisensi);

        binding.btnSimpan.setEnabled(false);
        repository.savePelatih(pelatih, nama, email, password, new AcademyRepository.VoidCallback() {
            @Override
            public void onSuccess() {
                binding.btnSimpan.setEnabled(true);
                String msg = isNewUser
                        ? "Pelatih & akun login tersimpan"
                        : "Data pelatih diperbarui";
                Toast.makeText(KelolaPelatihActivity.this, msg, Toast.LENGTH_SHORT).show();
                resetForm();
                loadPelatih();
            }

            @Override
            public void onError(String message) {
                binding.btnSimpan.setEnabled(true);
                Toast.makeText(KelolaPelatihActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(Pelatih p) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Pelatih")
                .setMessage("Hapus pelatih " + p.getNama() + " dari daftar aktif?")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) ->
                        repository.deletePelatih(p.getId(), new AcademyRepository.VoidCallback() {
                            @Override
                            public void onSuccess() {
                                Toast.makeText(KelolaPelatihActivity.this, "Pelatih dihapus", Toast.LENGTH_SHORT).show();
                                loadPelatih();
                            }

                            @Override
                            public void onError(String message) {
                                Toast.makeText(KelolaPelatihActivity.this, message, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .show();
    }

    private String textOf(android.widget.EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
