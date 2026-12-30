package id.akademigaruda.app.ui.pelatih;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.R;
import id.akademigaruda.app.adapter.JadwalMiniAdapter;
import id.akademigaruda.app.adapter.PemainNilaiAdapter;
import id.akademigaruda.app.databinding.ActivityDashboardPelatihBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.model.Pelatih;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.model.Tim;
import id.akademigaruda.app.ui.admin.DaftarPemainActivity;
import id.akademigaruda.app.ui.jadwal.DaftarJadwalActivity;
import id.akademigaruda.app.ui.jadwal.FormJadwalActivity;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.DateUtils;
import id.akademigaruda.app.utils.RoleRouter;
import id.akademigaruda.app.utils.SessionManager;

public class DashboardPelatihActivity extends AppCompatActivity {

    private ActivityDashboardPelatihBinding binding;
    private AcademyRepository repository;
    private SessionManager session;

    private JadwalMiniAdapter jadwalAdapter;
    private PemainNilaiAdapter pemainAdapter;

    private String coachTimId = "";
    private String coachTimNama = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardPelatihBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        session = new SessionManager(this);

        binding.tvSubtitle.setText(session.getNama().isEmpty()
                ? "Pelatih Akademi" : session.getNama());

        binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));
        binding.tvLihatSemuaJadwal.setOnClickListener(v ->
                startActivity(new Intent(this, DaftarJadwalActivity.class)));

        jadwalAdapter = new JadwalMiniAdapter(jadwal -> {
            Intent intent = new Intent(this, FormJadwalActivity.class);
            intent.putExtra(Constants.EXTRA_JADWAL, jadwal);
            startActivity(intent);
        });
        binding.rvJadwalTerdekat.setLayoutManager(new LinearLayoutManager(this));
        binding.rvJadwalTerdekat.setAdapter(jadwalAdapter);

        pemainAdapter = new PemainNilaiAdapter(pemain -> {
            Intent intent = new Intent(this, InputPenilaianActivity.class);
            intent.putExtra(Constants.EXTRA_PEMAIN_ID, pemain.getId());
            startActivity(intent);
        });
        binding.rvPemain.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPemain.setAdapter(pemainAdapter);

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadCoachData);

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.bottomNav.setSelectedItemId(R.id.nav_pelatih_beranda);
        loadCoachData();
    }

    private void setupBottomNav() {
        BottomNavHelper.setupBottomNav(binding.bottomNav);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_pelatih_beranda) {
                return true;
            } else if (id == R.id.nav_pelatih_pemain) {
                startActivity(new Intent(this, DaftarPemainActivity.class));
                return true;
            } else if (id == R.id.nav_pelatih_jadwal) {
                startActivity(new Intent(this, DaftarJadwalActivity.class));
                return true;
            } else if (id == R.id.nav_pelatih_penilaian) {
                startActivity(new Intent(this, InputPenilaianActivity.class));
                return true;
            } else if (id == R.id.nav_pelatih_logout) {
                RoleRouter.showLogoutDialog(this);
                return false;
            }
            return false;
        });
    }

    private void loadCoachData() {
        binding.swipeRefresh.setRefreshing(true);
        repository.getPelatihByUserId(session.getUserId(), new AcademyRepository.DataCallback<Pelatih>() {
            @Override
            public void onSuccess(Pelatih pelatih) {
                if (pelatih == null) {
                    loadTeamScheduleAndPlayers("", "");
                    return;
                }
                repository.getAllTim(new AcademyRepository.DataCallback<List<Tim>>() {
                    @Override
                    public void onSuccess(List<Tim> teams) {
                        coachTimId = "";
                        coachTimNama = "";
                        for (Tim t : teams) {
                            if (pelatih.getId().equals(t.getPelatihId())) {
                                coachTimId = t.getId();
                                coachTimNama = t.getNamaTim();
                                break;
                            }
                        }
                        if (!coachTimNama.isEmpty()) {
                            binding.tvSubtitle.setText(session.getNama() + " • " + coachTimNama);
                            binding.tvPemainTimHeader.setText("Pemain " + coachTimNama);
                        } else {
                            binding.tvPemainTimHeader.setText("Daftar Pemain");
                        }
                        loadTeamScheduleAndPlayers(coachTimId, coachTimNama);
                    }

                    @Override
                    public void onError(String message) {
                        loadTeamScheduleAndPlayers("", "");
                    }
                });
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(DashboardPelatihActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTeamScheduleAndPlayers(String timId, String timNama) {
        repository.getJadwalByTim(timId, new AcademyRepository.DataCallback<List<Jadwal>>() {
            @Override
            public void onSuccess(List<Jadwal> data) {
                String today = DateUtils.todayIso();
                List<Jadwal> upcoming = new ArrayList<>();
                for (Jadwal j : data) {
                    if (j.getTanggal() != null && j.getTanggal().compareTo(today) >= 0) {
                        upcoming.add(j);
                    }
                    if (upcoming.size() == 2) break;
                }
                if (upcoming.isEmpty() && !data.isEmpty()) {
                    for (int i = 0; i < Math.min(2, data.size()); i++) {
                        upcoming.add(data.get(i));
                    }
                }
                jadwalAdapter.submitList(upcoming);
                binding.tvEmptyJadwal.setVisibility(upcoming.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                binding.tvEmptyJadwal.setVisibility(View.VISIBLE);
            }
        });

        AcademyRepository.DataCallback<List<Pemain>> pemainCallback = new AcademyRepository.DataCallback<List<Pemain>>() {
            @Override
            public void onSuccess(List<Pemain> data) {
                binding.swipeRefresh.setRefreshing(false);
                pemainAdapter.submitList(data);
                binding.tvPemainCount.setText(data.size() + " pemain");
                binding.tvEmptyPemain.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(DashboardPelatihActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        };

        if (timId != null && !timId.isEmpty()) {
            repository.getPemainByTim(timId, pemainCallback);
        } else {
            repository.getAllPemain(pemainCallback);
        }
    }
}
