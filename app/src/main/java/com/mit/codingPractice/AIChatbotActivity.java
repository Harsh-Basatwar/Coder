package com.mit.codingPractice;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AIChatbotActivity extends AppCompatActivity {

    private EditText etQuestion;
    private Button btnAsk, btnClear;
    private ProgressBar progressBar;
    private TextView tvChat;
    private ScrollView scrollView;

    private OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    private static final String GEMINI_API_KEY = "AIzaSyCFnEdxW_37a6j5nfSsELM2xiWRuNZe1Wc";
    private static final String GEMINI_MODEL = "gemini-2.5-flash";

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private StringBuilder chatHistory = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_chatbot);

        etQuestion = findViewById(R.id.et_question);
        btnAsk = findViewById(R.id.btn_ask);
        btnClear = findViewById(R.id.btn_clear);
        progressBar = findViewById(R.id.progress_bar);
        tvChat = findViewById(R.id.tv_chat);
        scrollView = findViewById(R.id.scroll_view);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        btnAsk.setOnClickListener(v -> {
            String question = etQuestion.getText().toString().trim();
            if (question.isEmpty()) {
                Toast.makeText(this, "Please enter your question", Toast.LENGTH_SHORT).show();
            } else {
                askQuestion(question);
            }
        });

        btnClear.setOnClickListener(v -> {
            chatHistory = new StringBuilder();
            tvChat.setText("");
            etQuestion.setText("");
        });
    }

    private String buildPrompt(String question) {
        return "You are an expert coding mentor. Answer this coding question clearly and concisely:\n\n" + question + "\n\nProvide code examples if needed. Keep the answer brief and helpful.";
    }

    private void askQuestion(String question) {
        progressBar.setVisibility(View.VISIBLE);
        btnAsk.setEnabled(false);
        
        chatHistory.append("<b>You:</b> ").append(TextUtils.htmlEncode(question)).append("<br/><br/>");
        tvChat.setText(Html.fromHtml(chatHistory.toString(), Html.FROM_HTML_MODE_LEGACY));
        scrollToBottom();
        
        etQuestion.setText("");

        new AsyncTask<String, Void, String>() {
            private String errorMessage = null;

            @Override
            protected String doInBackground(String... params) {
                try {
                    String prompt = buildPrompt(params[0]);

                    JSONObject json = new JSONObject();
                    JSONArray contents = new JSONArray();
                    JSONObject contentObj = new JSONObject();
                    JSONArray partsArr = new JSONArray();
                    JSONObject textObj = new JSONObject();
                    textObj.put("text", prompt);
                    partsArr.put(textObj);
                    contentObj.put("parts", partsArr);
                    contents.put(contentObj);
                    json.put("contents", contents);

                    MediaType JSON = MediaType.get("application/json; charset=utf-8");
                    RequestBody body = RequestBody.create(json.toString(), JSON);

                    Request request = new Request.Builder()
                            .url("https://generativelanguage.googleapis.com/v1beta/models/" + GEMINI_MODEL + ":generateContent?key=" + GEMINI_API_KEY)
                            .post(body)
                            .build();

                    try (Response response = client.newCall(request).execute()) {
                        if (!response.isSuccessful()) {
                            throw new IOException("HTTP " + response.code() + ": " + response.message() + " - " + response.body().string());
                        }
                        String respStr = response.body().string();
                        return parseGeminiResponse(respStr);
                    }

                } catch (Exception e) {
                    errorMessage = e.toString();
                    return null;
                }
            }

            @Override
            protected void onPostExecute(String result) {
                progressBar.setVisibility(View.GONE);
                btnAsk.setEnabled(true);
                
                if (result != null) {
                    chatHistory.append("<b>AI:</b><br/>").append(formatResponse(result)).append("<br/><br/>");
                    tvChat.setText(Html.fromHtml(chatHistory.toString(), Html.FROM_HTML_MODE_LEGACY));
                    scrollToBottom();
                } else {
                    Toast.makeText(AIChatbotActivity.this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            }
        }.execute(question);
    }

    private String parseGeminiResponse(String bodyStr) {
        try {
            JSONObject obj = new JSONObject(bodyStr);
            JSONArray candidates = obj.getJSONArray("candidates");
            if (candidates.length() > 0) {
                JSONObject candidate = candidates.getJSONObject(0);
                if (candidate.has("content")) {
                    JSONObject content = candidate.getJSONObject("content");
                    JSONArray parts = content.optJSONArray("parts");
                    if (parts != null && parts.length() > 0) {
                        return parts.getJSONObject(0).optString("text", "");
                    }
                }
                if (candidate.has("output")) {
                    return candidate.optString("output", "");
                }
            }
            return bodyStr;
        } catch (Exception e) {
            return "Error parsing response: " + e.getMessage() + "\nRaw: " + bodyStr;
        }
    }

    private String formatResponse(String text) {
        text = TextUtils.htmlEncode(text);
        text = text.replace("\n", "<br/>");
        text = text.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
        text = text.replaceAll("`(.+?)`", "<code>$1</code>");
        return text;
    }

    private void scrollToBottom() {
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }
}
