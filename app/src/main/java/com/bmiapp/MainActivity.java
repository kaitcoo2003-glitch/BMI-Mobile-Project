package com.bmiapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private final BMICalculator metricCalculator = new BMICalculator();
    private final ImperialBMICalculator imperialCalculator = new ImperialBMICalculator();

    private RadioGroup unitGroup;
    private View imperialFields, metricFields;
    private EditText etFeet, etInches, etWeightLbs, etHeightCm, etWeightKg;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        unitGroup = findViewById(R.id.unitGroup);
        imperialFields = findViewById(R.id.imperialFields);
        metricFields = findViewById(R.id.metricFields);
        etFeet = findViewById(R.id.etFeet);
        etInches = findViewById(R.id.etInches);
        etWeightLbs = findViewById(R.id.etWeightLbs);
        etHeightCm = findViewById(R.id.etHeightCm);
        etWeightKg = findViewById(R.id.etWeightKg);
        tvResult = findViewById(R.id.tvResult);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnLogout = findViewById(R.id.btnLogout);

        unitGroup.setOnCheckedChangeListener((group, checkedId) -> {
            boolean imperial = checkedId == R.id.rbImperial;
            imperialFields.setVisibility(imperial ? View.VISIBLE : View.GONE);
            metricFields.setVisibility(imperial ? View.GONE : View.VISIBLE);
            tvResult.setText("");
        });

        btnCalculate.setOnClickListener(v -> calculate());

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            goToLogin();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Not logged in? Send the user to the login screen.
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            goToLogin();
        }
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void calculate() {
        try {
            boolean imperialMode = unitGroup.getCheckedRadioButtonId() == R.id.rbImperial;
            float bmi;
            String inputs;
            if (imperialMode) {
                float feet = parse(etFeet, true);
                float inches = parse(etInches, false); // optional, defaults to 0
                float weight = parse(etWeightLbs, true);
                bmi = imperialCalculator.calculate(feet, inches, weight);
                inputs = String.format(Locale.US, "%s ft %s in, %s lb",
                        trim(feet), trim(inches), trim(weight));
            } else {
                float heightCm = parse(etHeightCm, true);
                float weightKg = parse(etWeightKg, true);
                bmi = metricCalculator.calculate(weightKg, heightCm / 100f);
                inputs = String.format(Locale.US, "%s cm, %s kg",
                        trim(heightCm), trim(weightKg));
            }
            String category = metricCalculator.getCategory(bmi);
            tvResult.setText(String.format(Locale.US, "Your BMI is: %.1f. %s", bmi, category));
            saveToHistory(bmi, category, imperialMode ? "imperial" : "metric", inputs);
        } catch (NumberFormatException e) {
            tvResult.setText("Please fill in all required fields with valid numbers.");
        } catch (ArithmeticException e) {
            tvResult.setText("Height must be greater than zero.");
        }
    }

    private void saveToHistory(float bmi, String category, String unit, String inputs) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        Map<String, Object> entry = new HashMap<>();
        entry.put("bmi", bmi);
        entry.put("category", category);
        entry.put("unit", unit);
        entry.put("inputs", inputs);
        entry.put("timestamp", FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance()
                .collection("users").document(user.getUid())
                .collection("bmiHistory")
                .add(entry);
    }

    // Reads a number from a field. Optional fields default to 0 when empty.
    private float parse(EditText field, boolean required) {
        String text = field.getText().toString().trim();
        if (text.isEmpty()) {
            if (required) throw new NumberFormatException("empty");
            return 0f;
        }
        return Float.parseFloat(text);
    }

    // 5.0 -> "5", 5.5 -> "5.5"
    private String trim(float value) {
        return value == (long) value ? String.valueOf((long) value) : String.valueOf(value);
    }
}