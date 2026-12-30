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
import id.akademigaruda.app.adapter.OrtuAdapter;
import id.akademigaruda.app.databinding.ActivityKelolaOrtuBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.User;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.RoleRouter;

public class KelolaOrtuActivity extends AppCompatActivity {

    private ActivityKelolaOrtuBinding binding;
    private AcademyRepository repository;
    private OrtuAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKelolaOrtuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));

        adapter = new OrtuAdapter(new OrtuAdapter.OnOrtuActionListener() {
            @Override
            public void onEdit(User ortu) {
                Intent intent = new Intent(KelolaOrtuActivity.this, FormOrtuActivity.class);
                intent.putExtra(Constants.EXTRA_ORTU, ortu);
                startActivity(intent);
            }

            @Override
            public void onDelete(User ortu) {
                confirmDelete(ortu);
            }
        });

        binding.rvOrtu.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrtu.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, FormOrtuActivity.class)));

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
        BottomNavHelper.setupBottomNav(binding.bottomNav);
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
                binding.tvCount.setText(data.size() + " akun orang tua");
                binding.tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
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
}
