package id.akademigaruda.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.databinding.ItemPemainNilaiBinding;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.utils.InitialsHelper;

public class PemainNilaiAdapter extends RecyclerView.Adapter<PemainNilaiAdapter.ViewHolder> {

    public interface OnNilaiClickListener {
        void onNilaiClick(Pemain pemain);
    }

    private final List<Pemain> items = new ArrayList<>();
    private final OnNilaiClickListener listener;

    public PemainNilaiAdapter(OnNilaiClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Pemain> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPemainNilaiBinding binding = ItemPemainNilaiBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position), position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPemainNilaiBinding binding;

        ViewHolder(ItemPemainNilaiBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Pemain item, int position) {
            InitialsHelper.applyAvatarStyle(binding.tvAvatar, item.getNama(), position);
            binding.tvNama.setText(item.getNama());
            String posisi = item.getPosisi() != null ? item.getPosisi() : "-";
            binding.tvMeta.setText(posisi + " • #" + item.getNoPunggung());
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onNilaiClick(item);
            });
            binding.btnNilai.setOnClickListener(v -> {
                if (listener != null) listener.onNilaiClick(item);
            });
        }
    }
}
