package com.bmiapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        ListView lvHistory = findViewById(R.id.lvHistory);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        List<String> rows = new ArrayList<>();
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, R.layout.item_history, R.id.tvItem, rows);
        lvHistory.setAdapter(adapter);

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault());

        FirebaseFirestore.getInstance()
                .collection("users").document(user.getUid())
                .collection("bmiHistory")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .addOnSuccessListener(snap -> {
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Timestamp ts = d.getTimestamp("timestamp");
                        Double bmi = d.getDouble("bmi");
                        String when = ts != null ? dateFormat.format(ts.toDate()) : "Just now";
                        String category = d.getString("category");
                        String inputs = d.getString("inputs");
                        rows.add(when + "\n"
                                + String.format(Locale.getDefault(), "BMI %.1f", bmi == null ? 0 : bmi)
                                + " - " + (category == null ? "" : category)
                                + (inputs == null ? "" : "\n" + inputs));
                    }
                    adapter.notifyDataSetChanged();
                    tvEmpty.setText(rows.isEmpty() ? "No saved results yet." : "");
                })
                .addOnFailureListener(e ->
                        tvEmpty.setText("Could not load history: " + e.getMessage()));
    }
}