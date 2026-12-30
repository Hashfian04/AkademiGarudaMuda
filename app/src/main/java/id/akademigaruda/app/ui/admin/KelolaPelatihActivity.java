package id.akademigaruda.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.RoleRouter;

public class KelolaPelatihActivity extends AppCompatActivity {

    private ActivityKelolaPelatihBinding binding;
    private AcademyRepository repository;
    private PelatihAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKelolaPelatihBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));

        adapter = new PelatihAdapter(new PelatihAdapter.OnPelatihActionListener() {
            @Override
            public void onEdit(Pelatih pelatih) {
                Intent intent = new Intent(KelolaPelatihActivity.this, FormPelatihActivity.class);
                intent.putExtra(Constants.EXTRA_PELATIH, pelatih);
                startActivity(intent);
            }

            @Override
            public void onDelete(Pelatih pelatih) {
                confirmDelete(pelatih);
            }
        });

        binding.rvPelatih.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPelatih.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, FormPelatihActivity.class)));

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
        BottomNavHelper.setupBottomNav(binding.bottomNav);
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
                binding.tvCount.setText(data.size() + " pelatih aktif");
                binding.tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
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
}
