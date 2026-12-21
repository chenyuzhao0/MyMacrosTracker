package com.example.mymacrostracker.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.mymacrostracker.model.FoodItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FoodStorageService {

    public interface StorageCallback<T> {
        void onSuccess(T result);

        void onError(Exception e);
    }

    private final FoodDao foodDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public FoodStorageService(Context context) {
        this.foodDao = new FoodDao(context);
    }

    public void saveAsync(FoodItem item, StorageCallback<Void> callback) {
        executor.execute(() -> {
            try {
                foodDao.save(item);
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    public void deleteAsync(FoodItem item, StorageCallback<Void> callback) {
        executor.execute(() -> {
            try {
                foodDao.delete(item);
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    public void existsAsync(FoodItem item, StorageCallback<Boolean> callback) {
        executor.execute(() -> {
            try {
                boolean exists = foodDao.exists(item);
                mainHandler.post(() -> callback.onSuccess(exists));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    public void getAllAsync(StorageCallback<List<FoodItem>> callback) {
        executor.execute(() -> {
            try {
                List<FoodItem> items = foodDao.getAll();
                mainHandler.post(() -> callback.onSuccess(items));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}
