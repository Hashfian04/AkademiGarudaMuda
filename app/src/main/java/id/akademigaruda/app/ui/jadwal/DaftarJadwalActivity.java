package id.akademigaruda.app.ui.jadwal;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.R;
import id.akademigaruda.app.adapter.JadwalGroupedAdapter;
import id.akademigaruda.app.databinding.ActivityDaftarJadwalBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.SessionManager;

public class DaftarJadwalActivity extends AppCompatActivity {

    private ActivityDaftarJadwalBinding binding;
    private AcademyRepository repository;
    private SessionManager session;
    private JadwalGroupedAdapter adapter;

    private final List<Jadwal> allJadwal = new ArrayList<>();
    private String activeJenis = "Semua";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDaftarJadwalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        session = new SessionManager(this);
        boolean canManage = session.isAdmin() || session.isPelatih();

        binding.btnBack.setOnClickListener(v -> finish());

        if (session.isPelatih()) {
            binding.btnBack.setVisibility(View.GONE);
            binding.logoContainer.setVisibility(View.VISIBLE);
            binding.bottomNav.setVisibility(View.VISIBLE);
            binding.bottomDivider.setVisibility(View.VISIBLE);
            setFabBottomMargin(96);
            BottomNavHelper.setupPelatihBottomNav(this, binding.bottomNav, R.id.nav_pelatih_jadwal);
        } else {
            binding.btnBack.setVisibility(View.VISIBLE);
            binding.logoContainer.setVisibility(View.GONE);
            binding.bottomNav.setVisibility(View.GONE);
            binding.bottomDivider.setVisibility(View.GONE);
            setFabBottomMargin(16);
        }

        adapter = new JadwalGroupedAdapter(jadwal -> {
            if (canManage) {
                Intent intent = new Intent(this, FormJadwalActivity.class);
                intent.putExtra(Constants.EXTRA_JADWAL, jadwal);
                startActivity(intent);
            }
        });

        binding.rvJadwal.setLayoutManager(new LinearLayoutManager(this));
        binding.rvJadwal.setAdapter(adapter);

        binding.fabAdd.setVisibility(canManage ? View.VISIBLE : View.GONE);
        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, FormJadwalActivity.class)));

        binding.chipGroupJenis.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                activeJenis = "Semua";
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipLatihan) activeJenis = Jadwal.JENIS_LATIHAN;
                else if (id == R.id.chipPertandingan) activeJenis = Jadwal.JENIS_PERTANDINGAN;
                else activeJenis = "Semua";
            }
            applyFilter();
        });

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadJadwal);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isPelatih()) {
            BottomNavHelper.setupPelatihBottomNav(this, binding.bottomNav, R.id.nav_pelatih_jadwal);
        }
        loadJadwal();
    }

    private void setFabBottomMargin(int dp) {
        CoordinatorLayout.LayoutParams params =
                (CoordinatorLayout.LayoutParams) binding.fabAdd.getLayoutParams();
        params.bottomMargin = Math.round(dp * getResources().getDisplayMetrics().density);
        binding.fabAdd.setLayoutParams(params);
    }

    private void loadJadwal() {
        binding.swipeRefresh.setRefreshing(true);
        repository.getAllJadwal(new AcademyRepository.DataCallback<List<Jadwal>>() {
            @Override
            public void onSuccess(List<Jadwal> data) {
                binding.swipeRefresh.setRefreshing(false);
                allJadwal.clear();
                allJadwal.addAll(data);
                applyFilter();
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(DaftarJadwalActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilter() {
        List<Jadwal> filtered = new ArrayList<>();
        for (Jadwal j : allJadwal) {
            if ("Semua".equals(activeJenis) || activeJenis.equalsIgnoreCase(j.getJenis())) {
                filtered.add(j);
            }
        }
        adapter.submitList(filtered);
        binding.tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
