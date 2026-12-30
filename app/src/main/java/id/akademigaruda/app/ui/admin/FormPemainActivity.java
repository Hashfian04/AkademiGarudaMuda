package id.akademigaruda.app.ui.admin;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ActivityFormPemainBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.firebase.FirebaseAuthHelper;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.model.Tim;
import id.akademigaruda.app.model.User;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.DateUtils;

public class FormPemainActivity extends AppCompatActivity {

    private ActivityFormPemainBinding binding;
    private AcademyRepository repository;

    private Pemain editingPemain;
    private final List<Tim> timList = new ArrayList<>();
    private final List<User> ortuList = new ArrayList<>();
    private SuggestionAdapter<Tim> timAdapter;
    private SuggestionAdapter<User> ortuAdapter;
    private String selectedTimId = "";
    private String selectedTimLabel = "";
    private String selectedOrtuId = "";
    private String selectedOrtuLabel = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormPemainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        binding.btnBack.setOnClickListener(v -> finish());

        // Saran otomatis Posisi saat mengetik
        SuggestionAdapter<String> posisiAdapter = new SuggestionAdapter<>(
                Arrays.asList(Constants.POSISI_LIST),
                new SearchMatcher<String>() {
                    @Override
                    public boolean matches(String item, String query) {
                        return item.toLowerCase(Locale.ROOT).contains(query);
                    }

                    @Override
                    public String label(String item) {
                        return item;
                    }
                });
        binding.actPosisi.setAdapter(posisiAdapter);

        // Date picker tanggal lahir
        binding.etTglLahir.setOnClickListener(v -> showDatePicker());

        // Cek mode edit
        editingPemain = (Pemain) getIntent().getSerializableExtra(Constants.EXTRA_PEMAIN);
        if (editingPemain != null) {
            binding.tvTitle.setText("Edit Pemain");
            binding.btnHapus.setVisibility(View.VISIBLE);
            binding.tilPassword.setVisibility(View.GONE);
            binding.etNama.setText(editingPemain.getNama());
            binding.etEmail.setText(editingPemain.getEmail());
            binding.etTglLahir.setText(editingPemain.getTglLahir());
            binding.etNoPunggung.setText(String.valueOf(editingPemain.getNoPunggung()));
            binding.actPosisi.setText(editingPemain.getPosisi(), false);
            selectedTimId = editingPemain.getTimId();
            selectedOrtuId = editingPemain.getOrtuId();
        } else {
            binding.tvTitle.setText("Tambah Pemain");
            binding.btnHapus.setVisibility(View.GONE);
            binding.tilPassword.setVisibility(View.VISIBLE);
        }

        setupTimAutocomplete();
        setupOrtuAutocomplete();
        loadTimAndOrtu();

