package id.akademigaruda.app.ui.admin;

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
import java.util.List;
import java.util.Locale;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ActivityFormTimBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Pelatih;
import id.akademigaruda.app.model.Tim;
import id.akademigaruda.app.utils.Constants;

public class FormTimActivity extends AppCompatActivity {

    private ActivityFormTimBinding binding;
    private AcademyRepository repository;

    private final List<Pelatih> pelatihList = new ArrayList<>();
    private PelatihSuggestionAdapter pelatihAdapter;
    private String selectedPelatihId = "";
    private String selectedPelatihLabel = "";
    private Tim editingTim;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormTimBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnBack.setOnClickListener(v -> finish());

        // Dropdown Kelompok Umur U-9 s.d. U-17
        ArrayAdapter<String> kuAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, Constants.KELOMPOK_UMUR_LIST);
        binding.actKelompokUmur.setAdapter(kuAdapter);

        editingTim = (Tim) getIntent().getSerializableExtra(Constants.EXTRA_TIM);
        if (editingTim != null) {
            binding.tvTitle.setText("Edit Tim");
            binding.btnSimpan.setText("Perbarui Tim");
            binding.btnHapus.setVisibility(View.VISIBLE);
            binding.etNamaTim.setText(editingTim.getNamaTim());
            binding.actKelompokUmur.setText(editingTim.getKelompokUmur(), false);
            selectedPelatihId = editingTim.getPelatihId() != null ? editingTim.getPelatihId() : "";
        } else {
            binding.tvTitle.setText("Tambah Tim");
            binding.btnSimpan.setText(R.string.btn_simpan_tim);
            binding.btnHapus.setVisibility(View.GONE);
            binding.actKelompokUmur.setText(Constants.KELOMPOK_UMUR_LIST[2], false);
        }

        setupPelatihAutocomplete();
        loadPelatih();

        binding.btnSimpan.setOnClickListener(v -> saveTim());
        binding.btnHapus.setOnClickListener(v -> confirmDelete());
    }

    private void setupPelatihAutocomplete() {
        pelatihAdapter = new PelatihSuggestionAdapter(pelatihList);
        binding.actPelatih.setAdapter(pelatihAdapter);
        binding.actPelatih.setOnItemClickListener((parent, view, position, id) -> {
            Pelatih selected = pelatihAdapter.getItem(position);
            if (selected != null) {
                selectedPelatihId = selected.getId();
                selectedPelatihLabel = selected.toString();
            }
        });
        binding.actPelatih.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String current = s != null ? s.toString().trim() : "";
                if (!current.equals(selectedPelatihLabel)) {
                    selectedPelatihId = "";
                }
            }
        });
    }

    private void loadPelatih() {
        repository.getAllPelatih(new AcademyRepository.DataCallback<List<Pelatih>>() {
            @Override
            public void onSuccess(List<Pelatih> data) {
                pelatihList.clear();
                pelatihList.addAll(data);
                pelatihAdapter.updateSource(pelatihList);

                if (!selectedPelatihId.isEmpty()) {
                    for (Pelatih p : pelatihList) {
                        if (selectedPelatihId.equals(p.getId())) {
                            selectedPelatihLabel = p.toString();
                            binding.actPelatih.setText(selectedPelatihLabel, false);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(FormTimActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveTim() {
        String namaTim = binding.etNamaTim.getText() != null
                ? binding.etNamaTim.getText().toString().trim() : "";
        String kelompokUmur = binding.actKelompokUmur.getText().toString().trim();

        if (TextUtils.isEmpty(namaTim)) {
            Toast.makeText(this, "Nama tim wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        String pelatihInput = binding.actPelatih.getText() != null
                ? binding.actPelatih.getText().toString().trim() : "";
        if (TextUtils.isEmpty(pelatihInput)) {
            selectedPelatihId = "";
        } else if (TextUtils.isEmpty(selectedPelatihId)) {
            Pelatih exactMatch = findExactPelatihMatch(pelatihInput);
            if (exactMatch != null) {
                selectedPelatihId = exactMatch.getId();
                selectedPelatihLabel = exactMatch.toString();
            } else {
                Toast.makeText(this, "Pilih pelatih dari daftar saran", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Tim tim = editingTim != null ? editingTim : new Tim();
        tim.setNamaTim(namaTim);
        tim.setKelompokUmur(kelompokUmur);
        tim.setPelatihId(selectedPelatihId);

        setLoading(true);
        repository.saveTim(tim, new AcademyRepository.VoidCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                Toast.makeText(FormTimActivity.this, "Data tim tersimpan", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(FormTimActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete() {
        if (editingTim == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Tim")
                .setMessage("Hapus tim " + editingTim.getNamaTim() + "?")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    setLoading(true);
                    repository.deleteTim(editingTim.getId(), new AcademyRepository.VoidCallback() {
                        @Override
                        public void onSuccess() {
                            setLoading(false);
                            Toast.makeText(FormTimActivity.this, "Tim dihapus", Toast.LENGTH_SHORT).show();
                            finish();
                        }

                        @Override
                        public void onError(String message) {
                            setLoading(false);
                            Toast.makeText(FormTimActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSimpan.setEnabled(!loading);
        binding.btnHapus.setEnabled(!loading);
    }

    private Pelatih findExactPelatihMatch(String input) {
        String needle = input.trim().toLowerCase(Locale.ROOT);
        Pelatih matched = null;
        for (Pelatih p : pelatihList) {
            boolean labelMatch = p.toString().toLowerCase(Locale.ROOT).equals(needle);
            boolean emailMatch = !p.getEmail().isEmpty() && p.getEmail().toLowerCase(Locale.ROOT).equals(needle);
            boolean nameMatch = p.getNama().toLowerCase(Locale.ROOT).equals(needle);
            if (labelMatch || emailMatch || nameMatch) {
                if (matched != null) return null; // ambiguous
                matched = p;
            }
        }
        return matched;
    }

    private class PelatihSuggestionAdapter extends ArrayAdapter<Pelatih> {
        private final List<Pelatih> allItems = new ArrayList<>();
        private final Filter filter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                List<Pelatih> filtered = new ArrayList<>();
                if (constraint != null) {
                    String query = constraint.toString().toLowerCase(Locale.ROOT).trim();
                    if (!query.isEmpty()) {
                        for (Pelatih p : allItems) {
                            String nama = p.getNama().toLowerCase(Locale.ROOT);
                            String email = p.getEmail().toLowerCase(Locale.ROOT);
                            String lisensi = p.getLisensi() != null ? p.getLisensi().toLowerCase(Locale.ROOT) : "";
                            if (nama.contains(query) || email.contains(query)
                                    || lisensi.contains(query)
                                    || p.toString().toLowerCase(Locale.ROOT).contains(query)) {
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
                    addAll((List<Pelatih>) results.values);
                }
                if (results.count > 0) {
                    notifyDataSetChanged();
                } else {
                    notifyDataSetInvalidated();
                }
            }

            @Override
            public CharSequence convertResultToString(Object resultValue) {
                if (resultValue instanceof Pelatih) {
                    return resultValue.toString();
                }
                return super.convertResultToString(resultValue);
            }
        };

        PelatihSuggestionAdapter(List<Pelatih> initial) {
            super(FormTimActivity.this, android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
            updateSource(initial);
        }

        void updateSource(List<Pelatih> source) {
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
