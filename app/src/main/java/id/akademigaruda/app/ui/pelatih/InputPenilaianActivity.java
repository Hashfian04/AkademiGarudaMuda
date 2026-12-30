package id.akademigaruda.app.ui.pelatih;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ActivityInputPenilaianBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.model.Pelatih;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.model.Penilaian;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.DateUtils;
import id.akademigaruda.app.utils.SessionManager;

public class InputPenilaianActivity extends AppCompatActivity {

    private ActivityInputPenilaianBinding binding;
    private AcademyRepository repository;
    private SessionManager session;

    private final List<Pemain> pemainList = new ArrayList<>();
    private final List<Jadwal> jadwalList = new ArrayList<>();
    private PemainSuggestionAdapter pemainAdapter;

    private String selectedPemainId = "";
    private String selectedPemainLabel = "";
    private String selectedJadwalId = "";
    private String currentPelatihId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInputPenilaianBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        session = new SessionManager(this);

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

        setupPemainAutocomplete();
        loadDropdownData();

        binding.btnSimpan.setOnClickListener(v -> savePenilaian());
        BottomNavHelper.setupPelatihBottomNav(this, binding.bottomNav, R.id.nav_pelatih_penilaian);
    }

    private void setupPemainAutocomplete() {
        pemainAdapter = new PemainSuggestionAdapter(pemainList);
        binding.actPemain.setAdapter(pemainAdapter);
        binding.actPemain.setOnItemClickListener((parent, view, position, id) -> {
            Pemain selected = pemainAdapter.getItem(position);
            if (selected != null) {
                selectedPemainId = selected.getId();
                selectedPemainLabel = selected.getDropdownLabel();
            }
        });
        binding.actPemain.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String current = s != null ? s.toString().trim() : "";
                if (!current.equals(selectedPemainLabel)) {
                    selectedPemainId = "";
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setupPelatihBottomNav(this, binding.bottomNav, R.id.nav_pelatih_penilaian);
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
                pemainAdapter.updateSource(pemainList);

                if (!selectedPemainId.isEmpty()) {
                    for (Pemain p : pemainList) {
                        if (selectedPemainId.equals(p.getId())) {
                            selectedPemainLabel = p.getDropdownLabel();
                            binding.actPemain.setText(selectedPemainLabel, false);
                            break;
                        }
                    }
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
        String pemainInput = binding.actPemain.getText() != null
                ? binding.actPemain.getText().toString().trim() : "";
        if (TextUtils.isEmpty(selectedPemainId) && !TextUtils.isEmpty(pemainInput)) {
            Pemain exactMatch = findExactPemainMatch(pemainInput);
            if (exactMatch != null) {
                selectedPemainId = exactMatch.getId();
                selectedPemainLabel = exactMatch.getDropdownLabel();
            }
        }
        if (TextUtils.isEmpty(selectedPemainId)) {
            Toast.makeText(this, "Pilih pemain dari daftar saran", Toast.LENGTH_SHORT).show();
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

    private Pemain findExactPemainMatch(String input) {
        String needle = input.trim().toLowerCase(Locale.ROOT);
        Pemain matched = null;
        for (Pemain p : pemainList) {
            boolean labelMatch = p.getDropdownLabel().toLowerCase(Locale.ROOT).equals(needle);
            boolean nameMatch = p.getNama().toLowerCase(Locale.ROOT).equals(needle);
            if (labelMatch || nameMatch) {
                if (matched != null) return null;
                matched = p;
            }
        }
        return matched;
    }

    private class PemainSuggestionAdapter extends ArrayAdapter<Pemain> {
        private final List<Pemain> allItems = new ArrayList<>();
        private final Filter filter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                List<Pemain> filtered = new ArrayList<>();
                if (constraint != null) {
                    String query = constraint.toString().toLowerCase(Locale.ROOT).trim();
                    if (!query.isEmpty()) {
                        for (Pemain p : allItems) {
                            String nama = p.getNama().toLowerCase(Locale.ROOT);
                            String posisi = p.getPosisi() != null ? p.getPosisi().toLowerCase(Locale.ROOT) : "";
                            String tim = p.getNamaTim().toLowerCase(Locale.ROOT);
                            String no = String.valueOf(p.getNoPunggung());
                            if (nama.contains(query) || posisi.contains(query)
                                    || tim.contains(query) || no.contains(query)
                                    || p.getDropdownLabel().toLowerCase(Locale.ROOT).contains(query)) {
                                filtered.add(p);
                            }
                        }
                    }
                }
                results.values = filtered;
                results.count = filtered.size();
                return results;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void publishResults(CharSequence constraint, FilterResults results) {
                clear();
                if (results.values != null) {
                    addAll((List<Pemain>) results.values);
                }
                if (results.count > 0) {
                    notifyDataSetChanged();
                } else {
                    notifyDataSetInvalidated();
                }
            }

            @Override
            public CharSequence convertResultToString(Object resultValue) {
                if (resultValue instanceof Pemain) {
                    return ((Pemain) resultValue).getDropdownLabel();
                }
                return super.convertResultToString(resultValue);
            }
        };

        PemainSuggestionAdapter(List<Pemain> initial) {
            super(InputPenilaianActivity.this, android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
            updateSource(initial);
        }

        void updateSource(List<Pemain> source) {
            allItems.clear();
            if (source != null) {
                allItems.addAll(source);
            }
        }

        @NonNull
        @Override
        public Filter getFilter() {
            return filter;
        }
    }
}
