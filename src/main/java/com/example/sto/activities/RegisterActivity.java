package com.example.sto.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sto.R;
import com.example.sto.database.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {
    TextInputEditText etLogin, etPass, etConfirmPass;
    MaterialButton btnRegister, btnBack;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        // Связываем с XML
        etLogin = findViewById(R.id.etRegLogin);
        etPass = findViewById(R.id.etRegPassword);
        etConfirmPass = findViewById(R.id.etRegConfirmPassword);
        btnRegister = findViewById(R.id.btnRegisterConfirm);
        btnBack = findViewById(R.id.btnBackToLogin);

        btnRegister.setOnClickListener(v -> {
            String login = etLogin.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            String confirmPass = etConfirmPass.getText().toString().trim();

            if (login.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(confirmPass)) {
                Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show();
                return;
            }

            // Используем ваш метод из DatabaseHelper
            if (db.registerUser(login, pass, "client")) {
                Toast.makeText(this, "Регистрация успешна!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Ошибка: логин уже занят", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}