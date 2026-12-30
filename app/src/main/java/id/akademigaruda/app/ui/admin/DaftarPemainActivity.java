package id.akademigaruda.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.R;
import id.akademigaruda.app.adapter.PemainAdapter;
import id.akademigaruda.app.databinding.ActivityDaftarPemainBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.ui.pelatih.InputPenilaianActivity;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.RoleRouter;
import id.akademigaruda.app.utils.SessionManager;

public class DaftarPemainActivity extends AppCompatActivity {

    private ActivityDaftarPemainBinding binding;
    private AcademyRepository repository;
    private SessionManager session;
    private PemainAdapter adapter;

    private final List<Pemain> allPemain = new ArrayList<>();
    private String activeTeamFilter = "Semua";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDaftarPemainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        session = new SessionManager(this);
        boolean isPelatih = session.isPelatih();

        adapter = new PemainAdapter(pemain -> {
            if (isPelatih) {
                Intent intent = new Intent(this, InputPenilaianActivity.class);
                intent.putExtra(Constants.EXTRA_PEMAIN_ID, pemain.getId());
                startActivity(intent);
            } else {
                Intent intent = new Intent(this, FormPemainActivity.class);
                intent.putExtra(Constants.EXTRA_PEMAIN, pemain);
                startActivity(intent);
            }
        });

        binding.rvPemain.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPemain.setAdapter(adapter);

        if (isPelatih) {
            binding.btnLogout.setVisibility(View.GONE);
            binding.fabAdd.setVisibility(View.GONE);
        } else {
            binding.btnLogout.setVisibility(View.VISIBLE);
            binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));
            binding.fabAdd.setVisibility(View.VISIBLE);
            binding.fabAdd.setOnClickListener(v ->
                    startActivity(new Intent(this, FormPemainActivity.class)));
        }

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadPemain);

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                activeTeamFilter = "Semua";
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipU11) activeTeamFilter = "U-11";
                else if (id == R.id.chipU13) activeTeamFilter = "U-13";
                else if (id == R.id.chipU15) activeTeamFilter = "U-15";
                else if (id == R.id.chipU17) activeTeamFilter = "U-17";
                else activeTeamFilter = "Semua";
            }
            applyFilter();
        });

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isPelatih()) {
            BottomNavHelper.setupPelatihBottomNav(this, binding.bottomNav, R.id.nav_pelatih_pemain);
        } else {
            binding.bottomNav.setSelectedItemId(R.id.nav_admin_pemain);
        }
        loadPemain();
    }

    private void setupBottomNav() {
        if (session.isPelatih()) {
            BottomNavHelper.setupPelatihBottomNav(this, binding.bottomNav, R.id.nav_pelatih_pemain);
            return;
        }
        BottomNavHelper.setupBottomNav(binding.bottomNav);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin_pemain) {
                return true;
            } else if (id == R.id.nav_admin_beranda) {
                navigateTab(DashboardAdminActivity.class);
                return true;
            } else if (id == R.id.nav_admin_pelatih) {
                navigateTab(KelolaPelatihActivity.class);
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

    private void loadPemain() {
        binding.swipeRefresh.setRefreshing(true);
        repository.getAllPemain(new AcademyRepository.DataCallback<List<Pemain>>() {
            @Override
            public void onSuccess(List<Pemain> data) {
                binding.swipeRefresh.setRefreshing(false);
                allPemain.clear();
                allPemain.addAll(data);
                binding.tvCount.setText(allPemain.size() + " pemain aktif");
                applyFilter();
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(DaftarPemainActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilter() {
        String query = binding.etSearch.getText() != null
                ? binding.etSearch.getText().toString().toLowerCase().trim() : "";

        List<Pemain> filtered = new ArrayList<>();
        for (Pemain p : allPemain) {
            boolean matchesTeam = "Semua".equals(activeTeamFilter)
                    || activeTeamFilter.equalsIgnoreCase(p.getKelompokUmur())
                    || p.getNamaTim().toLowerCase().contains(activeTeamFilter.toLowerCase());

            String haystack = (p.getNama() + " " + p.getPosisi() + " " + p.getNamaTim() + " " + p.getNoPunggung())
                    .toLowerCase();
            boolean matchesQuery = query.isEmpty() || haystack.contains(query);

            if (matchesTeam && matchesQuery) {
                filtered.add(p);
            }
        }

        adapter.submitList(filtered);
        binding.tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
