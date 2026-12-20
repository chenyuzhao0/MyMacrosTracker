package com.example.mymacrostracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.mymacrostracker.model.FoodItem;

import org.junit.Test;


public class FoodItemTest {
    @Test
    public void calculateMacros_validGrams_returnsProportionalValues() {
        FoodItem item = new FoodItem("Pavo", "El Pozo", null,
                200.0, 10.0, 50.0, 4.0);
        Double resCal = item.calculateKcal(50);
        Double resPro = item.calculateProtein(50);
        Double resCarb = item.calculateCarbs(50);
        Double resFat = item.calculateFat(50);
        assertEquals(100.0, resCal, 0.1);
        assertEquals(5.0, resPro, 0.1);
        assertEquals(25.0, resCarb, 0.1);
        assertEquals(2.0, resFat, 0.1);
    }

    @Test
    public void calculateMacros_nullMacro_returnsNull() {
        FoodItem item = new FoodItem(null, null, null, null,
                null, null, 5.0);
        Double resCal = item.calculateKcal(50);
        Double resPro = item.calculateProtein(50);
        Double resCarb = item.calculateCarbs(50);
        Double resFat = item.calculateFat(50);
        assertNull(resCal);
        assertNull(resPro);
        assertNull(resCarb);
        assertEquals(2.5, resFat, 0.1);
    }

    @Test
    public void calculateMacros_negativeGrams_returnsNull() {
        FoodItem item = new FoodItem(null, null, null, null,
                null, null, 5.0);
        Double resCal = item.calculateKcal(50);
        Double resPro = item.calculateProtein(50);
        Double resCarb = item.calculateCarbs(50);
        Double resFat = item.calculateFat(-50.0);
        assertNull(resCal);
        assertNull(resPro);
        assertNull(resCarb);
        assertNull(resFat);
    }
}
