package com.example.uollabfaultdesk;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ReportFaultActivity extends AppCompatActivity {

    private EditText etLabRoom, etPcNumber, etProblem;
    private RadioGroup rgPriority;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_fault);

        ActionBar bar = getSupportActionBar();
        if (bar != null) bar.setDisplayHomeAsUpEnabled(true);

        etLabRoom = findViewById(R.id.etLabRoom);
        etPcNumber = findViewById(R.id.etPcNumber);
        etProblem = findViewById(R.id.etProblem);
        rgPriority = findViewById(R.id.rgPriority);
        btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> submitReport());
    }

    private void submitReport() {
        String labRoom = etLabRoom.getText().toString().trim();
        String pcNumber = etPcNumber.getText().toString().trim();
        String problem = etProblem.getText().toString().trim();

        // Refuse empty fields with setError()
        if (labRoom.isEmpty()) {
            etLabRoom.setError("Lab room is required");
            etLabRoom.requestFocus();
            return;
        }
        if (pcNumber.isEmpty()) {
            etPcNumber.setError("PC number is required");
            etPcNumber.requestFocus();
            return;
        }
        if (problem.isEmpty()) {
            etProblem.setError("Problem is required");
            etProblem.requestFocus();
            return;
        }

        String priority = (rgPriority.getCheckedRadioButtonId() == R.id.rbHigh) ? "High" : "Normal";

        // Reference to LabFaults, new unique key from push()
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("LabFaults");
        String key = ref.push().getKey();
        if (key == null) {
            Toast.makeText(this, "Could not create a report key", Toast.LENGTH_LONG).show();
            return;
        }

        FaultReport report = new FaultReport(key, labRoom, pcNumber, problem, priority, "Open");

        btnSubmit.setEnabled(false);
        Toast.makeText(this, "Saving report…", Toast.LENGTH_SHORT).show();

        ref.child(key).setValue(report).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(ReportFaultActivity.this,
                        "Report submitted", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                btnSubmit.setEnabled(true);
                String msg = task.getException() != null
                        ? task.getException().getMessage() : "Unknown error";
                Toast.makeText(ReportFaultActivity.this,
                        "Failed: " + msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
