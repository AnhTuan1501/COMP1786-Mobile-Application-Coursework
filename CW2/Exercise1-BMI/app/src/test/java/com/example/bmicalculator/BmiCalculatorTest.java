package com.example.bmicalculator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BmiCalculatorTest {

    @Test
    public void bmiIsCorrectForMetricValues() {
        double heightM = BmiCalculator.convertHeightToMetres(175, BmiCalculator.HEIGHT_CM);
        double bmi = BmiCalculator.calculateBmi(70, heightM);
        assertEquals(22.86, bmi, 0.01);
    }

    @Test
    public void poundsAndInchesGiveTheSameBmi() {
        double kg = BmiCalculator.convertWeightToKg(154.32, BmiCalculator.WEIGHT_LB);
        double m = BmiCalculator.convertHeightToMetres(68.9, BmiCalculator.HEIGHT_IN);
        assertEquals(22.86, BmiCalculator.calculateBmi(kg, m), 0.05);
    }

    @Test
    public void metresAreNotChanged() {
        assertEquals(1.75, BmiCalculator.convertHeightToMetres(1.75, BmiCalculator.HEIGHT_M), 0.0001);
    }

    @Test
    public void categoriesUseTheCorrectBoundaries() {
        assertEquals(BmiCalculator.UNDERWEIGHT, BmiCalculator.getCategory(18.4));
        assertEquals(BmiCalculator.NORMAL, BmiCalculator.getCategory(18.5));
        assertEquals(BmiCalculator.NORMAL, BmiCalculator.getCategory(24.9));
        assertEquals(BmiCalculator.OVERWEIGHT, BmiCalculator.getCategory(25));
        assertEquals(BmiCalculator.OVERWEIGHT, BmiCalculator.getCategory(29.9));
        assertEquals(BmiCalculator.OBESE, BmiCalculator.getCategory(30));
    }

    @Test
    public void rangesAreCheckedInTheChosenUnit() {
        assertTrue(BmiCalculator.isWeightInRange(70, BmiCalculator.WEIGHT_KG));
        assertFalse(BmiCalculator.isWeightInRange(5, BmiCalculator.WEIGHT_KG));
        assertFalse(BmiCalculator.isWeightInRange(500, BmiCalculator.WEIGHT_KG));
        assertTrue(BmiCalculator.isWeightInRange(500, BmiCalculator.WEIGHT_LB));
        assertTrue(BmiCalculator.isHeightInRange(1.8, BmiCalculator.HEIGHT_M));
        assertFalse(BmiCalculator.isHeightInRange(180, BmiCalculator.HEIGHT_M));
        assertFalse(BmiCalculator.isHeightInRange(300, BmiCalculator.HEIGHT_CM));
    }
}
