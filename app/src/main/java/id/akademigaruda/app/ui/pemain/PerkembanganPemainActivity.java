package id.akademigaruda.app.ui.pemain;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import id.akademigaruda.app.R;
import id.akademigaruda.app.adapter.PenilaianHistoryAdapter;
import id.akademigaruda.app.databinding.ActivityPerkembanganPemainBinding;
import id.akademigaruda.app.firebase.AcademyRepository;
import id.akademigaruda.app.model.Penilaian;
import id.akademigaruda.app.utils.BottomNavHelper;
import id.akademigaruda.app.utils.Constants;
import id.akademigaruda.app.utils.DateUtils;
import id.akademigaruda.app.utils.RoleRouter;
import id.akademigaruda.app.utils.SessionManager;

public class PerkembanganPemainActivity extends AppCompatActivity {

    private ActivityPerkembanganPemainBinding binding;
    private AcademyRepository repository;
    private PenilaianHistoryAdapter historyAdapter;

    private String pemainId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPerkembanganPemainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AcademyRepository();
        SessionManager session = new SessionManager(this);

        pemainId = getIntent().getStringExtra(Constants.EXTRA_PEMAIN_ID);
        String nama = getIntent().getStringExtra(Constants.EXTRA_PEMAIN_NAMA);
        String tim = getIntent().getStringExtra(Constants.EXTRA_PEMAIN_TIM);

        if (nama != null && !nama.isEmpty()) {
            binding.tvPlayerSubtitle.setText(nama + (tim != null && !tim.isEmpty() ? " • " + tim : ""));
        }

        binding.btnBack.setOnClickListener(v -> finish());

        historyAdapter = new PenilaianHistoryAdapter();
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHistory.setAdapter(historyAdapter);

        setupChartAppearance();

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadData);

        if (session.isOrtu()) {
            binding.btnLogout.setVisibility(View.VISIBLE);
            binding.btnLogout.setOnClickListener(v -> RoleRouter.showLogoutDialog(this));
            binding.bottomNav.setVisibility(View.GONE);
            binding.bottomDivider.setVisibility(View.GONE);
        } else {
            binding.btnLogout.setVisibility(View.GONE);
            binding.bottomNav.setVisibility(View.VISIBLE);
            binding.bottomDivider.setVisibility(View.VISIBLE);
            binding.bottomNav.setSelectedItemId(R.id.nav_pemain_perkembangan);
            BottomNavHelper.setupBottomNav(binding.bottomNav);
            binding.bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_pemain_beranda) {
                    finish();
                    return true;
                } else if (id == R.id.nav_pemain_logout) {
                    RoleRouter.showLogoutDialog(this);
                    return false;
                }
                return id == R.id.nav_pemain_perkembangan;
            });
        }

        loadData();
    }

    private void setupChartAppearance() {
        binding.lineChart.getDescription().setEnabled(false);
        binding.lineChart.setTouchEnabled(true);
        binding.lineChart.setPinchZoom(true);
        binding.lineChart.setDragEnabled(true);
        binding.lineChart.getLegend().setEnabled(false); // menggunakan custom pill legend di XML
        binding.lineChart.getAxisRight().setEnabled(false);

        XAxis xAxis = binding.lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
        xAxis.setAxisLineColor(ContextCompat.getColor(this, R.color.outline_variant));

        YAxis yAxis = binding.lineChart.getAxisLeft();
        yAxis.setAxisMinimum(0f);
        yAxis.setAxisMaximum(100f);
        yAxis.setGranularity(20f);
        yAxis.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
        yAxis.setGridColor(ContextCompat.getColor(this, R.color.outline_variant_40));
        yAxis.setDrawAxisLine(false);
    }

    private void loadData() {
        if (pemainId == null || pemainId.isEmpty()) {
            binding.tvChartEmpty.setVisibility(View.VISIBLE);
            binding.lineChart.setVisibility(View.GONE);
            binding.tvEmptyHistory.setVisibility(View.VISIBLE);
            return;
        }

        binding.swipeRefresh.setRefreshing(true);
        repository.getPenilaianByPemain(pemainId, new AcademyRepository.DataCallback<List<Penilaian>>() {
            @Override
            public void onSuccess(List<Penilaian> data) {
                binding.swipeRefresh.setRefreshing(false);
                historyAdapter.submitList(data);
                binding.tvEmptyHistory.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
                renderChart(data);
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(PerkembanganPemainActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderChart(List<Penilaian> allData) {
        // Filter 3 bulan terakhir dan urutkan kronologis (lama -> baru)
        List<Penilaian> recent = new ArrayList<>();
        for (Penilaian p : allData) {
            if (DateUtils.isWithinLastThreeMonths(p.getTanggal())) {
                recent.add(p);
            }
        }
        Collections.sort(recent, Comparator.comparing(p -> p.getTanggal() != null ? p.getTanggal() : ""));

        if (recent.isEmpty()) {
            binding.lineChart.setVisibility(View.GONE);
            binding.tvChartEmpty.setVisibility(View.VISIBLE);
            return;
        }

        binding.lineChart.setVisibility(View.VISIBLE);
        binding.tvChartEmpty.setVisibility(View.GONE);

        List<Entry> eTeknik = new ArrayList<>();
        List<Entry> eFisik = new ArrayList<>();
        List<Entry> eDisiplin = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (int i = 0; i < recent.size(); i++) {
            Penilaian p = recent.get(i);
            eTeknik.add(new Entry(i, p.getTeknik()));
            eFisik.add(new Entry(i, p.getFisik()));
            eDisiplin.add(new Entry(i, p.getDisiplin()));
            labels.add(DateUtils.formatChartLabel(p.getTanggal()));
        }

        LineDataSet dsTeknik = createDataSet(eTeknik, "Teknik", R.color.chart_teknik, R.color.chart_teknik_fill);
        LineDataSet dsFisik = createDataSet(eFisik, "Fisik", R.color.chart_fisik, R.color.chart_fisik_fill);
        LineDataSet dsDisiplin = createDataSet(eDisiplin, "Disiplin", R.color.chart_disiplin, R.color.chart_disiplin_fill);

        binding.lineChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        binding.lineChart.setData(new LineData(dsTeknik, dsFisik, dsDisiplin));
        binding.lineChart.animateX(450);
        binding.lineChart.invalidate();
    }

    private LineDataSet createDataSet(List<Entry> entries, String label, int colorRes, int fillRes) {
        int lineColor = ContextCompat.getColor(this, colorRes);
        LineDataSet ds = new LineDataSet(entries, label);
        ds.setColor(lineColor);
        ds.setCircleColor(lineColor);
        ds.setCircleRadius(4f);
        ds.setLineWidth(2.5f);
        ds.setMode(entries.size() >= 3 ? LineDataSet.Mode.CUBIC_BEZIER : LineDataSet.Mode.LINEAR);
        ds.setDrawValues(false);
        ds.setDrawFilled(true);
        ds.setFillColor(ContextCompat.getColor(this, fillRes));
        ds.setHighLightColor(lineColor);
        return ds;
    }
}
