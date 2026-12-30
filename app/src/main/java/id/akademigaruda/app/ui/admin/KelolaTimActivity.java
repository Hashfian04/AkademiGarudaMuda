package id.akademigaruda.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.R;
import id.akademigaruda.app.adapter.TimAdapter;
import id.akademigaruda.app.databinding.ActivityKelolaTimBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Pelatih;
import id.akademigaruda.app.model.Tim;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.RoleRouter;

public class KelolaTimActivity extends AppCompatActivity {

    private ActivityKelolaTimBinding binding;
    private AcademyRepository repository;
    private TimAdapter adapter;

    private final List<Pelatih> pelatihList = new ArrayList<>();
    private String selectedPelatihId = "";
    private Tim editingTim;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKelolaTimBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));

        // Dropdown Kelompok Umur U-9 s.d. U-17
        ArrayAdapter<String> kuAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, Constants.KELOMPOK_UMUR_LIST);
        binding.actKelompokUmur.setAdapter(kuAdapter);
        binding.actKelompokUmur.setText(Constants.KELOMPOK_UMUR_LIST[2], false);

        adapter = new TimAdapter(new TimAdapter.OnTimActionListener() {
            @Override
            public void onEdit(Tim tim) {
                populateForm(tim);
            }

            @Override
            public void onDelete(Tim tim) {
                confirmDelete(tim);
            }
        });

        binding.rvTim.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTim.setAdapter(adapter);

        binding.btnSimpan.setOnClickListener(v -> saveTim());
        binding.btnResetForm.setOnClickListener(v -> resetForm());

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadAll);

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.bottomNav.setSelectedItemId(R.id.nav_admin_tim);
        loadAll();
    }

    private void setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin_tim) {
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

    private void loadAll() {
        binding.swipeRefresh.setRefreshing(true);
        repository.getAllPelatih(new AcademyRepository.DataCallback<List<Pelatih>>() {
            @Override
            public void onSuccess(List<Pelatih> data) {
                pelatihList.clear();
                pelatihList.addAll(data);
                ArrayAdapter<Pelatih> pAdapter = new ArrayAdapter<>(
                        KelolaTimActivity.this, android.R.layout.simple_dropdown_item_1line, pelatihList);
                binding.actPelatih.setAdapter(pAdapter);
                binding.actPelatih.setOnItemClickListener((parent, view, position, id) ->
                        selectedPelatihId = pelatihList.get(position).getId());
                if (editingTim == null && selectedPelatihId.isEmpty() && !pelatihList.isEmpty()) {
                    binding.actPelatih.setText(pelatihList.get(0).toString(), false);
                    selectedPelatihId = pelatihList.get(0).getId();
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(KelolaTimActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });

        repository.getAllTim(new AcademyRepository.DataCallback<List<Tim>>() {
            @Override
            public void onSuccess(List<Tim> data) {
                binding.swipeRefresh.setRefreshing(false);
                adapter.submitList(data);
                binding.tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(KelolaTimActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateForm(Tim t) {
        editingTim = t;
        binding.tvFormTitle.setText("Edit Tim");
        binding.btnResetForm.setVisibility(View.VISIBLE);
        binding.btnSimpan.setText("Perbarui Tim");
        binding.etNamaTim.setText(t.getNamaTim());
        binding.actKelompokUmur.setText(t.getKelompokUmur(), false);
        selectedPelatihId = t.getPelatihId() != null ? t.getPelatihId() : "";
        for (Pelatih p : pelatihList) {
            if (selectedPelatihId.equals(p.getId())) {
                binding.actPelatih.setText(p.toString(), false);
                break;
            }
        }
    }

    private void resetForm() {
        editingTim = null;
        binding.tvFormTitle.setText("Tambah Tim Baru");
        binding.btnResetForm.setVisibility(View.GONE);
        binding.btnSimpan.setText(R.string.btn_simpan_tim);
        binding.etNamaTim.setText("");
        binding.actKelompokUmur.setText(Constants.KELOMPOK_UMUR_LIST[2], false);
        if (!pelatihList.isEmpty()) {
            binding.actPelatih.setText(pelatihList.get(0).toString(), false);
            selectedPelatihId = pelatihList.get(0).getId();
        } else {
            selectedPelatihId = "";
            binding.actPelatih.setText("", false);
        }
    }

    private void saveTim() {
        String namaTim = binding.etNamaTim.getText() != null
                ? binding.etNamaTim.getText().toString().trim() : "";
        String kelompokUmur = binding.actKelompokUmur.getText().toString().trim();

        if (TextUtils.isEmpty(namaTim)) {
            Toast.makeText(this, "Nama tim wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        Tim tim = editingTim != null ? editingTim : new Tim();
        tim.setNamaTim(namaTim);
        tim.setKelompokUmur(kelompokUmur);
        tim.setPelatihId(selectedPelatihId);

        binding.btnSimpan.setEnabled(false);
        repository.saveTim(tim, new AcademyRepository.VoidCallback() {
            @Override
            public void onSuccess() {
                binding.btnSimpan.setEnabled(true);
                Toast.makeText(KelolaTimActivity.this, "Data tim tersimpan", Toast.LENGTH_SHORT).show();
                resetForm();
                loadAll();
            }

            @Override
            public void onError(String message) {
                binding.btnSimpan.setEnabled(true);
                Toast.makeText(KelolaTimActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(Tim t) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Tim")
                .setMessage("Hapus tim " + t.getNamaTim() + "?")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) ->
                        repository.deleteTim(t.getId(), new AcademyRepository.VoidCallback() {
                            @Override
                            public void onSuccess() {
                                Toast.makeText(KelolaTimActivity.this, "Tim dihapus", Toast.LENGTH_SHORT).show();
                                loadAll();
                            }

                            @Override
                            public void onError(String message) {
                                Toast.makeText(KelolaTimActivity.this, message, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .show();
    }
}
