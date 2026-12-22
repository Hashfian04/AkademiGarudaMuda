package id.akademigaruda.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.databinding.ItemPemainBinding;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.utils.InitialsHelper;

public class PemainAdapter extends RecyclerView.Adapter<PemainAdapter.ViewHolder> {

    public interface OnPemainClickListener {
        void onPemainClick(Pemain pemain);
    }

    private final List<Pemain> items = new ArrayList<>();
    private final OnPemainClickListener listener;

    public PemainAdapter(OnPemainClickListener listener) {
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
        ItemPemainBinding binding = ItemPemainBinding.inflate(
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
        private final ItemPemainBinding binding;

        ViewHolder(ItemPemainBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Pemain item, int position) {
            InitialsHelper.applyAvatarStyle(binding.tvAvatar, item.getNama(), position);
            binding.tvNama.setText(item.getNama());
            String posisi = item.getPosisi() != null ? item.getPosisi() : "-";
            binding.tvMeta.setText(posisi + " • " + item.getNamaTim());
            binding.tvNoPunggung.setText("#" + item.getNoPunggung());
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onPemainClick(item);
            });
        }
    }
}
