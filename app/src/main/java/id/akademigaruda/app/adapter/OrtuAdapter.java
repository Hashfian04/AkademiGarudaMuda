package id.akademigaruda.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.databinding.ItemOrtuBinding;
import id.akademigaruda.app.model.User;
import id.akademigaruda.app.utils.InitialsHelper;

public class OrtuAdapter extends RecyclerView.Adapter<OrtuAdapter.ViewHolder> {

    public interface OnOrtuActionListener {
        void onEdit(User ortu);
        void onDelete(User ortu);
    }

    private final List<User> items = new ArrayList<>();
    private final OnOrtuActionListener listener;

    public OrtuAdapter(OnOrtuActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<User> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrtuBinding binding = ItemOrtuBinding.inflate(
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
        private final ItemOrtuBinding binding;

        ViewHolder(ItemOrtuBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(User item, int position) {
            InitialsHelper.applyAvatarStyle(binding.tvAvatar, item.getNama(), position);
            binding.tvNama.setText(item.getNama() != null ? item.getNama() : "-");
            binding.tvEmail.setText(item.getEmail() != null ? item.getEmail() : "-");
            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(item);
            });
            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(item);
            });
        }
    }
}
