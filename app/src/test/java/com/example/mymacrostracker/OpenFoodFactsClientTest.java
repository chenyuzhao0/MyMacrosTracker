package com.example.mymacrostracker;

import static org.junit.Assert.assertFalse;

import com.example.mymacrostracker.model.FoodItem;
import com.example.mymacrostracker.network.OpenFoodFactsClient;

import org.junit.Test;

import java.util.List;

public class OpenFoodFactsClientTest {
    @Test
    public void searchFoodFacts_returnResults() throws Exception {
        OpenFoodFactsClient client = new OpenFoodFactsClient();
        List<FoodItem> foodItems = client.searchFoods("avena");

        assertFalse("La lista no debería de estar vacía", foodItems.isEmpty());

        for (int i = 0; i < Math.min(3, foodItems.size()); i++) {
            FoodItem food = foodItems.get(i);
            System.out.println(food.getName() + "(" + food.getBrand() + ")" +
                    " -> " + food.getKcalPer100g() + ", " + food.getProteinPer100g() +
                    ", " + food.getCarbsPer100g() + ", " + food.getFatPer100g() + " (" +
                    food.getImageUrl() + ")");
        }
    }
}
