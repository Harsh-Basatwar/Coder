package com.mit.codingPractice;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.mit.codingPractice.model.Problem;
import java.util.List;

public class SimpleAdapter extends RecyclerView.Adapter<SimpleAdapter.ViewHolder> {
    private List<Problem> problems;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Problem problem);
    }

    public SimpleAdapter(List<Problem> problems, OnItemClickListener listener) {
        this.problems = problems;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_problem, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Problem problem = problems.get(position);
        holder.tvTitle.setText(problem.getTitle());
        holder.tvDescription.setText(problem.getDescription());
        holder.tvDifficulty.setText(problem.getDifficulty());
        
        // Set difficulty color
        int color;
        switch (problem.getDifficulty()) {
            case "Easy":
                color = Color.parseColor("#00B8A3");
                break;
            case "Medium":
                color = Color.parseColor("#FFC01E");
                break;
            case "Hard":
                color = Color.parseColor("#EF4743");
                break;
            default:
                color = Color.parseColor("#ABABAB");
        }
        holder.tvDifficulty.setTextColor(color);
        
        holder.itemView.setOnClickListener(v -> listener.onItemClick(problem));
    }

    @Override
    public int getItemCount() {
        return problems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvDifficulty;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvDifficulty = itemView.findViewById(R.id.tv_difficulty);
        }
    }
}