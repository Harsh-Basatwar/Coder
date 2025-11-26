package com.mit.codingPractice;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mit.codingPractice.model.Submission;
import java.util.ArrayList;
import java.util.List;

public class ProgressActivity extends AppCompatActivity {
    private TextView tvTotalSolved, tvEasySolved, tvMediumSolved, tvHardSolved;
    private RecyclerView recyclerView;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);
        
        db = FirebaseFirestore.getInstance();
        
        tvTotalSolved = findViewById(R.id.tv_total_solved);
        tvEasySolved = findViewById(R.id.tv_easy_solved);
        tvMediumSolved = findViewById(R.id.tv_medium_solved);
        tvHardSolved = findViewById(R.id.tv_hard_solved);
        recyclerView = findViewById(R.id.recycler_submissions);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        
        loadProgress();
    }
    
    private void loadProgress() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        db.collection("submissions")
            .whereEqualTo("userId", userId)
            .whereEqualTo("status", "Accepted")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<String> solvedProblems = new ArrayList<>();
                queryDocumentSnapshots.forEach(doc -> {
                    String problemId = doc.getString("problemId");
                    if (!solvedProblems.contains(problemId)) {
                        solvedProblems.add(problemId);
                    }
                });
                
                tvTotalSolved.setText(String.valueOf(solvedProblems.size()));
                
                // Count by difficulty
                int[] counts = {0, 0, 0}; // Easy, Medium, Hard
                for (String problemId : solvedProblems) {
                    db.collection("problems").document(problemId).get()
                        .addOnSuccessListener(doc -> {
                            if (doc.exists()) {
                                String difficulty = doc.getString("difficulty");
                                if ("Easy".equals(difficulty)) counts[0]++;
                                else if ("Medium".equals(difficulty)) counts[1]++;
                                else if ("Hard".equals(difficulty)) counts[2]++;
                                
                                tvEasySolved.setText(String.valueOf(counts[0]));
                                tvMediumSolved.setText(String.valueOf(counts[1]));
                                tvHardSolved.setText(String.valueOf(counts[2]));
                            }
                        });
                }
            });
    }
}
