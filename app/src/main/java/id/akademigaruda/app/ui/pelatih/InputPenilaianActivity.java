package id.akademigaruda.app.ui.pelatih;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import id.akademigaruda.app.databinding.ActivityInputPenilaianBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.model.Pelatih;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.model.Penilaian;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.DateUtils;
import id.akademigaruda.app.utils.SessionManager;

public class InputPenilaianActivity extends AppCompatActivity {

    private ActivityInputPenilaianBinding binding;
    private AcademyRepository repository;
    private SessionManager session;

    private final List<Pemain> pemainList = new ArrayList<>();
    private final List<Jadwal> jadwalList = new ArrayList<>();

    private String selectedPemainId = "";
    private String selectedJadwalId = "";
    private String currentPelatihId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInputPenilaianBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        session = new SessionManager(this);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.etTanggal.setText(DateUtils.todayIso());
        binding.etTanggal.setOnClickListener(v -> showDatePicker());

        String preselectedPemainId = getIntent().getStringExtra(Constants.EXTRA_PEMAIN_ID);
        if (preselectedPemainId != null) {
            selectedPemainId = preselectedPemainId;
        }

        // Live SeekBar listeners (skala 1-100: progress 0..99 + 1)
        bindSeekBar(binding.seekTeknik, binding.tvValTeknik);
        bindSeekBar(binding.seekFisik, binding.tvValFisik);
        bindSeekBar(binding.seekDisiplin, binding.tvValDisiplin);

        loadDropdownData();

        binding.btnSimpan.setOnClickListener(v -> savePenilaian());
    }

    private void bindSeekBar(SeekBar seekBar, TextView tvValue) {
        tvValue.setText(String.valueOf(seekBar.getProgress() + 1));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                tvValue.setText(String.valueOf(progress + 1));
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) { }

            @Override
            public void onStopTrackingTouch(SeekBar sb) { }
        });
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                binding.etTanggal.setText(DateUtils.toIso(y, m, d)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadDropdownData() {
        repository.getPelatihByUserId(session.getUserId(), new AcademyRepository.DataCallback<Pelatih>() {
            @Override
            public void onSuccess(Pelatih data) {
                if (data != null && data.getId() != null) {
                    currentPelatihId = data.getId();
                } else {
                    currentPelatihId = session.getUserId();
                }
            }

            @Override
            public void onError(String message) {
                currentPelatihId = session.getUserId();
            }
        });

        repository.getAllPemain(new AcademyRepository.DataCallback<List<Pemain>>() {
            @Override
            public void onSuccess(List<Pemain> data) {
                pemainList.clear();
                pemainList.addAll(data);
                ArrayAdapter<Pemain> adapter = new ArrayAdapter<>(
                        InputPenilaianActivity.this, android.R.layout.simple_dropdown_item_1line, pemainList);
                binding.actPemain.setAdapter(adapter);
                binding.actPemain.setOnItemClickListener((parent, view, position, id) ->
                        selectedPemainId = pemainList.get(position).getId());

                if (!selectedPemainId.isEmpty()) {
                    for (Pemain p : pemainList) {
                        if (selectedPemainId.equals(p.getId())) {
                            binding.actPemain.setText(p.getDropdownLabel(), false);
                            break;
                        }
                    }
                } else if (!pemainList.isEmpty()) {
                    binding.actPemain.setText(pemainList.get(0).getDropdownLabel(), false);
                    selectedPemainId = pemainList.get(0).getId();
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(InputPenilaianActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });

        repository.getAllJadwal(new AcademyRepository.DataCallback<List<Jadwal>>() {
            @Override
            public void onSuccess(List<Jadwal> data) {
                jadwalList.clear();
                List<String> labels = new ArrayList<>();
                labels.add("Tidak terkait sesi tertentu");
                jadwalList.addAll(data);
                for (Jadwal j : data) {
                    labels.add(j.getDisplayTitle() + " • " + DateUtils.formatShort(j.getTanggal()));
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        InputPenilaianActivity.this, android.R.layout.simple_dropdown_item_1line, labels);
                binding.actJadwal.setAdapter(adapter);
                binding.actJadwal.setText(labels.get(0), false);
                binding.actJadwal.setOnItemClickListener((parent, view, position, id) -> {
                    if (position == 0) {
                        selectedJadwalId = "";
                    } else {
                        selectedJadwalId = jadwalList.get(position - 1).getId();
                    }
                });
            }

            @Override
            public void onError(String message) {
                // Opsional, tidak menghambat pengisian nilai
            }
        });
    }

    private void savePenilaian() {
        if (TextUtils.isEmpty(selectedPemainId)) {
            Toast.makeText(this, "Pilih pemain terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }
        String tanggal = binding.etTanggal.getText() != null
                ? binding.etTanggal.getText().toString().trim() : DateUtils.todayIso();
        int teknik = binding.seekTeknik.getProgress() + 1;
        int fisik = binding.seekFisik.getProgress() + 1;
        int disiplin = binding.seekDisiplin.getProgress() + 1;
        String catatan = binding.etCatatan.getText() != null
                ? binding.etCatatan.getText().toString().trim() : "";

        Penilaian penilaian = new Penilaian(
                null,
                selectedPemainId,
                currentPelatihId,
                selectedJadwalId,
                tanggal,
                teknik,
                fisik,
                disiplin,
                catatan
        );

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSimpan.setEnabled(false);

        repository.savePenilaian(penilaian, new AcademyRepository.VoidCallback() {
            @Override
            public void onSuccess() {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSimpan.setEnabled(true);
                Toast.makeText(InputPenilaianActivity.this, "Penilaian berhasil disimpan", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSimpan.setEnabled(true);
                Toast.makeText(InputPenilaianActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
