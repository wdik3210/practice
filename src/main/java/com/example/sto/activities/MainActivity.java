package com.example.sto.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sto.R;

public class MainActivity extends AppCompatActivity {
    Button btnRequests, btnServices;
    String userRole;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userRole = getIntent().getStringExtra("ROLE");
        userId = getIntent().getIntExtra("USER_ID", -1);

        btnRequests = findViewById(R.id.btnRequests);
        btnServices = findViewById(R.id.btnServices);

        btnRequests.setOnClickListener(v -> {
            Intent intent = new Intent(this, RequestListActivity.class);
            intent.putExtra("ROLE", userRole);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        btnServices.setOnClickListener(v -> {
            Intent intent = new Intent(this, ServiceListActivity.class);
            intent.putExtra("ROLE", userRole);
            startActivity(intent);
        });
    }
}