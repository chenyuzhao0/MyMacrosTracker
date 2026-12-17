package com.example.mymacrostracker.network;

import com.example.mymacrostracker.model.FoodItem;
import com.google.gson.Gson;


import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;

public class OpenFoodFactsClient {
    private final Gson gson = new Gson();

    public List<FoodItem> searchFoods(String query) throws IOException {
        String encoded = URLEncoder.encode(query, "UTF-8");
        String urlStr = "https://world.openfoodfacts.org/cgi/search.pl?search_terms=" + encoded +
                "&search_simple=1&action=process&json=" +
                "1&page_size=20&fields=product_name,brands,image_small_url,nutriments";

        HttpURLConnection connection = (HttpsURLConnection) new URL(urlStr).openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "MyMacrosTacker/1.0");
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(15_000);

            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Error HTTP: " + status);
            }

            try (InputStreamReader reader = new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8)) {
                OpenFoodFactsResponse response = gson.fromJson(reader, OpenFoodFactsResponse.class);
                List<FoodItem> result = new ArrayList<>();
                if (response != null && response.getProducts() != null) {
                    for (ProductoDto dto : response.getProducts()) {
                        if (dto != null) {
                            result.add(dto.toFoodItem());
                        }
                    }
                }
                return result;
            }
        } finally {
            connection.disconnect();
        }

    }

}
