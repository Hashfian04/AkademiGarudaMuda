package id.akademigaruda.app.ui.pemain;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ActivityBerandaPemainOrtuBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.model.Penilaian;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.DateUtils;
import id.akademigaruda.app.utils.InitialsHelper;
import id.akademigaruda.app.utils.RoleRouter;
import id.akademigaruda.app.utils.SessionManager;

public class BerandaPemainOrtuActivity extends AppCompatActivity {

    private ActivityBerandaPemainOrtuBinding binding;
    private AcademyRepository repository;
    private SessionManager session;

    private final List<Pemain> pemainList = new ArrayList<>();
    private Pemain selectedPemain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBerandaPemainOrtuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        session = new SessionManager(this);

        if (session.isOrtu()) {
            binding.tvSubtitle.setText("Portal Orang Tua • " + session.getNama());
        } else {
            binding.tvSubtitle.setText("Portal Pemain • " + session.getNama());
        }

        binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));
        binding.tvLihatGrafik.setOnClickListener(v -> openPerkembangan());
        binding.cardNilai.setOnClickListener(v -> openPerkembangan());

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadPlayers);

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.bottomNav.setSelectedItemId(R.id.nav_pemain_beranda);
        loadPlayers();
    }

    private void setupBottomNav() {
        BottomNavHelper.setupBottomNav(binding.bottomNav);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_pemain_beranda) {
                return true;
            } else if (id == R.id.nav_pemain_perkembangan) {
                openPerkembangan();
                return true;
            } else if (id == R.id.nav_pemain_logout) {
                RoleRouter.showLogoutDialog(this);
                return false;
            }
            return false;
        });
    }

    private void openPerkembangan() {
        if (selectedPemain == null) {
            Toast.makeText(this, "Profil pemain belum tersedia", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, PerkembanganPemainActivity.class);
        intent.putExtra(Constants.EXTRA_PEMAIN_ID, selectedPemain.getId());
        intent.putExtra(Constants.EXTRA_PEMAIN_NAMA, selectedPemain.getNama());
        intent.putExtra(Constants.EXTRA_PEMAIN_TIM, selectedPemain.getNamaTim());
        startActivity(intent);
    }

    private void loadPlayers() {
        binding.swipeRefresh.setRefreshing(true);
        repository.getPemainForOrtuOrPlayer(session.getUserId(), session.getRole(),
                new AcademyRepository.DataCallback<List<Pemain>>() {
                    @Override
                    public void onSuccess(List<Pemain> data) {
                        pemainList.clear();
                        pemainList.addAll(data);
                        if (pemainList.isEmpty()) {
                            binding.swipeRefresh.setRefreshing(false);
                            binding.sectionPilihAnak.setVisibility(View.GONE);
                            binding.cardProfilAnak.setVisibility(View.GONE);
                            binding.tvSchedTitle.setText("Profil pemain belum terhubung");
                            binding.tvSchedLoc.setText("Hubungi admin akademi untuk menautkan akun.");
                            return;
                        }

                        Pemain matched = null;
                        if (selectedPemain != null && selectedPemain.getId() != null) {
                            for (Pemain item : pemainList) {
                                if (selectedPemain.getId().equals(item.getId())) {
                                    matched = item;
                                    break;
                                }
                            }
                        }
                        selectedPemain = matched != null ? matched : pemainList.get(0);

                        if (session.isOrtu()) {
                            binding.sectionPilihAnak.setVisibility(View.VISIBLE);
                            buildChildChips();
                            updateOrtuHeader(selectedPemain);
                        } else {
                            binding.sectionPilihAnak.setVisibility(View.GONE);
                        }
                        loadPlayerDashboard(selectedPemain);
                    }

                    @Override
                    public void onError(String message) {
                        binding.swipeRefresh.setRefreshing(false);
                        Toast.makeText(BerandaPemainOrtuActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void buildChildChips() {
        binding.chipGroupAnak.removeAllViews();
        for (int i = 0; i < pemainList.size(); i++) {
            Pemain p = pemainList.get(i);
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(p.getNama() + " (" + p.getKelompokUmur() + ")");
            chip.setCheckable(true);
            chip.setChipBackgroundColor(ContextCompat.getColorStateList(this, R.color.chip_bg_selector));
            chip.setChipStrokeColor(ContextCompat.getColorStateList(this, R.color.chip_stroke_selector));
            chip.setChipStrokeWidth(getResources().getDisplayMetrics().density);
            chip.setTextColor(ContextCompat.getColorStateList(this, R.color.chip_text_selector));
            chip.setChipIcon(ContextCompat.getDrawable(this, R.drawable.ic_person));
            chip.setChipIconTint(ContextCompat.getColorStateList(this, R.color.chip_text_selector));

            boolean isSelected = (selectedPemain == null && i == 0)
                    || (selectedPemain != null && p.getId().equals(selectedPemain.getId()));
            chip.setChecked(isSelected);

            chip.setOnClickListener(v -> {
                selectedPemain = p;
                updateOrtuHeader(p);
                loadPlayerDashboard(p);
            });
            binding.chipGroupAnak.addView(chip);
        }
    }

    private void updateOrtuHeader(Pemain selected) {
        if (!session.isOrtu() || selected == null) return;
        binding.tvSubtitle.setText("Orang Tua dari " + selected.getNama() + " • " + session.getNama());
        if (pemainList.size() > 1) {
            StringBuilder names = new StringBuilder();
            for (int i = 0; i < pemainList.size(); i++) {
                if (i > 0) names.append(", ");
                names.append(pemainList.get(i).getNama());
            }
            binding.tvLabelPilihAnak.setText("Orang Tua dari: " + names + " • Pilih Anak");
        } else {
            binding.tvLabelPilihAnak.setText("Orang Tua dari: " + selected.getNama());
        }
    }

    private void loadPlayerDashboard(Pemain p) {
        if (p == null) return;

        int childIdx = pemainList.indexOf(p);
        binding.cardProfilAnak.setVisibility(View.VISIBLE);
        InitialsHelper.applyAvatarStyle(binding.tvChildAvatar, p.getNama(), Math.max(0, childIdx));
        binding.tvChildName.setText(p.getNama());
        String posisi = (p.getPosisi() != null && !p.getPosisi().isEmpty()) ? p.getPosisi() : "Pemain";
        binding.tvChildMeta.setText(posisi + " • " + p.getNamaTim());
        if (p.getTglLahir() != null && !p.getTglLahir().isEmpty()) {
            binding.tvChildBirth.setVisibility(View.VISIBLE);
            binding.tvChildBirth.setText("Lahir: " + DateUtils.formatShort(p.getTglLahir()));
        } else {
            binding.tvChildBirth.setVisibility(View.GONE);
        }
        binding.tvChildNumber.setText(p.getNoPunggung() > 0 ? "#" + p.getNoPunggung() : "-");

        repository.getJadwalByTim(p.getTimId(), new AcademyRepository.DataCallback<List<Jadwal>>() {
            @Override
            public void onSuccess(List<Jadwal> data) {
                Jadwal next = null;
                String today = DateUtils.todayIso();
                for (Jadwal j : data) {
                    if (j.getTanggal() != null && j.getTanggal().compareTo(today) >= 0) {
                        next = j;
                        break;
                    }
                }
                if (next == null && !data.isEmpty()) {
                    next = data.get(0);
                }

                if (next != null) {
                    boolean isMatch = next.isPertandingan();
                    binding.tvSchedBadge.setText(isMatch ? Jadwal.JENIS_PERTANDINGAN : Jadwal.JENIS_LATIHAN);
                    binding.tvSchedBadge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(
                            BerandaPemainOrtuActivity.this,
                            isMatch ? R.color.secondary_container : R.color.primary_container)));
                    binding.tvSchedBadge.setTextColor(ContextCompat.getColor(
                            BerandaPemainOrtuActivity.this,
                            isMatch ? R.color.on_secondary_container : R.color.on_primary_container));
                    binding.tvSchedTime.setText(DateUtils.formatDayAndTime(next.getTanggal(), next.getJam()));
                    binding.tvSchedTitle.setText(next.getDisplayTitle());
                    binding.tvSchedLoc.setText(next.getLokasi() != null ? next.getLokasi() : "-");
                } else {
                    binding.tvSchedBadge.setText("Info");
                    binding.tvSchedTime.setText("-");
                    binding.tvSchedTitle.setText("Belum ada jadwal untuk " + p.getNamaTim());
                    binding.tvSchedLoc.setText("-");
                }
            }

            @Override
            public void onError(String message) {
                // ignore minor schedule load error
            }
        });

        repository.getPenilaianByPemain(p.getId(), new AcademyRepository.DataCallback<List<Penilaian>>() {
            @Override
            public void onSuccess(List<Penilaian> data) {
                binding.swipeRefresh.setRefreshing(false);
                if (data.isEmpty()) {
                    binding.tvEvalSession.setText("Belum ada penilaian");
                    binding.tvEvalMeta.setText(p.getNama() + " • " + p.getNamaTim());
                    binding.tvScoreTeknik.setText("-");
                    binding.tvScoreFisik.setText("-");
                    binding.tvScoreDisiplin.setText("-");
                    binding.tvEvalNote.setText("Belum ada catatan pelatih.");
                    return;
                }
                Penilaian latest = data.get(0);
                binding.tvEvalSession.setText(latest.getNamaJadwal());
                binding.tvEvalMeta.setText(DateUtils.formatShort(latest.getTanggal()) + " • " + latest.getNamaPelatih());
                binding.tvScoreTeknik.setText(String.valueOf(latest.getTeknik()));
                binding.tvScoreFisik.setText(String.valueOf(latest.getFisik()));
                binding.tvScoreDisiplin.setText(String.valueOf(latest.getDisiplin()));
                String note = latest.getCatatan();
                binding.tvEvalNote.setText(note != null && !note.trim().isEmpty()
                        ? note : "Tidak ada catatan tambahan.");
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(BerandaPemainOrtuActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
