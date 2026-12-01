package com.bmiapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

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

        unitGroup.setOnCheckedChangeListener((group, checkedId) -> {
            boolean imperial = checkedId == R.id.rbImperial;
            imperialFields.setVisibility(imperial ? View.VISIBLE : View.GONE);
            metricFields.setVisibility(imperial ? View.GONE : View.VISIBLE);
            tvResult.setText("");
        });

        btnCalculate.setOnClickListener(v -> calculate());
    }

    private void calculate() {
        try {
            float bmi;
            if (unitGroup.getCheckedRadioButtonId() == R.id.rbImperial) {
                float feet = parse(etFeet, true);
                float inches = parse(etInches, false); // optional, defaults to 0
                float weight = parse(etWeightLbs, true);
                bmi = imperialCalculator.calculate(feet, inches, weight);
            } else {
                float heightCm = parse(etHeightCm, true);
                float weightKg = parse(etWeightKg, true);
                bmi = metricCalculator.calculate(weightKg, heightCm / 100f);
            }
            tvResult.setText(String.format("Your BMI is: %.1f. %s",
                    bmi, metricCalculator.getCategory(bmi)));
        } catch (NumberFormatException e) {
            tvResult.setText("Please fill in all required fields with valid numbers.");
        } catch (ArithmeticException e) {
            tvResult.setText("Height must be greater than zero.");
        }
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
}