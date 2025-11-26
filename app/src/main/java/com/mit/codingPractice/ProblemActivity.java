package com.mit.codingPractice;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mit.codingPractice.model.Problem;
import com.mit.codingPractice.model.Submission;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ProblemActivity extends AppCompatActivity {
    private TextView tvTitle, tvDescription, tvSampleInput, tvExpectedOutput, tvOutput;
    private EditText etCode;
    private Button btnRun, btnSubmit, btnLanguage, btnHint;
    private int hintLevel = 0;
    private FirebaseFirestore db;
    private String problemId, sampleInput, sampleOutput;
    private String currentLanguage = "java";
    private List<Problem.TestCase> testCases = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.problem_layout);
        
        db = FirebaseFirestore.getInstance();
        
        tvTitle = findViewById(R.id.tv_problem_title);
        tvDescription = findViewById(R.id.tv_problem_description);
        tvSampleInput = findViewById(R.id.tv_sample_input);
        tvExpectedOutput = findViewById(R.id.tv_expected_output);
        tvOutput = findViewById(R.id.tv_output);
        etCode = findViewById(R.id.et_code);
        btnRun = findViewById(R.id.btn_run_code);
        btnSubmit = findViewById(R.id.btn_submit);
        btnLanguage = findViewById(R.id.btn_language);
        btnHint = findViewById(R.id.btn_hint);
        
        problemId = getIntent().getStringExtra("problemId");
        String title = getIntent().getStringExtra("title");
        String description = getIntent().getStringExtra("description");
        
        tvTitle.setText(title);
        tvDescription.setText(description);
        
        loadProblemDetails();
        
        btnLanguage.setOnClickListener(v -> {
            if (currentLanguage.equals("java")) {
                currentLanguage = "cpp";
                btnLanguage.setText("C++");
                etCode.setText("#include <iostream>\nusing namespace std;\n\nint main() {\n    // Write your code from here\n    \n    return 0;\n}");
            } else {
                currentLanguage = "java";
                btnLanguage.setText("Java");
                etCode.setText("public class Main {\n    public static void main(String[] args) {\n        // Write your code from here\n        \n    }\n}");
            }
        });
        
        etCode.setText("public class Main {\n    public static void main(String[] args) {\n        // Write your code from here\n        \n    }\n}");
        
        setupCodeSuggestions();
        
        btnRun.setOnClickListener(v -> runCode());
        btnSubmit.setOnClickListener(v -> submitCode());
        btnHint.setOnClickListener(v -> showHint());
    }
    
    private void loadProblemDetails() {
        db.collection("problems").document(problemId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    Problem problem = doc.toObject(Problem.class);
                    if (problem != null) {
                        sampleInput = problem.getSampleInput();
                        sampleOutput = problem.getSampleOutput();
                        testCases = problem.getTestCases();
                        
                        if (sampleInput != null) tvSampleInput.setText(sampleInput);
                        if (sampleOutput != null) tvExpectedOutput.setText(sampleOutput);
                        
                        Log.d("ProblemActivity", "Loaded " + (testCases != null ? testCases.size() : 0) + " test cases");
                    }
                }
            })
            .addOnFailureListener(e -> {
                Log.e("ProblemActivity", "Failed to load problem", e);
                Toast.makeText(this, "Failed to load problem details", Toast.LENGTH_SHORT).show();
            });
    }
    
    private void runCode() {
        String code = etCode.getText().toString();
        if (code.isEmpty()) {
            Toast.makeText(this, "Please enter code", Toast.LENGTH_SHORT).show();
            return;
        }
        
        tvOutput.setText("Running code...");
        btnRun.setEnabled(false);
        
        new Thread(() -> {
            try {
                URL url = new URL("https://emkc.org/api/v2/piston/execute");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                
                JSONObject json = new JSONObject();
                json.put("language", currentLanguage);
                json.put("version", currentLanguage.equals("java") ? "15.0.2" : "10.2.0");
                
                JSONArray files = new JSONArray();
                JSONObject file = new JSONObject();
                file.put("content", code);
                files.put(file);
                json.put("files", files);
                
                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.flush();
                os.close();
                
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();
                
                JSONObject result = new JSONObject(response.toString());
                JSONObject run = result.getJSONObject("run");
                String stdout = run.optString("stdout", "");
                String stderr = run.optString("stderr", "");
                
                String output;
                if (!stderr.isEmpty()) {
                    output = "Error:\n" + stderr;
                } else if (!stdout.isEmpty()) {
                    output = "Output:\n" + stdout;
                } else {
                    output = "No output";
                }
                
                runOnUiThread(() -> {
                    tvOutput.setText(output);
                    btnRun.setEnabled(true);
                });
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    tvOutput.setText("Error: " + e.getMessage());
                    btnRun.setEnabled(true);
                });
            }
        }).start();
    }
    
    private void submitCode() {
        String code = etCode.getText().toString();
        if (code.isEmpty()) {
            Toast.makeText(this, "Please enter code", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (testCases == null || testCases.isEmpty()) {
            Toast.makeText(this, "No test cases available for this problem", Toast.LENGTH_SHORT).show();
            return;
        }
        
        tvOutput.setText("Running test cases...");
        btnSubmit.setEnabled(false);
        
        new Thread(() -> {
            int passed = 0;
            int total = testCases.size();
            int failed = 0;
            List<Integer> failedCases = new ArrayList<>();
            StringBuilder resultText = new StringBuilder();
            
            for (int i = 0; i < testCases.size(); i++) {
                Problem.TestCase testCase = testCases.get(i);
                try {
                    URL url = new URL("https://emkc.org/api/v2/piston/execute");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setDoOutput(true);
                    
                    JSONObject json = new JSONObject();
                    json.put("language", currentLanguage);
                    json.put("version", currentLanguage.equals("java") ? "15.0.2" : "10.2.0");
                    json.put("stdin", testCase.getInput());
                    
                    JSONArray files = new JSONArray();
                    JSONObject file = new JSONObject();
                    file.put("content", code);
                    files.put(file);
                    json.put("files", files);
                    
                    OutputStream os = conn.getOutputStream();
                    os.write(json.toString().getBytes());
                    os.flush();
                    os.close();
                    
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                    br.close();
                    
                    JSONObject result = new JSONObject(response.toString());
                    JSONObject run = result.getJSONObject("run");
                    String stdout = run.optString("stdout", "").trim();
                    String stderr = run.optString("stderr", "");
                    
                    if (!stderr.isEmpty()) {
                        resultText.append("Test Case ").append(i + 1).append(": Compilation Error\n");
                        resultText.append(stderr).append("\n\n");
                        break;
                    } else if (stdout.equals(testCase.getExpectedOutput().trim())) {
                        passed++;
                        resultText.append("Test Case ").append(i + 1).append(": Passed ✓\n");
                        resultText.append("Input: ").append(testCase.getInput()).append("\n");
                        resultText.append("Output: ").append(stdout).append("\n\n");
                    } else {
                        failed++;
                        failedCases.add(i + 1);
                        resultText.append("Test Case ").append(i + 1).append(": Failed ✗\n");
                        resultText.append("Input: ").append(testCase.getInput()).append("\n");
                        resultText.append("Expected: ").append(testCase.getExpectedOutput()).append("\n");
                        resultText.append("Got: ").append(stdout).append("\n\n");
                    }
                    
                } catch (Exception e) {
                    resultText.append("Test Case ").append(i + 1).append(": Error - ").append(e.getMessage()).append("\n\n");
                }
            }
            
            String finalResult = resultText.toString();
            int finalPassed = passed;
            int finalFailed = failed;
            List<Integer> finalFailedCases = new ArrayList<>(failedCases);
            runOnUiThread(() -> {
                tvOutput.setText(finalResult);
                btnSubmit.setEnabled(true);
                
                if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                    Submission submission = new Submission(
                        FirebaseAuth.getInstance().getCurrentUser().getUid(),
                        problemId, code, currentLanguage);
                    submission.setStatus(finalPassed == total ? "Accepted" : "Failed");
                    submission.setOutput(finalResult);
                    db.collection("submissions").add(submission);
                }
                
                if (finalPassed == total) {
                    Toast.makeText(this, "All test cases passed! ✓", Toast.LENGTH_LONG).show();
                } else {
                    StringBuilder failMsg = new StringBuilder(finalPassed + "/" + total + " passed. Failed: ");
                    for (int i = 0; i < finalFailedCases.size(); i++) {
                        failMsg.append(finalFailedCases.get(i));
                        if (i < finalFailedCases.size() - 1) failMsg.append(", ");
                    }
                    Toast.makeText(this, failMsg.toString(), Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }
    
    private void setupCodeSuggestions() {
        etCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                int cursorPos = etCode.getSelectionStart();
                
                if (cursorPos > 0 && text.length() > 0) {
                    String lastWord = getLastWord(text, cursorPos);
                    handleAutoComplete(s, lastWord, cursorPos);
                }
            }
        });
    }
    
    private void handleAutoComplete(Editable s, String word, int pos) {
        if (currentLanguage.equals("java")) {
            handleJavaAutoComplete(s, word, pos);
        } else if (currentLanguage.equals("cpp")) {
            handleCppAutoComplete(s, word, pos);
        }
    }
    
    private void handleJavaAutoComplete(Editable s, String word, int pos) {
        int len = word.length();
        switch (word) {
            case "sout":
                s.replace(pos - len, pos, "System.out.println();");
                etCode.setSelection(pos - len + 19);
                break;
            case "psvm":
                s.replace(pos - len, pos, "public static void main(String[] args) {\n    \n}");
                etCode.setSelection(pos - len + 44);
                break;
            case "fori":
                s.replace(pos - len, pos, "for (int i = 0; i < n; i++) {\n    \n}");
                etCode.setSelection(pos - len + 20);
                break;
            case "fore":
                s.replace(pos - len, pos, "for (int item : array) {\n    \n}");
                etCode.setSelection(pos - len + 10);
                break;
            case "ife":
                s.replace(pos - len, pos, "if (condition) {\n    \n}");
                etCode.setSelection(pos - len + 4);
                break;
            case "ifelse":
                s.replace(pos - len, pos, "if (condition) {\n    \n} else {\n    \n}");
                etCode.setSelection(pos - len + 4);
                break;
            case "whil":
                s.replace(pos - len, pos, "while (condition) {\n    \n}");
                etCode.setSelection(pos - len + 7);
                break;
            case "tryc":
                s.replace(pos - len, pos, "try {\n    \n} catch (Exception e) {\n    \n}");
                etCode.setSelection(pos - len + 10);
                break;
            case "scan":
                s.replace(pos - len, pos, "Scanner sc = new Scanner(System.in);");
                etCode.setSelection(pos - len + 37);
                break;
        }
    }
    
    private void handleCppAutoComplete(Editable s, String word, int pos) {
        int len = word.length();
        switch (word) {
            case "cout":
                s.replace(pos - len, pos, "cout << \"\" << endl;");
                etCode.setSelection(pos - len + 9);
                break;
            case "cin":
                s.replace(pos - len, pos, "cin >> variable;");
                etCode.setSelection(pos - len + 7);
                break;
            case "fori":
                s.replace(pos - len, pos, "for (int i = 0; i < n; i++) {\n    \n}");
                etCode.setSelection(pos - len + 20);
                break;
            case "fore":
                s.replace(pos - len, pos, "for (auto item : array) {\n    \n}");
                etCode.setSelection(pos - len + 10);
                break;
            case "ife":
                s.replace(pos - len, pos, "if (condition) {\n    \n}");
                etCode.setSelection(pos - len + 4);
                break;
            case "ifelse":
                s.replace(pos - len, pos, "if (condition) {\n    \n} else {\n    \n}");
                etCode.setSelection(pos - len + 4);
                break;
            case "whil":
                s.replace(pos - len, pos, "while (condition) {\n    \n}");
                etCode.setSelection(pos - len + 7);
                break;
            case "vect":
                s.replace(pos - len, pos, "vector<int> v;");
                etCode.setSelection(pos - len + 12);
                break;
        }
    }
    
    private String getLastWord(String text, int pos) {
        int start = pos - 1;
        while (start >= 0 && Character.isLetterOrDigit(text.charAt(start))) {
            start--;
        }
        return text.substring(start + 1, pos);
    }
    
    private void showHint() {
        btnHint.setEnabled(false);
        btnHint.setText("Loading hint...");
        
        new Thread(() -> {
            try {
                String hint = getAIHint();
                runOnUiThread(() -> {
                    new AlertDialog.Builder(this)
                        .setTitle("AI Hint")
                        .setMessage(hint)
                        .setPositiveButton("Got it", (dialog, which) -> {
                            btnHint.setEnabled(true);
                            btnHint.setText("💡 Get Hint");
                        })
                        .setOnCancelListener(dialog -> {
                            btnHint.setEnabled(true);
                            btnHint.setText("💡 Get Hint");
                        })
                        .show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Failed to get hint: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnHint.setEnabled(true);
                    btnHint.setText("💡 Get Hint");
                });
            }
        }).start();
    }
    
    private String getAIHint() throws Exception {
        String problemTitle = getIntent().getStringExtra("title");
        
        // Try AI API first, fallback to generic hints
        try {
            return getGeminiHint(problemTitle);
        } catch (Exception e) {
            Log.e("AIHint", "Gemini API failed, using generic hint", e);
            return getGenericHint(problemTitle);
        }
    }
    
    private String getGeminiHint(String problemTitle) throws Exception {
        String apiKey = "AIzaSyCFnEdxW_37a6j5nfSsELM2xiWRuNZe1Wc";
        String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key=" + apiKey;
        
        String problemDesc = getIntent().getStringExtra("description");
        String userCode = etCode.getText().toString();
        
        String prompt = "Give a brief coding hint (2-3 sentences) for: " + problemTitle;
        
        JSONObject requestBody = new JSONObject();
        JSONArray contents = new JSONArray();
        JSONObject content = new JSONObject();
        JSONArray parts = new JSONArray();
        JSONObject part = new JSONObject();
        part.put("text", prompt);
        parts.put(part);
        content.put("parts", parts);
        contents.put(content);
        requestBody.put("contents", contents);
        
        Log.d("AIHint", "API URL: " + apiUrl);
        Log.d("AIHint", "Request: " + requestBody.toString());
        
        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        
        OutputStream os = conn.getOutputStream();
        os.write(requestBody.toString().getBytes("UTF-8"));
        os.flush();
        os.close();
        
        int responseCode = conn.getResponseCode();
        Log.d("AIHint", "Response Code: " + responseCode);
        
        BufferedReader br;
        if (responseCode >= 200 && responseCode < 300) {
            br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        } else {
            br = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
        }
        
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            response.append(line);
        }
        br.close();
        
        Log.d("AIHint", "Response: " + response.toString());
        
        if (responseCode >= 400) {
            throw new Exception("API Error " + responseCode);
        }
        
        JSONObject jsonResponse = new JSONObject(response.toString());
        JSONArray candidates = jsonResponse.getJSONArray("candidates");
        JSONObject candidate = candidates.getJSONObject(0);
        JSONObject contentObj = candidate.getJSONObject("content");
        JSONArray partsArray = contentObj.getJSONArray("parts");
        JSONObject partObj = partsArray.getJSONObject(0);
        
        return partObj.getString("text");
    }
    
    private String getGenericHint(String problemTitle) {
        if (problemTitle.contains("Two Sum")) {
            return "💡 Hint: Use a HashMap to store numbers you've seen. For each number, check if (target - current number) exists in the map.";
        } else if (problemTitle.contains("Reverse")) {
            return "💡 Hint: Use two pointers - one at the start and one at the end. Swap elements and move pointers towards center.";
        } else if (problemTitle.contains("Parentheses")) {
            return "💡 Hint: Use a Stack data structure. Push opening brackets, pop when you see closing brackets. Check if they match.";
        } else if (problemTitle.contains("Fibonacci")) {
            return "💡 Hint: Use dynamic programming or iteration. Store previous two values: F(n) = F(n-1) + F(n-2).";
        } else if (problemTitle.contains("Palindrome")) {
            return "💡 Hint: Compare characters from both ends moving towards center. Or reverse the number/string and check if equal.";
        } else if (problemTitle.contains("Binary Search")) {
            return "💡 Hint: Compare middle element with target. If target is smaller, search left half, otherwise search right half.";
        } else if (problemTitle.contains("Subarray") || problemTitle.contains("Maximum")) {
            return "💡 Hint: Use Kadane's algorithm. Keep track of current sum and maximum sum seen so far.";
        } else if (problemTitle.contains("Linked List")) {
            return "💡 Hint: Use a dummy node to simplify edge cases. Traverse both lists simultaneously.";
        } else if (problemTitle.contains("Climbing")) {
            return "💡 Hint: This is similar to Fibonacci. At each step, you can come from (n-1) or (n-2) steps.";
        } else if (problemTitle.contains("Stock")) {
            return "💡 Hint: Track the minimum price seen so far. Calculate profit at each day: current price - minimum price.";
        } else if (problemTitle.contains("Duplicate")) {
            return "💡 Hint: Use a HashSet to track numbers you've seen. If a number is already in the set, it's a duplicate.";
        } else if (problemTitle.contains("Product")) {
            return "💡 Hint: Calculate product of all elements to the left, then multiply with product of all elements to the right.";
        } else if (problemTitle.contains("3Sum")) {
            return "💡 Hint: Sort the array first. Fix one element and use two pointers to find pairs that sum to -fixed element.";
        } else if (problemTitle.contains("Longest")) {
            return "💡 Hint: Use dynamic programming or expand around center approach. Consider both odd and even length palindromes.";
        } else {
            return "💡 Hint: Break down the problem into smaller steps. Think about:\n\n1. What data structure would help?\n2. Can you solve it with iteration or recursion?\n3. What's the time complexity?\n\nTry writing pseudocode first!";
        }
    }
}