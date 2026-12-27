package com.example.dailyplanner;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onTaskClick(Task task);
        void onEditClick(Task task);
        void onDeleteClick(Task task);
        void onStatusChanged(Task task, boolean done);
    }

    private List<Task> taskList;
    private final OnTaskActionListener listener;

    public TaskAdapter(List<Task> taskList, OnTaskActionListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    public void updateList(List<Task> newList) {
        this.taskList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.txtTitle.setText(task.getTitle());
        holder.txtDescription.setText(task.getDescription().isEmpty() ? "بدون توضیحات" : task.getDescription());
        holder.txtDateTime.setText(task.getDate() + "  •  " + task.getTime());

        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(task.isDone());

        if (task.isDone()) {
            holder.viewStatusBar.setBackgroundColor(Color.parseColor("#10B981"));
            holder.txtStatusChip.setText("تکمیل شده");
            holder.txtStatusChip.setBackgroundResource(R.drawable.bg_badge_done);
            holder.txtStatusChip.setTextColor(Color.parseColor("#065F46"));
            holder.txtTitle.setPaintFlags(holder.txtTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.txtTitle.setAlpha(0.55f);
        } else {
            holder.viewStatusBar.setBackgroundColor(Color.parseColor("#F59E0B"));
            holder.txtStatusChip.setText("در انتظار");
            holder.txtStatusChip.setBackgroundResource(R.drawable.bg_badge_pending);
            holder.txtStatusChip.setTextColor(Color.parseColor("#92400E"));
            holder.txtTitle.setPaintFlags(holder.txtTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.txtTitle.setAlpha(1.0f);
        }

        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> listener.onStatusChanged(task, isChecked));
        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(task));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(task));
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        View viewStatusBar;
        CheckBox cbDone;
        TextView txtTitle, txtDescription, txtDateTime, txtStatusChip;
        ImageButton btnEdit, btnDelete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            viewStatusBar = itemView.findViewById(R.id.viewStatusBar);
            cbDone = itemView.findViewById(R.id.cbDone);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtDateTime = itemView.findViewById(R.id.txtDateTime);
            txtStatusChip = itemView.findViewById(R.id.txtStatusChip);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}