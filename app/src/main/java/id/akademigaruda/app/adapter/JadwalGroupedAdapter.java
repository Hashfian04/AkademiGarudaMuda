package id.akademigaruda.app.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ItemJadwalBinding;
import id.akademigaruda.app.databinding.ItemJadwalHeaderBinding;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.utils.DateUtils;

/**
 * Adapter RecyclerView yang mengelompokkan jadwal latihan & pertandingan berdasarkan tanggal.
 */
public class JadwalGroupedAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnJadwalClickListener {
        void onJadwalClick(Jadwal jadwal);
    }

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private static class Row {
        final int type;
        final String headerDate;
        final Jadwal jadwal;

        Row(String headerDate) {
            this.type = TYPE_HEADER;
            this.headerDate = headerDate;
            this.jadwal = null;
        }

        Row(Jadwal jadwal) {
            this.type = TYPE_ITEM;
            this.headerDate = null;
            this.jadwal = jadwal;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private final OnJadwalClickListener listener;

    public JadwalGroupedAdapter(OnJadwalClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Jadwal> data) {
        rows.clear();
        if (data != null && !data.isEmpty()) {
            Map<String, List<Jadwal>> grouped = new LinkedHashMap<>();
            for (Jadwal j : data) {
                String key = j.getTanggal() != null ? j.getTanggal() : "Lainnya";
                grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(j);
            }
            for (Map.Entry<String, List<Jadwal>> entry : grouped.entrySet()) {
                rows.add(new Row(DateUtils.formatFull(entry.getKey())));
                for (Jadwal j : entry.getValue()) {
                    rows.add(new Row(j));
                }
            }
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderVH(ItemJadwalHeaderBinding.inflate(inflater, parent, false));
        }
        return new ItemVH(ItemJadwalBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Row row = rows.get(position);
        if (holder instanceof HeaderVH) {
            ((HeaderVH) holder).binding.tvDateHeader.setText(row.headerDate);
        } else if (holder instanceof ItemVH && row.jadwal != null) {
            ((ItemVH) holder).bind(row.jadwal);
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class HeaderVH extends RecyclerView.ViewHolder {
        final ItemJadwalHeaderBinding binding;

        HeaderVH(ItemJadwalHeaderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    class ItemVH extends RecyclerView.ViewHolder {
        final ItemJadwalBinding binding;

        ItemVH(ItemJadwalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Jadwal j) {
            Context ctx = binding.getRoot().getContext();
            boolean isMatch = j.isPertandingan();
            binding.tvJenisBadge.setText(isMatch ? Jadwal.JENIS_PERTANDINGAN : Jadwal.JENIS_LATIHAN);
            binding.tvJenisBadge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(
                    ctx, isMatch ? R.color.secondary_container : R.color.primary_container)));
            binding.tvJenisBadge.setTextColor(ContextCompat.getColor(
                    ctx, isMatch ? R.color.on_secondary_container : R.color.on_primary_container));

            binding.tvWaktu.setText(DateUtils.formatDayAndTime(j.getTanggal(), j.getJam()));
            binding.tvJudul.setText(j.getDisplayTitle());
            binding.tvLokasi.setText(j.getLokasi() != null && !j.getLokasi().isEmpty() ? j.getLokasi() : "-");
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onJadwalClick(j);
            });
        }
    }
}
