package com.example.sto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sto.R;
import com.example.sto.database.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {
    EditText etLogin, etPass;
    Button btnLogin, btnReg;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        etLogin = findViewById(R.id.etLogin);
        etPass = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnReg = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> {
            String login = etLogin.getText().toString();
            String pass = etPass.getText().toString();
            String[] data = db.checkUser(login, pass);

            if (data != null) {
                Intent i = new Intent(this, MainActivity.class);
                i.putExtra("USER_ID", Integer.parseInt(data[0]));
                i.putExtra("ROLE", data[1]);
                startActivity(i);
                finish();
            } else {
                Toast.makeText(this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show();
            }
        });

        btnReg.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }
}