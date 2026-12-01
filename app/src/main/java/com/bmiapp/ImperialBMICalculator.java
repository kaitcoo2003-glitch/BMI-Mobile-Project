package com.bmiapp;

public class ImperialBMICalculator extends BMICalculator {

    public float calculate(float feet, float inches, float weightLbs) {
        float totalInches = (feet * 12) + inches;
        float denominator = totalInches * totalInches;
        if (denominator == 0) {
            throw new ArithmeticException("BMI denominator cannot be zero");
        }
        return 703 * weightLbs / denominator;
    }
}
