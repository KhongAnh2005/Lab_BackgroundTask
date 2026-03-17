package com.example.lab_backgroundtask;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private TextView textViewQuote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewQuote = findViewById(R.id.textViewQuote);

        // Gọi tác vụ chạy nền ngay khi mở App
        fetchRandomQuote();
    }

    private void fetchRandomQuote() {
        new Thread(() -> {
            try {
                // 1. Kết nối tới API
                URL url = new URL("https://dummyjson.com/quotes/random");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                // 2. Đọc luồng dữ liệu trả về
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                // 3. Phân tích dữ liệu JSON
                JSONObject jsonObject = new JSONObject(response.toString());
                String quote = jsonObject.getString("quote");
                String author = jsonObject.getString("author");

                // 4. Cập nhật giao diện trên UI Thread
                runOnUiThread(() -> {
                    textViewQuote.setText("\"" + quote + "\"\n\n— " + author);
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    textViewQuote.setText("Lỗi khi tải dữ liệu. Vui lòng thử lại!");
                });
            }
        }).start();
    }
}