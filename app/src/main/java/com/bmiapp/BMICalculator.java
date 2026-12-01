package com.bmiapp;

public class BMICalculator {
    public float calculate(float weightKg, float heightMeters) {
        float denominator = heightMeters * heightMeters;
        if (denominator == 0) {
            throw new ArithmeticException("BMI denominator cannot be zero");
        }
        return weightKg / denominator;
    }

    public String getCategory(float bmi) {
        if (bmi < 18.5) return "You are underweight.";
        if (bmi < 25.0) return "Your BMI is in normal range.";
        if (bmi < 30.0) return "You are overweight.";
        return "Your BMI is in the obese range.";
    }
}
