package com.example.dailyplanner;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK = "extra_task";

    private TextView txtFormHeader;
    private TextInputEditText etTitle, etDescription;
    private MaterialButton btnDate, btnTime, btnSave;
    private CheckBox cbDoneForm;
    private ImageButton btnBack;

    private DatabaseHelper dbHelper;
    private Task editingTask;
    private String selectedDate = "";
    private String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        dbHelper = new DatabaseHelper(this);
        initViews();

        if (getIntent().hasExtra(EXTRA_TASK)) {
            editingTask = (Task) getIntent().getSerializableExtra(EXTRA_TASK);
        }

        if (editingTask != null) {
            setupEditMode();
        } else {
            setupDefaultDateTime();
        }

        setupListeners();
    }

    private void initViews() {
        txtFormHeader = findViewById(R.id.txtFormHeader);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnSave = findViewById(R.id.btnSave);
        cbDoneForm = findViewById(R.id.cbDoneForm);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupEditMode() {
        txtFormHeader.setText("ویرایش فعالیت");
        btnSave.setText("ثبت تغییرات");
        etTitle.setText(editingTask.getTitle());
        etDescription.setText(editingTask.getDescription());
        selectedDate = editingTask.getDate();
        selectedTime = editingTask.getTime();
        cbDoneForm.setChecked(editingTask.isDone());
        btnDate.setText(selectedDate);
        btnTime.setText(selectedTime);
    }

    private void setupDefaultDateTime() {
        Calendar c = Calendar.getInstance();
        selectedDate = String.format(Locale.getDefault(), "%04d/%02d/%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
        selectedTime = String.format(Locale.getDefault(), "%02d:%02d",
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
        btnDate.setText(selectedDate);
        btnTime.setText(selectedTime);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, y, m, d) -> {
                selectedDate = String.format(Locale.getDefault(), "%04d/%02d/%02d", y, m + 1, d);
                btnDate.setText(selectedDate);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (view, h, m) -> {
                selectedTime = String.format(Locale.getDefault(), "%02d:%02d", h, m);
                btnTime.setText(selectedTime);
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void saveTask() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String desc = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        boolean done = cbDoneForm.isChecked();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("عنوان الزامی است");
            etTitle.requestFocus();
            return;
        }

        if (editingTask == null) {
            dbHelper.addTask(new Task(title, desc, selectedDate, selectedTime, done));
            Toast.makeText(this, "ذخیره شد", Toast.LENGTH_SHORT).show();
        } else {
            editingTask.setTitle(title);
            editingTask.setDescription(desc);
            editingTask.setDate(selectedDate);
            editingTask.setTime(selectedTime);
            editingTask.setDone(done);
            dbHelper.updateTask(editingTask);
            Toast.makeText(this, "ویرایش شد", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}