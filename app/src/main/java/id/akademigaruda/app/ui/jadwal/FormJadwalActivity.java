package id.akademigaruda.app.ui.jadwal;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ActivityFormJadwalBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.model.Tim;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.DateUtils;
import id.akademigaruda.app.utils.SessionManager;

public class FormJadwalActivity extends AppCompatActivity {

    private ActivityFormJadwalBinding binding;
    private AcademyRepository repository;
    private SessionManager session;

    private final List<Tim> timList = new ArrayList<>();
    private TimSuggestionAdapter timAdapter;
    private String selectedTimId = "";
    private String selectedTimLabel = "";
    private Jadwal editingJadwal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormJadwalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        session = new SessionManager(this);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.etTanggal.setOnClickListener(v -> showDatePicker());
        binding.etJam.setOnClickListener(v -> showTimePicker());

        if (session.isPelatih()) {
            binding.btnBack.setVisibility(View.GONE);
            binding.logoContainer.setVisibility(View.VISIBLE);
            binding.bottomNav.setVisibility(View.VISIBLE);
            binding.bottomDivider.setVisibility(View.VISIBLE);
            BottomNavHelper.setupPelatihBottomNav(this, binding.bottomNav, R.id.nav_pelatih_jadwal);
        } else {
            binding.btnBack.setVisibility(View.VISIBLE);
            binding.logoContainer.setVisibility(View.GONE);
            binding.bottomNav.setVisibility(View.GONE);
            binding.bottomDivider.setVisibility(View.GONE);
        }

        editingJadwal = (Jadwal) getIntent().getSerializableExtra(Constants.EXTRA_JADWAL);
        if (editingJadwal != null) {
            binding.tvTitle.setText("Edit Jadwal");
            selectedTimId = editingJadwal.getTimId() != null ? editingJadwal.getTimId() : "";
            binding.etTanggal.setText(editingJadwal.getTanggal());
            binding.etJam.setText(editingJadwal.getJam());
            binding.etLokasi.setText(editingJadwal.getLokasi());
            binding.toggleJenis.check(editingJadwal.isPertandingan()
                    ? R.id.btnPertandingan : R.id.btnLatihan);
            binding.btnHapus.setVisibility(session.isAdmin() ? View.VISIBLE : View.GONE);
        } else {
            binding.tvTitle.setText("Tambah Jadwal");
            binding.etTanggal.setText(DateUtils.todayIso());
            binding.etJam.setText("16:00");
            binding.toggleJenis.check(R.id.btnLatihan);
        }

        setupTimAutocomplete();
        loadTim();

