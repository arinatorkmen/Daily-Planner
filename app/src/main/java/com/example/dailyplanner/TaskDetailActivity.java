package com.example.dailyplanner;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class TaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";

    private DatabaseHelper dbHelper;
    private int taskId = -1;
    private Task currentTask;

    private TextView txtDetailStatus, txtDetailTitle, txtDetailDateTime, txtDetailDesc;
    private MaterialButton btnDetailEdit, btnDetailDelete;
    private ImageButton btnBackDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        dbHelper = new DatabaseHelper(this);
        taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);

        txtDetailStatus = findViewById(R.id.txtDetailStatus);
        txtDetailTitle = findViewById(R.id.txtDetailTitle);
        txtDetailDateTime = findViewById(R.id.txtDetailDateTime);
        txtDetailDesc = findViewById(R.id.txtDetailDesc);
        btnDetailEdit = findViewById(R.id.btnDetailEdit);
        btnDetailDelete = findViewById(R.id.btnDetailDelete);
        btnBackDetail = findViewById(R.id.btnBackDetail);

        btnBackDetail.setOnClickListener(v -> finish());

        btnDetailEdit.setOnClickListener(v -> {
            if (currentTask != null) {
                Intent intent = new Intent(this, AddEditTaskActivity.class);
                intent.putExtra(AddEditTaskActivity.EXTRA_TASK, currentTask);
                startActivity(intent);
            }
        });

        btnDetailDelete.setOnClickListener(v -> {
            if (currentTask != null) {
                new AlertDialog.Builder(this)
                        .setTitle("حذف فعالیت")
                        .setMessage("آیا از حذف این فعالیت مطمئن هستید؟")
                        .setPositiveButton("حذف", (dialog, which) -> {
                            dbHelper.deleteTask(currentTask.getId());
                            Toast.makeText(this, "حذف شد", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("انصراف", null)
                        .show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (taskId != -1) {
            currentTask = dbHelper.getTaskById(taskId);
            if (currentTask == null) {
                finish();
                return;
            }
            txtDetailTitle.setText(currentTask.getTitle());
            txtDetailDateTime.setText(currentTask.getDate() + "  •  " + currentTask.getTime());
            txtDetailDesc.setText(currentTask.getDescription().isEmpty() ? "توضیحاتی ثبت نشده است." : currentTask.getDescription());
            if (currentTask.isDone()) {
                txtDetailStatus.setText("تکمیل شده");
                txtDetailStatus.setBackgroundResource(R.drawable.bg_badge_done);
                txtDetailStatus.setTextColor(Color.parseColor("#065F46"));
            } else {
                txtDetailStatus.setText("در انتظار");
                txtDetailStatus.setBackgroundResource(R.drawable.bg_badge_pending);
                txtDetailStatus.setTextColor(Color.parseColor("#92400E"));
            }
        }
    }
}