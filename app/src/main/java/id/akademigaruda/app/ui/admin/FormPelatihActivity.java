package id.akademigaruda.app.ui.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ActivityFormPelatihBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Pelatih;
import id.akademigaruda.app.utils.Constants;

public class FormPelatihActivity extends AppCompatActivity {

    private ActivityFormPelatihBinding binding;
    private AcademyRepository repository;
    private Pelatih editingPelatih;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormPelatihBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnBack.setOnClickListener(v -> finish());

        // Saran otomatis Lisensi AFC A/B/C/PSSI D saat mengetik
        LisensiSuggestionAdapter lisensiAdapter = new LisensiSuggestionAdapter(
                Arrays.asList(Constants.LISENSI_LIST));
        binding.actLisensi.setAdapter(lisensiAdapter);

        editingPelatih = (Pelatih) getIntent().getSerializableExtra(Constants.EXTRA_PELATIH);
        if (editingPelatih != null) {
            binding.tvTitle.setText("Edit Pelatih");
            binding.btnSimpan.setText("Perbarui Pelatih");
            binding.btnHapus.setVisibility(View.VISIBLE);
            binding.tilPassword.setVisibility(View.GONE);

            binding.etNama.setText(editingPelatih.getNama());
            binding.etEmail.setText(editingPelatih.getEmail());
            binding.etNoHp.setText(editingPelatih.getNoHp());
            binding.actLisensi.setText(editingPelatih.getLisensi(), false);
        } else {
            binding.tvTitle.setText("Tambah Pelatih");
            binding.btnSimpan.setText(R.string.btn_simpan_pelatih);
            binding.btnHapus.setVisibility(View.GONE);
            binding.tilPassword.setVisibility(View.VISIBLE);
        }

        binding.btnSimpan.setOnClickListener(v -> savePelatih());
        binding.btnHapus.setOnClickListener(v -> confirmDelete());
    }

    private void savePelatih() {
        String nama = textOf(binding.etNama);
        String email = textOf(binding.etEmail);
        String password = textOf(binding.etPassword);
        String noHp = textOf(binding.etNoHp);
        String lisensi = binding.actLisensi.getText().toString().trim();

        if (TextUtils.isEmpty(nama) || TextUtils.isEmpty(email) || TextUtils.isEmpty(noHp)) {
            Toast.makeText(this, "Nama, email, dan nomor HP wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.login_error_email, Toast.LENGTH_SHORT).show();
            return;
        }
        boolean isNewUser = editingPelatih == null || TextUtils.isEmpty(editingPelatih.getUserId());
        if (isNewUser && !password.isEmpty() && password.length() < 6) {
            Toast.makeText(this, "Kata sandi minimal 6 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        Pelatih pelatih = editingPelatih != null ? editingPelatih : new Pelatih();
        pelatih.setNoHp(noHp);
        pelatih.setLisensi(lisensi);

        setLoading(true);
        repository.savePelatih(pelatih, nama, email, password, new AcademyRepository.VoidCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                String msg = isNewUser
                        ? "Pelatih & akun login tersimpan"
                        : "Data pelatih diperbarui";
                Toast.makeText(FormPelatihActivity.this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(FormPelatihActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete() {
        if (editingPelatih == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Pelatih")
                .setMessage("Hapus pelatih " + editingPelatih.getNama() + " dari daftar aktif?")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    setLoading(true);
                    repository.deletePelatih(editingPelatih.getId(), new AcademyRepository.VoidCallback() {
                        @Override
                        public void onSuccess() {
                            setLoading(false);
                            Toast.makeText(FormPelatihActivity.this, "Pelatih dihapus", Toast.LENGTH_SHORT).show();
                            finish();
                        }

                        @Override
                        public void onError(String message) {
                            setLoading(false);
                            Toast.makeText(FormPelatihActivity.this, message, Toast.LENGTH_SHORT).show();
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

    private String textOf(android.widget.EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private class LisensiSuggestionAdapter extends ArrayAdapter<String> {
        private final List<String> allItems;
        private final Filter filter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                List<String> filtered = new ArrayList<>();
                if (constraint != null) {
                    String query = constraint.toString().toLowerCase(Locale.ROOT).trim();
                    if (!query.isEmpty()) {
                        for (String item : allItems) {
                            if (item.toLowerCase(Locale.ROOT).contains(query)) {
                                filtered.add(item);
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
                    addAll((List<String>) results.values);
                }
                if (results.count > 0) {
                    notifyDataSetChanged();
                } else {
                    notifyDataSetInvalidated();
                }
            }
        };

        LisensiSuggestionAdapter(List<String> source) {
            super(FormPelatihActivity.this, android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
            this.allItems = new ArrayList<>(source);
        }

        @NonNull
        @Override
        public Filter getFilter() {
            return filter;
        }
    }
}
