package com.example.mymacrostracker.network;

import com.example.mymacrostracker.model.FoodItem;
import com.google.gson.annotations.SerializedName;

public class ProductoDto {
    @SerializedName("product_name")
    private String product_name;
    @SerializedName("brands")
    private String brands;
    @SerializedName("image_small_url")
    private String image_small_url;
    @SerializedName("nutriments")
    private NutrimentsDto nutriments;

    public FoodItem toFoodItem() {
        if (nutriments == null) {
            return new FoodItem(product_name, brands, image_small_url, null,
                    null, null, null);
        }
        return new FoodItem(product_name, brands, image_small_url, nutriments.getEnergykcal_100g(),
                nutriments.getProteins_100g(), nutriments.getCarbohydrates_100g(),
                nutriments.getFat_100g());
    }
}
