package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 100;
    private RecyclerView recyclerView;
    private SenderAdapter adapter;
    private Button btnStartTracking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        btnStartTracking = findViewById(R.id.btnStartTracking);

        btnStartTracking.setOnClickListener(v -> startTracking());

        checkPermissions();
    }

    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_SMS, Manifest.permission.RECEIVE_SMS},
                    SMS_PERMISSION_CODE);
        } else {
            loadSenders();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadSenders();
            } else {
                Toast.makeText(this, "Permission denied. Cannot track SMS.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void loadSenders() {
        // Run database query in background
        Executors.newSingleThreadExecutor().execute(() -> {
            List<SmsScanner.SmsSenderGroup> senders = SmsScanner.getUniqueSenders(this);
            runOnUiThread(() -> {
                adapter = new SenderAdapter(senders);
                recyclerView.setAdapter(adapter);
            });
        });
    }

    private void startTracking() {
        if (adapter == null) return;
        List<String> selectedSenders = adapter.getSelectedSenders();
        
        if (selectedSenders.isEmpty()) {
            Toast.makeText(this, "Please select at least one sender", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Tracking started. Importing historical messages...", Toast.LENGTH_SHORT).show();

        Executors.newSingleThreadExecutor().execute(() -> {
            SmsScanner.importSelectedInboxes(this, selectedSenders);
            runOnUiThread(() -> {
                Toast.makeText(this, "Import Complete!", Toast.LENGTH_LONG).show();
                
                // Navigate to the Dashboard after import
                android.content.Intent intent = new android.content.Intent(MainActivity.this, DashboardActivity.class);
                startActivity(intent);
                finish(); // Close MainActivity so the user doesn't return to the setup screen
            });
        });
    }
}