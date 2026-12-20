package com.example.mymacrostracker.ui;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.mymacrostracker.R;
import com.example.mymacrostracker.databinding.ActivityDetailBinding;
import com.example.mymacrostracker.model.FoodItem;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_FOOD_ITEM = "extra_food_item";

    private ActivityDetailBinding binding;
    private FoodItem foodItem;
    private double currentGrams = 100.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.detailRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        foodItem = readFoodItemFromIntent();
        if (foodItem == null) {
            Toast.makeText(this, R.string.detail_missing_food, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.btnBack.setOnClickListener(v -> finish());
        renderBaseInfo();
        updateCalculatedMacros(currentGrams);

        binding.etGrams.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                recalculateFromInput(s.toString().trim());
            }
        });

        binding.btnShare.setOnClickListener(v -> shareSummary(buildShareSummary()));
    }

    @SuppressWarnings("deprecation")
    private FoodItem readFoodItemFromIntent() {
        if (getIntent() == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return getIntent().getSerializableExtra(EXTRA_FOOD_ITEM, FoodItem.class);
        }
        return (FoodItem) getIntent().getSerializableExtra(EXTRA_FOOD_ITEM);
    }

    private void renderBaseInfo() {
        binding.tvDetailName.setText(getDisplayName());
        binding.tvDetailBrand.setText(getDisplayBrand());

        String per100gText = String.format(
                Locale.getDefault(),
                "Calorías: %s\nProteínas: %s\nCarbohidratos: %s\nGrasas: %s",
                formatValue(foodItem.getKcalPer100g(), " kcal"),
                formatValue(foodItem.getProteinPer100g(), " g"),
                formatValue(foodItem.getCarbsPer100g(), " g"),
                formatValue(foodItem.getFatPer100g(), " g")
        );
        binding.tvMacrosPer100g.setText(per100gText);

        Glide.with(this)
                .load(foodItem.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(binding.ivDetailFood);
    }

    private void recalculateFromInput(String rawInput) {
        if (rawInput.isEmpty()) {
            binding.tvCalculatedMacros.setText(R.string.detail_grams_invalid);
            return;
        }
        try {
            double grams = Double.parseDouble(rawInput);
            if (grams < 0) {
                binding.tvCalculatedMacros.setText(R.string.detail_grams_invalid);
                return;
            }
            currentGrams = grams;
            updateCalculatedMacros(grams);
        } catch (NumberFormatException e) {
            binding.tvCalculatedMacros.setText(R.string.detail_grams_invalid);
        }
    }

    private void updateCalculatedMacros(double grams) {
        String calcText = String.format(
                Locale.getDefault(),
                "Para %.1f g:\nCalorías: %s\nProteínas: %s\nCarbohidratos: %s\nGrasas: %s",
                grams,
                formatValue(foodItem.calculateKcal(grams), " kcal"),
                formatValue(foodItem.calculateProtein(grams), " g"),
                formatValue(foodItem.calculateCarbs(grams), " g"),
                formatValue(foodItem.calculateFat(grams), " g")
        );
        binding.tvCalculatedMacros.setText(calcText);
    }

    private String buildShareSummary() {
        return String.format(
                Locale.getDefault(),
                "%s (%s) — %.1f g:\n• Calorías: %s\n• Proteínas: %s\n• Carbohidratos: %s\n• Grasas: %s",
                getDisplayName(),
                getDisplayBrand(),
                currentGrams,
                formatValue(foodItem.calculateKcal(currentGrams), " kcal"),
                formatValue(foodItem.calculateProtein(currentGrams), " g"),
                formatValue(foodItem.calculateCarbs(currentGrams), " g"),
                formatValue(foodItem.calculateFat(currentGrams), " g")
        );
    }

    private void shareSummary(String summaryText) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, summaryText);
        startActivity(Intent.createChooser(intent, getString(R.string.detail_share_chooser)));
    }

    private String getDisplayName() {
        String name = foodItem.getName();
        return (name == null || name.trim().isEmpty())
                ? getString(R.string.food_name_unknown)
                : name;
    }

    private String getDisplayBrand() {
        String brand = foodItem.getBrand();
        return (brand == null || brand.trim().isEmpty())
                ? getString(R.string.food_brand_unknown)
                : brand;
    }

    private String formatValue(Double value, String unit) {
        if (value == null) {
            return "N/D";
        }
        return String.format(Locale.getDefault(), "%.1f%s", value, unit);
    }
}
