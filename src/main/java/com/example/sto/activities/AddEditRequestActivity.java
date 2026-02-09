package com.example.sto.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sto.R;
import com.example.sto.database.DatabaseHelper;
import com.example.sto.models.Service;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddEditRequestActivity extends AppCompatActivity {

    private TextInputEditText etClient, etCarNumber, etDate;
    private Spinner spStatus, spService, spCar, spTime; // Заменили etTime на spTime
    private TextView tvStatusLabel;
    private ExtendedFloatingActionButton btnSave;
    private FloatingActionButton btnDelete, btnBack;

    private DatabaseHelper dbHelper;
    private int requestId = -1;
    private int currentUserId = -1;
    private String userRole = "client";
    private int requestOwnerId = -1;
    private ArrayList<Service> servicesList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_request);

        dbHelper = new DatabaseHelper(this);
        userRole = getIntent().getStringExtra("ROLE");
        if (userRole == null) userRole = "client";
        currentUserId = getIntent().getIntExtra("USER_ID", -1);

        initViews();
        setupSpinners();
        setupInputFilters();

        if (getIntent().hasExtra("id")) {
            requestId = getIntent().getIntExtra("id", -1);
            requestOwnerId = getIntent().getIntExtra("owner_id", -1);
            etClient.setText(getIntent().getStringExtra("client"));
            etCarNumber.setText(getIntent().getStringExtra("car"));
            etDate.setText(getIntent().getStringExtra("visit_date"));

            setSpinnerSelection(spStatus, getIntent().getStringExtra("status"));
            setSpinnerSelection(spService, getIntent().getStringExtra("service"));
            setSpinnerSelection(spTime, getIntent().getStringExtra("visit_time"));
        }

        applyPermissions();

        btnSave.setOnClickListener(v -> saveRequest());
        btnDelete.setOnClickListener(v -> deleteConfirm());
        btnBack.setOnClickListener(v -> finish());
        etDate.setOnClickListener(v -> showDatePicker());
    }

    private void initViews() {
        etClient = findViewById(R.id.etClientName);
        etCarNumber = findViewById(R.id.etCarNumber);
        etDate = findViewById(R.id.etVisitDate);
        spTime = findViewById(R.id.spTime); // Измените ID в вашем XML на Spinner
        spStatus = findViewById(R.id.spStatus);
        spService = findViewById(R.id.spService);
        spCar = findViewById(R.id.spCar);
        tvStatusLabel = findViewById(R.id.tvStatusLabel);
        btnSave = findViewById(R.id.btnSaveRequest);
        btnDelete = findViewById(R.id.btnDeleteRequest);
        btnBack = findViewById(R.id.btnBackRequest);

        etDate.setFocusable(false);
    }

    private void setupInputFilters() {
        // Фильтр ФИО: только буквы, макс 3 слова, запрет двойных пробелов
        InputFilter nameFilter = (source, start, end, dest, dstart, dend) -> {
            for (int i = start; i < end; i++) {
                char c = source.charAt(i);
                if (!Character.isLetter(c) && !Character.isSpaceChar(c)) return "";
                if (Character.isSpaceChar(c)) {
                    if (dstart == 0) return "";
                    if (dstart > 0 && Character.isSpaceChar(dest.charAt(dstart - 1))) return "";
                    int spaces = 0;
                    for (int j = 0; j < dest.length(); j++) if (Character.isSpaceChar(dest.charAt(j))) spaces++;
                    if (spaces >= 2) return "";
                }
            }
            return null;
        };
        etClient.setFilters(new InputFilter[]{nameFilter});

        // Строгий фильтр госномера ГОСТ Р 50577-2018 (А123АА77)
        InputFilter plateFilter = (source, start, end, dest, dstart, dend) -> {
            String allowedLetters = "АВЕКМНОРСТУХ";
            StringBuilder filtered = new StringBuilder();
            for (int i = start; i < end; i++) {
                char c = Character.toUpperCase(source.charAt(i));
                int pos = dstart + (i - start);
                if (pos == 0 || pos == 4 || pos == 5) {
                    if (allowedLetters.indexOf(c) != -1) filtered.append(c); else return "";
                } else if ((pos >= 1 && pos <= 3) || (pos >= 6 && pos <= 8)) {
                    if (Character.isDigit(c)) filtered.append(c); else return "";
                }
            }
            return filtered.toString();
        };
        etCarNumber.setFilters(new InputFilter[]{new InputFilter.LengthFilter(9), plateFilter});
    }

    private void setupSpinners() {
        // 1. Настройка списка времени (09:00 - 21:00)
        ArrayList<String> timeSlots = new ArrayList<>();
        for (int h = 9; h <= 20; h++) {
            timeSlots.add(String.format(Locale.getDefault(), "%02d:00", h));
            timeSlots.add(String.format(Locale.getDefault(), "%02d:30", h));
        }
        timeSlots.add("21:00");
        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, timeSlots);
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTime.setAdapter(timeAdapter);

        // 2. Остальные списки
        String[] cars = {"Toyota", "BMW", "Mercedes", "Lada", "Kia", "Hyundai", "Nissan", "Другое"};
        spCar.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, cars));

        spStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"Ожидание", "В работе", "Выполнено", "Отменено"}));

        servicesList = dbHelper.getAllServices();
        ArrayList<String> names = new ArrayList<>();
        if (servicesList.isEmpty()) names.add("Нет доступных услуг");
        else for (Service s : servicesList) names.add(s.getName());
        spService.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names));
    }

    private void saveRequest() {
        String client = etClient.getText().toString().trim();
        String carNum = etCarNumber.getText().toString().toUpperCase().trim();
        String date = etDate.getText().toString().trim();
        String time = spTime.getSelectedItem().toString(); // Берем из спиннера

        if (client.isEmpty() || carNum.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (client.split("\\s+").length != 3) {
            etClient.setError("Введите Фамилию Имя Отчество");
            return;
        }

        String platePattern = "^[АВЕКМНОРСТУХ]\\d{3}[АВЕКМНОРСТУХ]{2}\\d{2,3}$";
        if (!carNum.matches(platePattern)) {
            etCarNumber.setError("Формат: А123АА77");
            return;
        }

        ContentValues cv = new ContentValues();
        cv.put("client", client);
        cv.put("car", spCar.getSelectedItem().toString() + " " + carNum);
        cv.put("service", spService.getSelectedItem().toString());
        cv.put("status", spStatus.getSelectedItem().toString());
        cv.put("visit_date", date);
        cv.put("visit_time", time);
        if (requestId == -1) cv.put("user_id", currentUserId);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (requestId == -1) db.insert("requests", null, cv);
        else db.update("requests", cv, "id=?", new String[]{String.valueOf(requestId)});

        finish();
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dpd = new DatePickerDialog(this, (view, y, m, d) -> {
            etDate.setText(String.format(Locale.getDefault(), "%02d.%02d.%04d", d, m + 1, y));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dpd.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dpd.show();
    }

    private void applyPermissions() {
        boolean isNew = (requestId == -1);
        boolean isAdmin = "admin".equals(userRole);
        boolean isOwner = (currentUserId != -1 && currentUserId == requestOwnerId);
        tvStatusLabel.setText(isAdmin ? "Статус (Админ):" : "Статус пользователя:");
        boolean canEdit = isAdmin || isNew || isOwner;
        if (!canEdit) {
            etClient.setEnabled(false); etCarNumber.setEnabled(false);
            etDate.setEnabled(false); spTime.setEnabled(false);
            spService.setEnabled(false); spCar.setEnabled(false);
            spStatus.setEnabled(false); btnSave.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
        }
        if (!isAdmin) {
            if (isNew) setSpinnerSelection(spStatus, "Ожидание");
            spStatus.setEnabled(false);
        }
        if (isNew) btnDelete.setVisibility(View.GONE);
    }

    private void setSpinnerSelection(Spinner s, String v) {
        if (v == null) return;
        ArrayAdapter a = (ArrayAdapter) s.getAdapter();
        for (int i = 0; i < a.getCount(); i++) if (v.contains(a.getItem(i).toString())) s.setSelection(i);
    }

    private void deleteConfirm() {
        new AlertDialog.Builder(this).setTitle("Удаление").setMessage("Удалить заявку?")
                .setPositiveButton("Да", (d, w) -> { dbHelper.deleteRequest(requestId); finish(); })
                .setNegativeButton("Нет", null).show();
    }
}