        binding.btnSimpan.setOnClickListener(v -> saveJadwal());
        binding.btnHapus.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isPelatih()) {
            BottomNavHelper.setupPelatihBottomNav(this, binding.bottomNav, R.id.nav_pelatih_jadwal);
        }
    }

    private void setupTimAutocomplete() {
        timAdapter = new TimSuggestionAdapter(timList);
        binding.actTim.setAdapter(timAdapter);
        binding.actTim.setOnItemClickListener((parent, view, position, id) -> {
            Tim selected = timAdapter.getItem(position);
            if (selected != null) {
                selectedTimId = selected.getId();
                selectedTimLabel = selected.toString();
            }
        });
        binding.actTim.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String current = s != null ? s.toString().trim() : "";
                if (!current.equals(selectedTimLabel)) {
                    selectedTimId = "";
                }
            }
        });
    }

    private void loadTim() {
        repository.getAllTim(new AcademyRepository.DataCallback<List<Tim>>() {
            @Override
            public void onSuccess(List<Tim> data) {
                timList.clear();
                timList.addAll(data);
                timAdapter.updateSource(timList);

                if (!selectedTimId.isEmpty()) {
                    for (Tim t : timList) {
                        if (selectedTimId.equals(t.getId())) {
                            selectedTimLabel = t.toString();
                            binding.actTim.setText(selectedTimLabel, false);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(FormJadwalActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                binding.etTanggal.setText(DateUtils.toIso(y, m, d)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) ->
                binding.etJam.setText(String.format(Locale.US, "%02d:%02d", hour, minute)),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
    }

    private void saveJadwal() {
        String tanggal = binding.etTanggal.getText() != null
                ? binding.etTanggal.getText().toString().trim() : "";
        String jam = binding.etJam.getText() != null
                ? binding.etJam.getText().toString().trim() : "";
        String lokasi = binding.etLokasi.getText() != null
                ? binding.etLokasi.getText().toString().trim() : "";
        String jenis = binding.toggleJenis.getCheckedButtonId() == R.id.btnPertandingan
                ? Jadwal.JENIS_PERTANDINGAN : Jadwal.JENIS_LATIHAN;

        String timInput = binding.actTim.getText() != null
                ? binding.actTim.getText().toString().trim() : "";
        if (TextUtils.isEmpty(selectedTimId) && !TextUtils.isEmpty(timInput)) {
            Tim exactMatch = findExactTimMatch(timInput);
            if (exactMatch != null) {
                selectedTimId = exactMatch.getId();
                selectedTimLabel = exactMatch.toString();
            }
        }

        if (TextUtils.isEmpty(selectedTimId)) {
            Toast.makeText(this, "Pilih tim dari daftar saran", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(tanggal) || TextUtils.isEmpty(jam) || TextUtils.isEmpty(lokasi)) {
            Toast.makeText(this, "Lengkapi semua field jadwal", Toast.LENGTH_SHORT).show();
            return;
        }

        Jadwal jadwal = editingJadwal != null ? editingJadwal : new Jadwal();
        jadwal.setTimId(selectedTimId);
        jadwal.setJenis(jenis);
        jadwal.setTanggal(tanggal);
        jadwal.setJam(jam);
        jadwal.setLokasi(lokasi);

        binding.btnSimpan.setEnabled(false);
        repository.saveJadwal(jadwal, new AcademyRepository.VoidCallback() {
            @Override
            public void onSuccess() {
                binding.btnSimpan.setEnabled(true);
                Toast.makeText(FormJadwalActivity.this, "Jadwal berhasil disimpan", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                binding.btnSimpan.setEnabled(true);
                Toast.makeText(FormJadwalActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete() {
        if (editingJadwal == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Jadwal")
                .setMessage("Hapus jadwal " + editingJadwal.getDisplayTitle() + "?")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) ->
                        repository.deleteJadwal(editingJadwal.getId(), new AcademyRepository.VoidCallback() {
                            @Override
                            public void onSuccess() {
                                Toast.makeText(FormJadwalActivity.this, "Jadwal dihapus", Toast.LENGTH_SHORT).show();
                                finish();
                            }

                            @Override
                            public void onError(String message) {
                                Toast.makeText(FormJadwalActivity.this, message, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .show();
    }

    private Tim findExactTimMatch(String input) {
        String needle = input.trim().toLowerCase(Locale.ROOT);
        Tim matched = null;
        for (Tim t : timList) {
            boolean labelMatch = t.toString().toLowerCase(Locale.ROOT).equals(needle);
            boolean nameMatch = t.getNamaTim() != null && t.getNamaTim().toLowerCase(Locale.ROOT).equals(needle);
            if (labelMatch || nameMatch) {
                if (matched != null) return null;
                matched = t;
            }
        }
        return matched;
    }

    private class TimSuggestionAdapter extends ArrayAdapter<Tim> {
        private final List<Tim> allItems = new ArrayList<>();
        private final Filter filter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                List<Tim> filtered = new ArrayList<>();
                if (constraint != null) {
                    String query = constraint.toString().toLowerCase(Locale.ROOT).trim();
                    if (!query.isEmpty()) {
                        for (Tim t : allItems) {
                            String nama = t.getNamaTim() != null ? t.getNamaTim().toLowerCase(Locale.ROOT) : "";
                            String ku = t.getKelompokUmur() != null ? t.getKelompokUmur().toLowerCase(Locale.ROOT) : "";
                            if (nama.contains(query) || ku.contains(query)
                                    || t.toString().toLowerCase(Locale.ROOT).contains(query)) {
                                filtered.add(t);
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
                    addAll((List<Tim>) results.values);
                }
                if (results.count > 0) {
                    notifyDataSetChanged();
                } else {
                    notifyDataSetInvalidated();
                }
            }

            @Override
            public CharSequence convertResultToString(Object resultValue) {
                if (resultValue instanceof Tim) {
                    return resultValue.toString();
                }
                return super.convertResultToString(resultValue);
            }
        };

        TimSuggestionAdapter(List<Tim> initial) {
            super(FormJadwalActivity.this, android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
            updateSource(initial);
        }

        void updateSource(List<Tim> source) {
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
