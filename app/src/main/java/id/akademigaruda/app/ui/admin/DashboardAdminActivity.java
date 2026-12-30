package id.akademigaruda.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ActivityDashboardAdminBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.ui.jadwal.DaftarJadwalActivity;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.DateUtils;
import id.akademigaruda.app.utils.RoleRouter;
import id.akademigaruda.app.utils.SessionManager;

public class DashboardAdminActivity extends AppCompatActivity {

    private ActivityDashboardAdminBinding binding;
    private AcademyRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardAdminBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        SessionManager session = new SessionManager(this);
        if (!session.getNama().isEmpty()) {
            binding.tvSubtitle.setText(getString(R.string.admin_subtitle) + " • " + session.getNama());
        }

        binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));

        // Quick menu cards
        binding.cardMenuPemain.setOnClickListener(v ->
                startActivity(new Intent(this, DaftarPemainActivity.class)));
        binding.cardMenuPelatih.setOnClickListener(v ->
                startActivity(new Intent(this, KelolaPelatihActivity.class)));
        binding.cardMenuTim.setOnClickListener(v ->
                startActivity(new Intent(this, KelolaTimActivity.class)));
        binding.cardMenuJadwal.setOnClickListener(v ->
                startActivity(new Intent(this, DaftarJadwalActivity.class)));
        binding.cardMenuOrtu.setOnClickListener(v ->
                startActivity(new Intent(this, KelolaOrtuActivity.class)));
        binding.cardSesiTerdekat.setOnClickListener(v ->
                startActivity(new Intent(this, DaftarJadwalActivity.class)));

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadSummary);

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.bottomNav.setSelectedItemId(R.id.nav_admin_beranda);
        loadSummary();
    }

    private void setupBottomNav() {
        BottomNavHelper.setupBottomNav(binding.bottomNav);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin_beranda) {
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

    private void loadSummary() {
        binding.swipeRefresh.setRefreshing(true);
        repository.loadAdminSummary(new AcademyRepository.DataCallback<AcademyRepository.AdminSummary>() {
            @Override
            public void onSuccess(AcademyRepository.AdminSummary data) {
                binding.swipeRefresh.setRefreshing(false);
                binding.tvTotalPemain.setText(String.valueOf(data.totalPemain));
                binding.tvTotalPelatih.setText(String.valueOf(data.totalPelatih));
                binding.tvTotalTim.setText(String.valueOf(data.totalTim));
                binding.tvTotalJadwal.setText(String.valueOf(data.totalJadwalPekanIni));

                Jadwal j = data.sesiTerdekat;
                if (j != null) {
                    binding.tvSesiTitle.setText(j.getDisplayTitle());
                    String lokasi = j.getLokasi() != null ? j.getLokasi() : "-";
                    binding.tvSesiMeta.setText(lokasi + " • " + DateUtils.formatDayAndTime(j.getTanggal(), j.getJam()));
                    if (!j.getKelompokUmur().isEmpty()) {
                        binding.tvSesiBadge.setText(j.getKelompokUmur());
                        binding.tvSesiBadge.setVisibility(View.VISIBLE);
                    } else {
                        binding.tvSesiBadge.setVisibility(View.GONE);
                    }
                } else {
                    binding.tvSesiTitle.setText("Belum ada sesi mendatang");
                    binding.tvSesiMeta.setText("Ketuk untuk menambah jadwal baru");
                    binding.tvSesiBadge.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(DashboardAdminActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
