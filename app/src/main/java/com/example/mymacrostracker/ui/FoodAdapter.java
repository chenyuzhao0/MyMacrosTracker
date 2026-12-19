package com.example.mymacrostracker.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mymacrostracker.R;
import com.example.mymacrostracker.databinding.ItemFoodBinding;
import com.example.mymacrostracker.model.FoodItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    public interface OnFoodClickListener {
        void onFoodClick(FoodItem item);
    }

    private final List<FoodItem> items = new ArrayList<>();
    private final OnFoodClickListener clickListener;

    public FoodAdapter(OnFoodClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void submitList(List<FoodItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFoodBinding binding = ItemFoodBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new FoodViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class FoodViewHolder extends RecyclerView.ViewHolder {
        private final ItemFoodBinding binding;

        FoodViewHolder(ItemFoodBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(FoodItem item) {
            Context context = binding.getRoot().getContext();

            String name = isBlank(item.getName())
                    ? context.getString(R.string.food_name_unknown)
                    : item.getName();
            String brand = isBlank(item.getBrand())
                    ? context.getString(R.string.food_brand_unknown)
                    : item.getBrand();

            binding.tvFoodName.setText(name);
            binding.tvFoodBrand.setText(brand);

            String macrosText = String.format(
                    Locale.getDefault(),
                    "%s | P: %s  C: %s  G: %s",
                    formatValue(item.getKcalPer100g(), " kcal"),
                    formatValue(item.getProteinPer100g(), "g"),
                    formatValue(item.getCarbsPer100g(), "g"),
                    formatValue(item.getFatPer100g(), "g")
            );
            binding.tvFoodMacros.setText(macrosText);

            Glide.with(binding.ivFood.getContext())
                    .load(item.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(binding.ivFood);

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onFoodClick(item);
                }
            });
        }

        private boolean isBlank(String text) {
            return text == null || text.trim().isEmpty();
        }

        private String formatValue(Double value, String unit) {
            if (value == null) {
                return "N/D";
            }
            return String.format(Locale.getDefault(), "%.1f%s", value, unit);
        }
    }
}
