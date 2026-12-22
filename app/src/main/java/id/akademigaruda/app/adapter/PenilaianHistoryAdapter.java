package id.akademigaruda.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.databinding.ItemPenilaianHistoryBinding;
import id.akademigaruda.app.model.Penilaian;
import id.akademigaruda.app.utils.DateUtils;

public class PenilaianHistoryAdapter extends RecyclerView.Adapter<PenilaianHistoryAdapter.ViewHolder> {

    private final List<Penilaian> items = new ArrayList<>();

    public void submitList(List<Penilaian> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPenilaianHistoryBinding binding = ItemPenilaianHistoryBinding.inflate(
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

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPenilaianHistoryBinding binding;

        ViewHolder(ItemPenilaianHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Penilaian item) {
            binding.tvSesi.setText(item.getNamaJadwal());
            binding.tvMeta.setText(DateUtils.formatShort(item.getTanggal()) + " • " + item.getNamaPelatih());
            binding.tvRataRata.setText("Ø " + item.getRataRata());
            binding.tvTeknik.setText(String.valueOf(item.getTeknik()));
            binding.tvFisik.setText(String.valueOf(item.getFisik()));
            binding.tvDisiplin.setText(String.valueOf(item.getDisiplin()));

            String note = item.getCatatan();
            if (note != null && !note.trim().isEmpty()) {
                binding.tvCatatan.setVisibility(View.VISIBLE);
                binding.tvCatatan.setText(note);
            } else {
                binding.tvCatatan.setVisibility(View.GONE);
            }
        }
    }
}
