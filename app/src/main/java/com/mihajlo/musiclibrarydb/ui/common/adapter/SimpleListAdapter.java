package com.mihajlo.musiclibrarydb.ui.common.adapter;

import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SimpleListAdapter extends RecyclerView.Adapter<SimpleListAdapter.VH> {

    public interface OnItemClick {
        void onClick(int position, String value);
    }

    private final List<String> data = new ArrayList<>();
    private OnItemClick onItemClick;

    public void setItems(List<String> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    public void setOnItemClick(OnItemClick onItemClick) {
        this.onItemClick = onItemClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView tv = new TextView(parent.getContext());
        int pad = (int) (16 * parent.getResources().getDisplayMetrics().density);
        tv.setPadding(pad, pad, pad, pad);
        tv.setTextSize(16);
        return new VH(tv);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        String value = data.get(pos);
        h.tv.setText(value);
        h.itemView.setOnClickListener(v -> {
            if (onItemClick != null) onItemClick.onClick(h.getBindingAdapterPosition(), value);
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tv;
        VH(@NonNull TextView itemView) {
            super(itemView);
            tv = itemView;
        }
    }
}
