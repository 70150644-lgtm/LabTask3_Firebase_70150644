package com.example.uollabfaultdesk;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvFaults;
    private ProgressBar progressBar;
    private View loadingLayout;
    private TextView tvEmpty;

    private final ArrayList<FaultReport> reportList = new ArrayList<>();
    private FaultAdapter adapter;

    private DatabaseReference ref;
    private ValueEventListener valueListener;   // kept in a field so it can be removed

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvFaults = findViewById(R.id.rvFaults);
        progressBar = findViewById(R.id.progressBar);
        loadingLayout = findViewById(R.id.loadingLayout);
        tvEmpty = findViewById(R.id.tvEmpty);
        ExtendedFloatingActionButton btnReportFault = findViewById(R.id.btnReportFault);

        ref = FirebaseDatabase.getInstance().getReference("LabFaults");

        // Adapter with item click -> mark as Fixed (Lab Task 2)
        adapter = new FaultAdapter(reportList, report -> markAsFixed(report));
        rvFaults.setLayoutManager(new LinearLayoutManager(this));
        rvFaults.setAdapter(adapter);

        btnReportFault.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ReportFaultActivity.class)));

        // Show the ProgressBar until the first onDataChange() arrives
        loadingLayout.setVisibility(View.VISIBLE);
        rvFaults.setVisibility(View.GONE);

        valueListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reportList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    FaultReport report = child.getValue(FaultReport.class);
                    if (report != null) {
                        if (report.getId() == null) report.setId(child.getKey());
                        reportList.add(report);
                    }
                }
                // push() keys are time-ordered (oldest first) -> reverse for newest first
                Collections.reverse(reportList);
                adapter.notifyDataSetChanged();

                // first data has arrived
                loadingLayout.setVisibility(View.GONE);
                rvFaults.setVisibility(View.VISIBLE);
                tvEmpty.setVisibility(reportList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                loadingLayout.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this,
                        "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        ref.addValueEventListener(valueListener);
    }

    /** Writes "Fixed" to that report's status child only. */
    private void markAsFixed(FaultReport report) {
        if (report.getId() == null) return;
        if ("Fixed".equalsIgnoreCase(report.getStatus())) {
            Toast.makeText(this, "Already marked as Fixed", Toast.LENGTH_SHORT).show();
            return;
        }
        ref.child(report.getId()).child("status").setValue("Fixed")
                .addOnFailureListener(e -> Toast.makeText(MainActivity.this,
                        "Could not update: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ref != null && valueListener != null) {
            ref.removeEventListener(valueListener);
        }
    }
}
