package com.example.mymacrostracker.network;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class OpenFoodFactsResponse {
    @SerializedName("products")
    private List<ProductoDto> products;

    public List<ProductoDto> getProducts() {
        return products;
    }
}
