package id.akademigaruda.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.databinding.ItemTimBinding;
import id.akademigaruda.app.model.Tim;

public class TimAdapter extends RecyclerView.Adapter<TimAdapter.ViewHolder> {

    public interface OnTimActionListener {
        void onEdit(Tim tim);
        void onDelete(Tim tim);
    }

    private final List<Tim> items = new ArrayList<>();
    private final OnTimActionListener listener;

    public TimAdapter(OnTimActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Tim> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTimBinding binding = ItemTimBinding.inflate(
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
        private final ItemTimBinding binding;

        ViewHolder(ItemTimBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Tim item) {
            binding.tvNamaTim.setText(item.getNamaTim());
            binding.tvKelompokUmur.setText(item.getKelompokUmur());
            binding.tvPelatih.setText(item.getNamaPelatih() + " • " + item.getJumlahPemain() + " pemain");
            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(item);
            });
            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(item);
            });
        }
    }
}
