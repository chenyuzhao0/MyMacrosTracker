package com.example.mymacrostracker.network;

import android.os.Handler;
import android.os.Looper;

import com.example.mymacrostracker.model.FoodItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FoodSearchService {
    public interface SearchCallback {
        void onSuccess(List<FoodItem> items);

        void onError(Exception e);
    }

    private final OpenFoodFactsClient client = new OpenFoodFactsClient();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void searchAsync(String query, SearchCallback callback) {
        executor.execute(() -> {
            try {
                List<FoodItem> food = client.searchFoods(query);
                mainHandler.post(() -> callback.onSuccess(food));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }

}
