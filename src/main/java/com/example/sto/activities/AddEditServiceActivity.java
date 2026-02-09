package com.example.sto.activities;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sto.R;
import com.example.sto.database.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class AddEditServiceActivity extends AppCompatActivity {

    EditText etName, etPrice;
    // ИСПРАВЛЕНО: btnSave теперь MaterialButton, так как в XML это MaterialButton
    MaterialButton btnSave;
    FloatingActionButton btnDelete, btnBack;
    DatabaseHelper dbHelper;
    int serviceId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_service);

        etName = findViewById(R.id.etServiceName);
        etPrice = findViewById(R.id.etServicePrice);
        btnSave = findViewById(R.id.btnSaveService);
        btnDelete = findViewById(R.id.btnDeleteService);
        btnBack = findViewById(R.id.btnBackService);

        dbHelper = new DatabaseHelper(this);

        if (getIntent().hasExtra("id")) {
            serviceId = getIntent().getIntExtra("id", -1);
            etName.setText(getIntent().getStringExtra("name"));
            etPrice.setText(String.valueOf(getIntent().getIntExtra("price", 0)));
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            btnDelete.setVisibility(View.GONE);
        }

        btnSave.setOnClickListener(v -> saveService());
        btnBack.setOnClickListener(v -> finish());
        btnDelete.setOnClickListener(v -> deleteConfirm());
    }

    private void saveService() {
        String name = etName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put("name", name);
            cv.put("price", Integer.parseInt(priceStr));

            if (serviceId == -1) {
                db.insert("services", null, cv);
                Toast.makeText(this, "Услуга добавлена", Toast.LENGTH_SHORT).show();
            } else {
                db.update("services", cv, "id=?", new String[]{String.valueOf(serviceId)});
                Toast.makeText(this, "Изменения сохранены", Toast.LENGTH_SHORT).show();
            }
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteConfirm() {
        new AlertDialog.Builder(this)
                .setTitle("Удаление услуги")
                .setMessage("Вы уверены, что хотите удалить эту услугу?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.delete("services", "id=?", new String[]{String.valueOf(serviceId)});
                    Toast.makeText(this, "Услуга удалена", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}