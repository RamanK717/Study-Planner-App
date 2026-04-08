package com.example.studyplannerapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    List<Task> taskList;
    Context context;
    DatabaseHelper db;

    public TaskAdapter(List<Task> taskList, Context context) {
        this.taskList = taskList;
        this.context = context;
        db = new DatabaseHelper(context);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView subjectText, taskText, priorityText, timeText;
        Button deleteBtn, startBtn;
        CheckBox completeCheck;

        public ViewHolder(View itemView) {
            super(itemView);

            subjectText = itemView.findViewById(R.id.subjectText);
            taskText = itemView.findViewById(R.id.taskText);
            priorityText = itemView.findViewById(R.id.priorityText);
            timeText = itemView.findViewById(R.id.timeText);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
            startBtn = itemView.findViewById(R.id.startBtn);
            completeCheck = itemView.findViewById(R.id.completeCheck);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.task_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Task task = taskList.get(position);

        holder.subjectText.setText(task.getSubject());
        holder.taskText.setText(task.getTask());
        holder.priorityText.setText("Priority: " + task.getPriority());
        holder.timeText.setText("Time: " + task.getTime() + " min");

        holder.completeCheck.setOnCheckedChangeListener(null);
        holder.completeCheck.setChecked(task.getStatus() == 1);

        // ✅ FIXED CHECKBOX LOGIC
        holder.completeCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {

            int status = isChecked ? 1 : 0;
            db.updateTaskStatus(task.getId(), status);

            // 🔥 Update local list
            task.setStatus(status);

            // 🔥 Refresh MainActivity UI
            if (context instanceof MainActivity) {
                ((MainActivity) context).recreate();
            }
        });

        // ❌ Delete
        holder.deleteBtn.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                db.deleteTask(task.getId());
                taskList.remove(pos);
                notifyItemRemoved(pos);

                if (context instanceof MainActivity) {
                    ((MainActivity) context).recreate();
                }
            }
        });

        // 🚀 Start Task
        holder.startBtn.setOnClickListener(v -> {

            String[] options = {"Focus Mode 🧠", "Normal Start ▶️"};

            new AlertDialog.Builder(context)
                    .setTitle("Start Task")
                    .setItems(options, (dialog, which) -> {

                        int minutes;

                        try {
                            String timeStr = task.getTime().replaceAll("[^0-9]", "");
                            minutes = Integer.parseInt(timeStr);
                            if (minutes <= 0) minutes = 1;
                        } catch (Exception e) {
                            minutes = 1;
                        }

                        Intent intent;

                        if (which == 0) {
                            intent = new Intent(context, FocusModeActivity.class);
                        } else {
                            intent = new Intent(context, TimerActivity.class);
                        }

                        intent.putExtra("time", minutes);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                    })
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
}