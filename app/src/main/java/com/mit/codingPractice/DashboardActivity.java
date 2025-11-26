package com.mit.codingPractice;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mit.codingPractice.model.Problem;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {
    private TextView tvWelcome, tvUserName, tvUserEmail;
    private RecyclerView recyclerView;
    private SimpleAdapter adapter;
    private FirebaseFirestore db;
    private List<Problem> problems = new ArrayList<>();
    private List<Problem> allProblems = new ArrayList<>();
    private Button btnAll, btnEasy, btnMedium, btnHard, btnMenu;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard_layout);
        
        db = FirebaseFirestore.getInstance();
        
        drawerLayout = findViewById(R.id.drawer_layout);
        tvWelcome = findViewById(R.id.tv_welcome);
        tvUserName = findViewById(R.id.tv_user_name);
        tvUserEmail = findViewById(R.id.tv_user_email);
        recyclerView = findViewById(R.id.recycler_view_problems);
        btnMenu = findViewById(R.id.btn_menu);
        btnAll = findViewById(R.id.btn_all);
        btnEasy = findViewById(R.id.btn_easy);
        btnMedium = findViewById(R.id.btn_medium);
        btnHard = findViewById(R.id.btn_hard);
        
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String displayName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();
            String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            
            if (displayName != null && !displayName.isEmpty()) {
                String firstName = displayName.split(" ")[0];
                tvWelcome.setText("Welcome, " + firstName);
                tvUserName.setText(firstName);
            } else if (email != null) {
                String name = email.split("@")[0];
                tvWelcome.setText("Welcome, " + name);
                tvUserName.setText(name);
            } else {
                tvWelcome.setText("Welcome, User");
                tvUserName.setText("User");
            }
            
            if (email != null) {
                tvUserEmail.setText(email);
            }
        }
        
        adapter = new SimpleAdapter(problems, problem -> {
            Intent intent = new Intent(this, ProblemActivity.class);
            intent.putExtra("problemId", problem.getId());
            intent.putExtra("title", problem.getTitle());
            intent.putExtra("description", problem.getDescription());
            intent.putExtra("difficulty", problem.getDifficulty());
            startActivity(intent);
        });
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        
        loadProblems();
        
        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(android.view.Gravity.START));
        btnAll.setOnClickListener(v -> filterProblems("All"));
        btnEasy.setOnClickListener(v -> filterProblems("Easy"));
        btnMedium.setOnClickListener(v -> filterProblems("Medium"));
        btnHard.setOnClickListener(v -> filterProblems("Hard"));
        
        findViewById(R.id.nav_practice).setOnClickListener(v -> drawerLayout.closeDrawers());
        findViewById(R.id.nav_progress).setOnClickListener(v -> {
            startActivity(new Intent(this, ProgressActivity.class));
            drawerLayout.closeDrawers();
        });
        findViewById(R.id.nav_ai_chatbot).setOnClickListener(v -> {
            startActivity(new Intent(this, AIChatbotActivity.class));
            drawerLayout.closeDrawers();
        });
        findViewById(R.id.nav_about).setOnClickListener(v -> {
            startActivity(new Intent(this, AboutUsActivity.class));
            drawerLayout.closeDrawers();
        });
        findViewById(R.id.nav_logout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
    
    private void loadProblems() {
        Log.d("DashboardActivity", "Loading problems from Firestore");
        db.collection("problems").get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                allProblems.clear();
                problems.clear();
                queryDocumentSnapshots.forEach(doc -> {
                    Problem p = doc.toObject(Problem.class);
                    if (p != null) {
                        p.setId(doc.getId());
                        allProblems.add(p);
                        problems.add(p);
                    }
                });
                adapter.notifyDataSetChanged();
                Log.d("DashboardActivity", "Loaded " + problems.size() + " problems");
                
                if (problems.isEmpty()) {
                    Toast.makeText(this, "No problems found. Restart app to load sample data.", Toast.LENGTH_LONG).show();
                }
            })
            .addOnFailureListener(e -> {
                Log.e("DashboardActivity", "Failed to load problems", e);
                Toast.makeText(this, "Failed to load problems: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
    }
    
    private void filterProblems(String difficulty) {
        problems.clear();
        if (difficulty.equals("All")) {
            problems.addAll(allProblems);
        } else {
            for (Problem p : allProblems) {
                if (p.getDifficulty().equals(difficulty)) {
                    problems.add(p);
                }
            }
        }
        adapter.notifyDataSetChanged();
        
        btnAll.setBackgroundColor(getColor(difficulty.equals("All") ? R.color.primary : R.color.card_background));
        btnEasy.setBackgroundColor(getColor(difficulty.equals("Easy") ? R.color.primary : R.color.card_background));
        btnMedium.setBackgroundColor(getColor(difficulty.equals("Medium") ? R.color.primary : R.color.card_background));
        btnHard.setBackgroundColor(getColor(difficulty.equals("Hard") ? R.color.primary : R.color.card_background));
    }
}