        binding.btnTambahOrtu.setOnClickListener(v -> showAddOrtuDialog());
        binding.btnSimpan.setOnClickListener(v -> savePemain());
        binding.btnHapus.setOnClickListener(v -> confirmDelete());
    }

    private void setupTimAutocomplete() {
        timAdapter = new SuggestionAdapter<>(timList, new SearchMatcher<Tim>() {
            @Override
            public boolean matches(Tim t, String query) {
                String nama = t.getNamaTim() != null ? t.getNamaTim().toLowerCase(Locale.ROOT) : "";
                String ku = t.getKelompokUmur() != null ? t.getKelompokUmur().toLowerCase(Locale.ROOT) : "";
                return nama.contains(query) || ku.contains(query)
                        || t.toString().toLowerCase(Locale.ROOT).contains(query);
            }

            @Override
            public String label(Tim t) {
                return t.toString();
            }
        });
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

    private void setupOrtuAutocomplete() {
        ortuAdapter = new SuggestionAdapter<>(ortuList, new SearchMatcher<User>() {
            @Override
            public boolean matches(User u, String query) {
                String nama = u.getNama() != null ? u.getNama().toLowerCase(Locale.ROOT) : "";
                String email = u.getEmail() != null ? u.getEmail().toLowerCase(Locale.ROOT) : "";
                return nama.contains(query) || email.contains(query)
                        || u.getDisplayLabel().toLowerCase(Locale.ROOT).contains(query);
            }

            @Override
            public String label(User u) {
                return u.getDisplayLabel();
            }
        });
        binding.actOrtu.setAdapter(ortuAdapter);
        binding.actOrtu.setOnItemClickListener((parent, view, position, id) -> {
            User selected = ortuAdapter.getItem(position);
            if (selected != null) {
                selectedOrtuId = selected.getId();
                selectedOrtuLabel = selected.getDisplayLabel();
            }
        });
        binding.actOrtu.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String current = s != null ? s.toString().trim() : "";
                if (!current.equals(selectedOrtuLabel)) {
                    selectedOrtuId = "";
                }
            }
        });
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR) - 12;
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (view, y, m, d) ->
                binding.etTglLahir.setText(DateUtils.toIso(y, m, d)), year, month, day).show();
    }

    private void loadTimAndOrtu() {
        repository.getAllTim(new AcademyRepository.DataCallback<List<Tim>>() {
            @Override
            public void onSuccess(List<Tim> data) {
                timList.clear();
                timList.addAll(data);
                timAdapter.updateSource(timList);

                if (selectedTimId != null && !selectedTimId.isEmpty()) {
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
                Toast.makeText(FormPemainActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });

        repository.getUsersByRole(User.ROLE_ORTU, new AcademyRepository.DataCallback<List<User>>() {
            @Override
            public void onSuccess(List<User> data) {
                ortuList.clear();
                ortuList.addAll(data);
                ortuAdapter.updateSource(ortuList);

                if (selectedOrtuId != null && !selectedOrtuId.isEmpty()) {
                    for (User u : ortuList) {
                        if (selectedOrtuId.equals(u.getId())) {
                            selectedOrtuLabel = u.getDisplayLabel();
                            binding.actOrtu.setText(selectedOrtuLabel, false);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(FormPemainActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void savePemain() {
        String nama = textOf(binding.etNama);
        String email = textOf(binding.etEmail);
        String password = textOf(binding.etPassword);
        String tglLahir = textOf(binding.etTglLahir);
        String noStr = textOf(binding.etNoPunggung);
        String posisi = binding.actPosisi.getText().toString().trim();

        if (TextUtils.isEmpty(nama) || TextUtils.isEmpty(email) || TextUtils.isEmpty(noStr)) {
            Toast.makeText(this, "Nama, email, dan nomor punggung wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.login_error_email, Toast.LENGTH_SHORT).show();
            return;
        }
        boolean isNewUser = editingPemain == null || TextUtils.isEmpty(editingPemain.getUserId());
        if (isNewUser && !password.isEmpty() && password.length() < 6) {
            Toast.makeText(this, "Kata sandi minimal 6 karakter", Toast.LENGTH_SHORT).show();
            return;
        }
        String timInput = textOf(binding.actTim);
        if (TextUtils.isEmpty(selectedTimId) && !TextUtils.isEmpty(timInput)) {
            Tim exactTim = findExactTimMatch(timInput);
            if (exactTim != null) {
                selectedTimId = exactTim.getId();
                selectedTimLabel = exactTim.toString();
            }
        }
        if (TextUtils.isEmpty(selectedTimId)) {
            Toast.makeText(this, "Pilih tim dari daftar saran", Toast.LENGTH_SHORT).show();
            return;
        }

        int noPunggung;
        try {
            noPunggung = Integer.parseInt(noStr);
            if (noPunggung < 1 || noPunggung > 99) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Nomor punggung harus antara 1–99", Toast.LENGTH_SHORT).show();
            return;
        }

        String ortuInput = textOf(binding.actOrtu);
        if (TextUtils.isEmpty(ortuInput)) {
            selectedOrtuId = "";
        } else if (TextUtils.isEmpty(selectedOrtuId)) {
            User exactMatch = findExactOrtuMatch(ortuInput);
            if (exactMatch != null) {
                selectedOrtuId = exactMatch.getId();
                selectedOrtuLabel = exactMatch.getDisplayLabel();
            } else {
                Toast.makeText(this, "Pilih akun orang tua dari daftar saran atau buat akun baru",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Pemain pemain = editingPemain != null ? editingPemain : new Pemain();
        pemain.setTimId(selectedTimId);
        pemain.setOrtuId(selectedOrtuId != null ? selectedOrtuId : "");
        pemain.setTglLahir(tglLahir);
        pemain.setPosisi(posisi);
        pemain.setNoPunggung(noPunggung);

        setLoading(true);
        repository.savePemain(pemain, nama, email, password, new AcademyRepository.VoidCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                String msg = isNewUser
                        ? "Pemain & akun login berhasil disimpan"
                        : "Data pemain berhasil diperbarui";
                Toast.makeText(FormPemainActivity.this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(FormPemainActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddOrtuDialog() {
        int pad = Math.round(16 * getResources().getDisplayMetrics().density);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(pad, pad / 2, pad, 0);

        TextInputLayout tilNama = new TextInputLayout(this);
        tilNama.setHint(getString(R.string.label_nama_ortu));
        TextInputEditText etNamaOrtu = new TextInputEditText(this);
        etNamaOrtu.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        tilNama.addView(etNamaOrtu);
        container.addView(tilNama);

        TextInputLayout tilEmail = new TextInputLayout(this);
        tilEmail.setHint(getString(R.string.label_email_akun));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = pad / 2;
        tilEmail.setLayoutParams(lp);
        TextInputEditText etEmailOrtu = new TextInputEditText(this);
        etEmailOrtu.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        tilEmail.addView(etEmailOrtu);
        container.addView(tilEmail);

        TextInputLayout tilPass = new TextInputLayout(this);
        tilPass.setHint(getString(R.string.label_password_akun));
        tilPass.setHelperText(getString(R.string.helper_password_default));
        tilPass.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        LinearLayout.LayoutParams lpPass = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpPass.topMargin = pad / 2;
        tilPass.setLayoutParams(lpPass);
        TextInputEditText etPassOrtu = new TextInputEditText(this);
        etPassOrtu.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        tilPass.addView(etPassOrtu);
        container.addView(tilPass);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Tambah Akun Orang Tua")
                .setView(container)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_save, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String namaOrtu = textOf(etNamaOrtu);
            String emailOrtu = textOf(etEmailOrtu);
            String passOrtu = textOf(etPassOrtu);

            if (TextUtils.isEmpty(namaOrtu) || TextUtils.isEmpty(emailOrtu)) {
                Toast.makeText(this, "Nama dan email orang tua wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(emailOrtu).matches()) {
                Toast.makeText(this, R.string.login_error_email, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!passOrtu.isEmpty() && passOrtu.length() < 6) {
                Toast.makeText(this, "Kata sandi minimal 6 karakter", Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            User newOrtu = new User(null, emailOrtu, namaOrtu, User.ROLE_ORTU);
            repository.saveOrtu(newOrtu, passOrtu, new AcademyRepository.DataCallback<User>() {
                @Override
                public void onSuccess(User created) {
                    ortuList.add(created);
                    ortuAdapter.updateSource(ortuList);
                    selectedOrtuId = created.getId();
                    selectedOrtuLabel = created.getDisplayLabel();
                    binding.actOrtu.setText(selectedOrtuLabel, false);
                    String usedPass = passOrtu.isEmpty() ? FirebaseAuthHelper.DEFAULT_PASSWORD : passOrtu;
                    Toast.makeText(FormPemainActivity.this,
                            "Akun orang tua dibuat (sandi: " + usedPass + ")", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                }

                @Override
                public void onError(String message) {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    Toast.makeText(FormPemainActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        }));
        dialog.show();
    }

    private void confirmDelete() {
        if (editingPemain == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Pemain")
                .setMessage("Hapus data pemain " + editingPemain.getNama() + "?")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    setLoading(true);
                    repository.deletePemain(editingPemain.getId(), new AcademyRepository.VoidCallback() {
                        @Override
                        public void onSuccess() {
                            setLoading(false);
                            Toast.makeText(FormPemainActivity.this, "Pemain berhasil dihapus", Toast.LENGTH_SHORT).show();
                            finish();
                        }

                        @Override
                        public void onError(String message) {
                            setLoading(false);
                            Toast.makeText(FormPemainActivity.this, message, Toast.LENGTH_SHORT).show();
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

    private User findExactOrtuMatch(String input) {
        String needle = input.trim().toLowerCase(Locale.ROOT);
        for (User u : ortuList) {
            if (u.getDisplayLabel().toLowerCase(Locale.ROOT).equals(needle)
                    || (u.getEmail() != null && u.getEmail().toLowerCase(Locale.ROOT).equals(needle))) {
                return u;
            }
        }
        return null;
    }

    private String textOf(android.widget.EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private interface SearchMatcher<T> {
        boolean matches(T item, String query);
        String label(T item);
    }

    private class SuggestionAdapter<T> extends ArrayAdapter<T> {
        private final List<T> allItems = new ArrayList<>();
        private final SearchMatcher<T> matcher;
        private final Filter filter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                List<T> filtered = new ArrayList<>();
                if (constraint != null) {
                    String query = constraint.toString().toLowerCase(Locale.ROOT).trim();
                    if (!query.isEmpty()) {
                        for (T item : allItems) {
                            if (matcher.matches(item, query)) {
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
                    addAll((List<T>) results.values);
                }
                if (results.count > 0) {
                    notifyDataSetChanged();
                } else {
                    notifyDataSetInvalidated();
                }
            }

            @Override
            @SuppressWarnings("unchecked")
            public CharSequence convertResultToString(Object resultValue) {
                try {
                    return matcher.label((T) resultValue);
                } catch (ClassCastException e) {
                    return super.convertResultToString(resultValue);
                }
            }
        };

        SuggestionAdapter(List<T> initial, SearchMatcher<T> matcher) {
            super(FormPemainActivity.this, android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
            this.matcher = matcher;
            updateSource(initial);
        }

        void updateSource(List<T> source) {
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
