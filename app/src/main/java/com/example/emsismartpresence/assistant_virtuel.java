package com.example.emsismartpresence;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class assistant_virtuel extends AppCompatActivity {

    private final String API_KEY = "AIzaSyDF0nXwOOyDGXkfZ_1S6CAFJ1cy8uOc3uI";
    private TextView txtResponse;
    private EditText editMessage;
    private Button btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assistant_virtuel);

        txtResponse = findViewById(R.id.geminiannswer);
        editMessage = findViewById(R.id.prompt);
        btnSend = findViewById(R.id.btnSend);

        btnSend.setOnClickListener(v -> {
            String userMessage = editMessage.getText().toString();
            if (!userMessage.isEmpty()) {
                sendMessageToGemini(userMessage);
            }
        });
    }

    private void sendMessageToGemini(String message) {
        OkHttpClient client = new OkHttpClient();
        JSONObject jsonObject = new JSONObject();

        try {
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();
            part.put("text", message);
            parts.put(part);

            JSONObject contentItem = new JSONObject();
            contentItem.put("parts", parts);

            JSONArray contents = new JSONArray();
            contents.put(contentItem);

            jsonObject.put("contents", contents);
        } catch (JSONException e) {
            e.printStackTrace();
            runOnUiThread(() -> txtResponse.setText("Erreur JSON : " + e.getMessage()));
            return;
        }

        RequestBody body = RequestBody.create(
                jsonObject.toString(),
                MediaType.parse("application/json")
        );

        String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;

        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .build();

        new Thread(() -> {
            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    JSONObject jsonResponse = new JSONObject(responseData);
                    JSONArray candidates = jsonResponse.getJSONArray("candidates");
                    String text = candidates.getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text");

                    runOnUiThread(() -> txtResponse.setText(text));
                } else {
                    runOnUiThread(() -> txtResponse.setText("Erreur : " + response.message()));
                }
            } catch (IOException | JSONException e) {
                e.printStackTrace();
                runOnUiThread(() -> txtResponse.setText("Erreur : " + e.getMessage()));
            }
        }).start();
    }
}
