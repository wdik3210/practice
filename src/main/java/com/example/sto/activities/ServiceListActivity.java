package com.example.sto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sto.R;
import com.example.sto.database.DatabaseHelper;
import com.example.sto.models.Service;
import com.example.sto.adapters.ServiceAdapter;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import java.util.ArrayList;

public class ServiceListActivity extends AppCompatActivity {
    ListView listServices;
    ExtendedFloatingActionButton fabAdd, fabEdit;
    DatabaseHelper db;
    ArrayList<Service> services;
    ServiceAdapter adapter;
    boolean isEditMode = false;
    String userRole;

    // Фрагмент метода onCreate в ServiceListActivity.java
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services);

        userRole = getIntent().getStringExtra("ROLE");
        listServices = findViewById(R.id.listServices);
        fabAdd = findViewById(R.id.fabAddService);
        fabEdit = findViewById(R.id.btnEditServiceHint);

        // ОГРАНИЧЕНИЕ: Если не админ, скрываем кнопки добавления и режима правки
        if (!"admin".equals(userRole)) {
            fabAdd.setVisibility(View.GONE);
            fabEdit.setVisibility(View.GONE);
        }

        db = new DatabaseHelper(this);

        fabAdd.setOnClickListener(v -> {
            if ("admin".equals(userRole)) {
                startActivity(new Intent(this, AddEditServiceActivity.class));
            }
        });

        fabEdit.setOnClickListener(v -> {
            if ("admin".equals(userRole)) {
                isEditMode = !isEditMode;
                if (adapter != null) adapter.setEditMode(isEditMode);
                fabEdit.setAlpha(isEditMode ? 1.0f : 0.6f);
            }
        });

        listServices.setOnItemClickListener((parent, view, position, id) -> {
            // Редактирование доступно ТОЛЬКО админу и ТОЛЬКО в режиме правки
            if (isEditMode && "admin".equals(userRole)) {
                Service s = services.get(position);
                Intent intent = new Intent(this, AddEditServiceActivity.class);
                intent.putExtra("id", s.getId());
                intent.putExtra("name", s.getName());
                intent.putExtra("price", s.getPrice());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        services = db.getAllServices();
        adapter = new ServiceAdapter(this, services);
        listServices.setAdapter(adapter);
    }
}