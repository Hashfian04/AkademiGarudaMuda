package id.akademigaruda.app.ui.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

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
    private String selectedPelatihId = "";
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

        loadPelatih();

        binding.btnSimpan.setOnClickListener(v -> saveTim());
        binding.btnHapus.setOnClickListener(v -> confirmDelete());
    }

    private void loadPelatih() {
        repository.getAllPelatih(new AcademyRepository.DataCallback<List<Pelatih>>() {
            @Override
            public void onSuccess(List<Pelatih> data) {
                pelatihList.clear();
                pelatihList.addAll(data);
                ArrayAdapter<Pelatih> pAdapter = new ArrayAdapter<>(
                        FormTimActivity.this, android.R.layout.simple_dropdown_item_1line, pelatihList);
                binding.actPelatih.setAdapter(pAdapter);
                binding.actPelatih.setOnItemClickListener((parent, view, position, id) ->
                        selectedPelatihId = pelatihList.get(position).getId());

                if (!selectedPelatihId.isEmpty()) {
                    for (Pelatih p : pelatihList) {
                        if (selectedPelatihId.equals(p.getId())) {
                            binding.actPelatih.setText(p.toString(), false);
                            break;
                        }
                    }
                } else if (!pelatihList.isEmpty()) {
                    binding.actPelatih.setText(pelatihList.get(0).toString(), false);
                    selectedPelatihId = pelatihList.get(0).getId();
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
}
