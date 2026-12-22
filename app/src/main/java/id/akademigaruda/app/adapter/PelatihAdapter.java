package id.akademigaruda.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.databinding.ItemPelatihBinding;
import id.akademigaruda.app.model.Pelatih;
import id.akademigaruda.app.utils.InitialsHelper;

public class PelatihAdapter extends RecyclerView.Adapter<PelatihAdapter.ViewHolder> {

    public interface OnPelatihActionListener {
        void onEdit(Pelatih pelatih);
        void onDelete(Pelatih pelatih);
    }

    private final List<Pelatih> items = new ArrayList<>();
    private final OnPelatihActionListener listener;

    public PelatihAdapter(OnPelatihActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Pelatih> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPelatihBinding binding = ItemPelatihBinding.inflate(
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
        private final ItemPelatihBinding binding;

        ViewHolder(ItemPelatihBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Pelatih item, int position) {
            InitialsHelper.applyAvatarStyle(binding.tvAvatar, item.getNama(), position);
            binding.tvNama.setText(item.getNama());
            String hp = item.getNoHp() != null && !item.getNoHp().isEmpty() ? item.getNoHp() : "-";
            String email = item.getEmail();
            binding.tvHpEmail.setText(email.isEmpty() ? hp : hp + " • " + email);
            binding.tvLisensi.setText(item.getLisensi() != null ? item.getLisensi() : "-");
            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(item);
            });
            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(item);
            });
        }
    }
}
