package com.example.share.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.share.R;
import com.example.share.api.model.Material;

import java.util.ArrayList;
import java.util.List;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.VH> {

    public interface OnMaterialClick {
        void onClick(Material material);
    }

    private final List<Material> items = new ArrayList<>();
    private final OnMaterialClick listener;

    public MaterialAdapter(OnMaterialClick listener) {
        this.listener = listener;
    }

    public void submit(List<Material> materials) {
        items.clear();
        if (materials != null) {
            items.addAll(materials);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_material, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Material m = items.get(position);
        h.title.setText(m.title);
        h.meta.setText(m.ownerName + " · " + (m.category == null ? "" : m.category) + " · " + m.originalName);
        h.itemView.setOnClickListener(v -> listener.onClick(m));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView meta;

        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvMaterialTitle);
            meta = itemView.findViewById(R.id.tvMaterialMeta);
        }
    }
}
