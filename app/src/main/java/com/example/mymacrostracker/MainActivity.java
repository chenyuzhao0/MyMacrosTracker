package com.example.mymacrostracker;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mymacrostracker.databinding.ActivityMainBinding;
import com.example.mymacrostracker.model.FoodItem;
import com.example.mymacrostracker.network.FoodSearchService;
import com.example.mymacrostracker.ui.DetailActivity;
import com.example.mymacrostracker.ui.FoodAdapter;
import com.example.mymacrostracker.ui.NotificationHelper;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FoodAdapter adapter;

    private final FoodSearchService searchService = new FoodSearchService();

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    sendReminderNotification();
                } else {
                    Toast.makeText(this, R.string.notification_permission_denied, Toast.LENGTH_LONG).show();
                }
            });


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        adapter = new FoodAdapter(this::openFoodDetail);
        binding.rvFoods.setLayoutManager(new LinearLayoutManager(this));
        binding.rvFoods.setAdapter(adapter);

        NotificationHelper.createNotificationChannel(this);

        binding.btnSearch.setOnClickListener(v -> triggerSearch());
        binding.btnReminder.setOnClickListener(v -> requestAndSendReminder());
        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                triggerSearch();
                return true;
            }
            return false;
        });
    }

    private void openFoodDetail(FoodItem item) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_FOOD_ITEM, item);
        startActivity(intent);
    }

    private void requestAndSendReminder() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            return;
        }
        sendReminderNotification();
    }

    private void sendReminderNotification() {
        NotificationHelper.showReminderNotification(this);
        Toast.makeText(this, R.string.notification_sent_toast, Toast.LENGTH_SHORT).show();
    }

    private void triggerSearch() {
        String query = binding.etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            showStatus(getString(R.string.status_empty_query));
            return;
        }
        performSearch(query);
    }

    private void performSearch(String query) {
        showLoading(true);
        searchService.searchAsync(query, new FoodSearchService.SearchCallback() {
            @Override
            public void onSuccess(List<FoodItem> items) {
                showLoading(false);
                adapter.submitList(items);
                if (items.isEmpty()) {
                    showStatus(getString(R.string.status_no_results));
                }
            }

            @Override
            public void onError(Exception e) {
                showLoading(false);
                adapter.submitList(null);
                showStatus(getString(R.string.status_error, e.getMessage()));
            }
        });
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.rvFoods.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        binding.btnSearch.setEnabled(!isLoading);
        if (isLoading) {
            binding.tvStatus.setVisibility(View.GONE);
        }
    }

    private void showStatus(String message) {
        binding.tvStatus.setText(message);
        binding.tvStatus.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        searchService.shutdown();
    }
}
