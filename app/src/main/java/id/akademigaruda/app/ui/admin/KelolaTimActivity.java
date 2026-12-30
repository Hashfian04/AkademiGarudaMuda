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
import id.akademigaruda.app.adapter.TimAdapter;
import id.akademigaruda.app.databinding.ActivityKelolaTimBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Tim;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.RoleRouter;

public class KelolaTimActivity extends AppCompatActivity {

    private ActivityKelolaTimBinding binding;
    private AcademyRepository repository;
    private TimAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKelolaTimBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));

        adapter = new TimAdapter(new TimAdapter.OnTimActionListener() {
            @Override
            public void onEdit(Tim tim) {
                Intent intent = new Intent(KelolaTimActivity.this, FormTimActivity.class);
                intent.putExtra(Constants.EXTRA_TIM, tim);
                startActivity(intent);
            }

            @Override
            public void onDelete(Tim tim) {
                confirmDelete(tim);
            }
        });

        binding.rvTim.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTim.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, FormTimActivity.class)));

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadTim);

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.bottomNav.setSelectedItemId(R.id.nav_admin_tim);
        loadTim();
    }

    private void setupBottomNav() {
        BottomNavHelper.setupBottomNav(binding.bottomNav);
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

    private void loadTim() {
        binding.swipeRefresh.setRefreshing(true);
        repository.getAllTim(new AcademyRepository.DataCallback<List<Tim>>() {
            @Override
            public void onSuccess(List<Tim> data) {
                binding.swipeRefresh.setRefreshing(false);
                adapter.submitList(data);
                binding.tvCount.setText(data.size() + " tim aktif");
                binding.tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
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
                                loadTim();
                            }

                            @Override
                            public void onError(String message) {
                                Toast.makeText(KelolaTimActivity.this, message, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .show();
    }
}
