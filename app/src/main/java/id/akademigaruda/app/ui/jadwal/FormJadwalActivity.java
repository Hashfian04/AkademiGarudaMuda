package id.akademigaruda.app.ui.jadwal;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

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
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.DateUtils;
import id.akademigaruda.app.utils.SessionManager;

public class FormJadwalActivity extends AppCompatActivity {

    private ActivityFormJadwalBinding binding;
    private AcademyRepository repository;

    private final List<Tim> timList = new ArrayList<>();
    private String selectedTimId = "";
    private Jadwal editingJadwal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormJadwalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        SessionManager session = new SessionManager(this);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.etTanggal.setOnClickListener(v -> showDatePicker());
        binding.etJam.setOnClickListener(v -> showTimePicker());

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

        loadTim();

        binding.btnSimpan.setOnClickListener(v -> saveJadwal());
        binding.btnHapus.setOnClickListener(v -> confirmDelete());
    }

    private void loadTim() {
        repository.getAllTim(new AcademyRepository.DataCallback<List<Tim>>() {
            @Override
            public void onSuccess(List<Tim> data) {
                timList.clear();
                timList.addAll(data);
                ArrayAdapter<Tim> adapter = new ArrayAdapter<>(
                        FormJadwalActivity.this, android.R.layout.simple_dropdown_item_1line, timList);
                binding.actTim.setAdapter(adapter);
                binding.actTim.setOnItemClickListener((parent, view, position, id) ->
                        selectedTimId = timList.get(position).getId());

                if (!selectedTimId.isEmpty()) {
                    for (Tim t : timList) {
                        if (selectedTimId.equals(t.getId())) {
                            binding.actTim.setText(t.toString(), false);
                            break;
                        }
                    }
                } else if (!timList.isEmpty()) {
                    binding.actTim.setText(timList.get(0).toString(), false);
                    selectedTimId = timList.get(0).getId();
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

        if (TextUtils.isEmpty(selectedTimId) || TextUtils.isEmpty(tanggal)
                || TextUtils.isEmpty(jam) || TextUtils.isEmpty(lokasi)) {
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
}
