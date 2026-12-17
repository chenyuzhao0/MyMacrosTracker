package com.example.mymacrostracker.network;

import com.google.gson.annotations.SerializedName;

public class NutrimentsDto {
    @SerializedName("energy-kcal_100g")
    private Double energykcal_100g;
    @SerializedName("proteins_100g")
    private Double proteins_100g;
    @SerializedName("carbohydrates_100g")
    private Double carbohydrates_100g;
    @SerializedName("fat_100g")
    private Double fat_100g;

    public Double getEnergykcal_100g() {
        return energykcal_100g;
    }

    public Double getProteins_100g() {
        return proteins_100g;
    }

    public Double getCarbohydrates_100g() {
        return carbohydrates_100g;
    }

    public Double getFat_100g() {
        return fat_100g;
    }
}
