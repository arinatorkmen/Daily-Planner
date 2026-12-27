package com.example.dailyplanner;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;
    private List<Task> allTasks = new ArrayList<>();

    private TextView txtSummary, txtPercentBadge, txtPendingCount, txtDoneCount;
    private ProgressBar progressDaily;
    private EditText etSearch;
    private ChipGroup chipGroupFilter;
    private RecyclerView recyclerViewTasks;
    private LinearLayout layoutEmpty;
    private FloatingActionButton fabAdd;

    private int currentFilter = 0;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupRecycler();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void initViews() {
        txtSummary = findViewById(R.id.txtSummary);
        txtPercentBadge = findViewById(R.id.txtPercentBadge);
        txtPendingCount = findViewById(R.id.txtPendingCount);
        txtDoneCount = findViewById(R.id.txtDoneCount);
        progressDaily = findViewById(R.id.progressDaily);
        etSearch = findViewById(R.id.etSearch);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        fabAdd = findViewById(R.id.fabAdd);
    }

    private void setupRecycler() {
        adapter = new TaskAdapter(new ArrayList<>(), this);
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTasks.setAdapter(adapter);
    }

    private void setupListeners() {
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddEditTaskActivity.class)));

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipAll) currentFilter = 0;
            else if (id == R.id.chipPending) currentFilter = 1;
            else if (id == R.id.chipDone) currentFilter = 2;
            applyFilter();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadTasks() {
        allTasks = dbHelper.getAllTasks();
        updateStats();
        applyFilter();
    }

    private void updateStats() {
        int total = allTasks.size();
        int done = 0;
        for (Task t : allTasks) {
            if (t.isDone()) done++;
        }
        int pending = total - done;
        int percent = total == 0 ? 0 : (done * 100) / total;

        txtSummary.setText(total + " کار در لیست");
        txtPendingCount.setText(String.valueOf(pending));
        txtDoneCount.setText(String.valueOf(done));
        txtPercentBadge.setText(percent + "%");
        progressDaily.setProgress(percent);
    }

    private void applyFilter() {
        List<Task> filtered = new ArrayList<>();
        for (Task task : allTasks) {
            boolean matchesFilter = currentFilter == 0 ||
                    (currentFilter == 1 && !task.isDone()) ||
                    (currentFilter == 2 && task.isDone());
            boolean matchesSearch = searchQuery.isEmpty() ||
                    task.getTitle().toLowerCase().contains(searchQuery) ||
                    task.getDescription().toLowerCase().contains(searchQuery);
            if (matchesFilter && matchesSearch) {
                filtered.add(task);
            }
        }
        adapter.updateList(filtered);
        if (filtered.isEmpty()) {
            recyclerViewTasks.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerViewTasks.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onTaskClick(Task task) {
        Intent intent = new Intent(this, TaskDetailActivity.class);
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onEditClick(Task task) {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK, task);
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("حذف فعالیت")
                .setMessage("آیا از حذف این فعالیت مطمئن هستید؟")
                .setPositiveButton("حذف", (dialog, which) -> {
                    dbHelper.deleteTask(task.getId());
                    Toast.makeText(this, "حذف شد", Toast.LENGTH_SHORT).show();
                    loadTasks();
                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    @Override
    public void onStatusChanged(Task task, boolean done) {
        task.setDone(done);
        dbHelper.updateTaskStatus(task.getId(), done);
        updateStats();
        applyFilter();
    }
}