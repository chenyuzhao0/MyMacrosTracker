package com.example.mymacrostracker.model;

import java.io.Serializable;

public class FoodItem implements Serializable {
    private final String name;
    private final String brand;
    private final String imageUrl;
    private final Double kcalPer100g;
    private final Double proteinPer100g;
    private final Double carbsPer100g;
    private final Double fatPer100g;

    public FoodItem(String name, String brand, String imageUrl, Double kcalPer100g, Double proteinPer100g,
                    Double carbsPer100g, Double fatPer100g) {
        this.name = name;
        this.brand = brand;
        this.imageUrl = imageUrl;
        this.kcalPer100g = kcalPer100g;
        this.proteinPer100g = proteinPer100g;
        this.carbsPer100g = carbsPer100g;
        this.fatPer100g = fatPer100g;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Double getKcalPer100g() {
        return kcalPer100g;
    }

    public Double getProteinPer100g() {
        return proteinPer100g;
    }

    public Double getCarbsPer100g() {
        return carbsPer100g;
    }

    public Double getFatPer100g() {
        return fatPer100g;
    }

    public Double calculateKcal(double grams) {
        return calculateForGrams(kcalPer100g, grams);
    }

    public Double calculateProtein(double grams) {
        return calculateForGrams(proteinPer100g, grams);
    }

    public Double calculateCarbs(double grams) {
        return calculateForGrams(carbsPer100g, grams);
    }

    public Double calculateFat(double grams) {
        return calculateForGrams(fatPer100g, grams);
    }

    private Double calculateForGrams(Double per100g, double grams) {
        if (per100g == null || grams < 0) {
            return null;
        }
        return grams * (per100g / 100);
    }

}
