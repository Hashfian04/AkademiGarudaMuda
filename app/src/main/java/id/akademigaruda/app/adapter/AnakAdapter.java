package id.akademigaruda.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.akademigaruda.app.databinding.ItemAnakCardBinding;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.utils.DateUtils;
import id.akademigaruda.app.utils.InitialsHelper;

public class AnakAdapter extends RecyclerView.Adapter<AnakAdapter.ViewHolder> {

    public interface OnAnakClickListener {
        void onAnakClick(Pemain child);
    }

    private final List<Pemain> items = new ArrayList<>();
    private final OnAnakClickListener listener;

    public AnakAdapter(OnAnakClickListener listener) {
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
        ItemAnakCardBinding binding = ItemAnakCardBinding.inflate(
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
        private final ItemAnakCardBinding binding;

        ViewHolder(ItemAnakCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Pemain child, int position) {
            InitialsHelper.applyAvatarStyle(binding.tvAvatar, child.getNama(), position);
            binding.tvNamaAnak.setText(child.getNama());
            String posisi = (child.getPosisi() != null && !child.getPosisi().isEmpty()) ? child.getPosisi() : "Pemain";
            binding.tvMetaAnak.setText(posisi + " • " + child.getNamaTim());

            if (child.getTglLahir() != null && !child.getTglLahir().isEmpty()) {
                binding.tvBirthAnak.setVisibility(View.VISIBLE);
                binding.tvBirthAnak.setText("Lahir: " + DateUtils.formatShort(child.getTglLahir()));
            } else {
                binding.tvBirthAnak.setVisibility(View.GONE);
            }

            binding.tvNoPunggung.setText(child.getNoPunggung() > 0 ? "#" + child.getNoPunggung() : "-");

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onAnakClick(child);
            });
        }
    }
}
