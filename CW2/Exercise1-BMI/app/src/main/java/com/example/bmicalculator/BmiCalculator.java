package com.example.bmicalculator;

/**
 * Holds the BMI maths so it is kept separate from the screen code.
 * All methods are static because this class does not need to store anything.
 */
public class BmiCalculator {

    // Unit positions, these match the order of the arrays in strings.xml
    public static final int WEIGHT_KG = 0;
    public static final int WEIGHT_LB = 1;

    public static final int HEIGHT_CM = 0;
    public static final int HEIGHT_M = 1;
    public static final int HEIGHT_IN = 2;

    // BMI categories (WHO adult ranges)
    public static final int UNDERWEIGHT = 0;
    public static final int NORMAL = 1;
    public static final int OVERWEIGHT = 2;
    public static final int OBESE = 3;

    // Reasonable ranges for each unit, in the same order as the unit arrays
    public static final double[] MIN_WEIGHT = {20, 44};
    public static final double[] MAX_WEIGHT = {300, 660};
    public static final double[] MIN_HEIGHT = {50, 0.5, 20};
    public static final double[] MAX_HEIGHT = {250, 2.5, 98};

    private static final double KG_PER_POUND = 0.45359237;
    private static final double METRES_PER_INCH = 0.0254;

    public static double convertWeightToKg(double weight, int unit) {
        if (unit == WEIGHT_LB) {
            return weight * KG_PER_POUND;
        }
        return weight;
    }

    public static double convertHeightToMetres(double height, int unit) {
        if (unit == HEIGHT_CM) {
            return height / 100;
        } else if (unit == HEIGHT_IN) {
            return height * METRES_PER_INCH;
        }
        return height;
    }

    public static boolean isWeightInRange(double weight, int unit) {
        return weight >= MIN_WEIGHT[unit] && weight <= MAX_WEIGHT[unit];
    }

    public static boolean isHeightInRange(double height, int unit) {
        return height >= MIN_HEIGHT[unit] && height <= MAX_HEIGHT[unit];
    }

    // BMI = weight (kg) / (height (m) x height (m))
    public static double calculateBmi(double weightKg, double heightMetres) {
        return weightKg / (heightMetres * heightMetres);
    }

    public static int getCategory(double bmi) {
        if (bmi < 18.5) {
            return UNDERWEIGHT;
        } else if (bmi < 25) {
            return NORMAL;
        } else if (bmi < 30) {
            return OVERWEIGHT;
        } else {
            return OBESE;
        }
    }
}
