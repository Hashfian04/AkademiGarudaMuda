package id.akademigaruda.app.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.R;
import id.akademigaruda.app.databinding.ItemJadwalBinding;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.utils.DateUtils;

public class JadwalMiniAdapter extends RecyclerView.Adapter<JadwalMiniAdapter.ViewHolder> {

    public interface OnJadwalClickListener {
        void onJadwalClick(Jadwal jadwal);
    }

    private final List<Jadwal> items = new ArrayList<>();
    private final OnJadwalClickListener listener;

    public JadwalMiniAdapter(OnJadwalClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Jadwal> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemJadwalBinding binding = ItemJadwalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemJadwalBinding binding;

        ViewHolder(ItemJadwalBinding binding) {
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
