package com.example.sto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sto.R;
import com.example.sto.adapters.RequestRecyclerAdapter;
import com.example.sto.database.DatabaseHelper;
import com.example.sto.models.Request;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import java.util.ArrayList;

public class RequestListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private RequestRecyclerAdapter adapter;
    private ExtendedFloatingActionButton btnAdd, btnEdit;
    private SearchView searchView;
    private DatabaseHelper dbHelper;
    private boolean isEditMode = false;
    private String userRole;
    private int userId;
    private ArrayList<Request> allRequestsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request);

        // 1. Получаем данные о пользователе
        userRole = getIntent().getStringExtra("ROLE");
        userId = getIntent().getIntExtra("USER_ID", -1);
        dbHelper = new DatabaseHelper(this);

        // 2. Инициализация UI
        recyclerView = findViewById(R.id.recyclerRequests);
        // ОБЯЗАТЕЛЬНО: указываем способ расположения элементов
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        searchView = findViewById(R.id.searchView);
        btnAdd = findViewById(R.id.btnAddRequest);
        btnEdit = findViewById(R.id.btnEditRequest);

        // 3. Управление видимостью кнопок
        if (!"admin".equals(userRole)) {
            btnEdit.setVisibility(View.GONE);
        }

        // 4. Логика кнопок
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(RequestListActivity.this, AddEditRequestActivity.class);
            intent.putExtra("ROLE", userRole);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        btnEdit.setOnClickListener(v -> {
            isEditMode = !isEditMode;
            btnEdit.setAlpha(isEditMode ? 1.0f : 0.6f);
            if (isEditMode) {
                Toast.makeText(this, "Выберите заявку для правки", Toast.LENGTH_SHORT).show();
            }
        });

        // 5. Поиск
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }
            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Загружаем данные при каждом возврате на экран
    }

    private void loadData() {
        // Загружаем ВСЕ из базы
        ArrayList<Request> fromDb = dbHelper.getAllRequests();
        allRequestsList.clear();

        // Если не админ — фильтруем (оставляем только свои)
        if (!"admin".equals(userRole)) {
            for (Request req : fromDb) {
                if (req.getUserId() == userId) {
                    allRequestsList.add(req);
                }
            }
        } else {
            allRequestsList.addAll(fromDb);
        }

        // Настройка адаптера
        adapter = new RequestRecyclerAdapter(allRequestsList, userId, userRole, request -> {
            if (isEditMode) {
                // Если режим правки включен — открываем экран редактирования
                Intent intent = new Intent(this, AddEditRequestActivity.class);
                intent.putExtra("id", request.getId());
                intent.putExtra("client", request.getClient());
                intent.putExtra("car", request.getCar());
                intent.putExtra("service", request.getService());
                intent.putExtra("status", request.getStatus());
                intent.putExtra("visit_date", request.getVisitDate());
                intent.putExtra("visit_time", request.getVisitTime());
                intent.putExtra("owner_id", request.getUserId());
                intent.putExtra("ROLE", userRole);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);

                // Сбрасываем режим правки после клика
                isEditMode = false;
                btnEdit.setAlpha(0.6f);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void filter(String text) {
        ArrayList<Request> filteredList = new ArrayList<>();
        for (Request item : allRequestsList) {
            if (item.getClient().toLowerCase().contains(text.toLowerCase()) ||
                    item.getCar().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        if (adapter != null) adapter.filterList(filteredList);
    }
}