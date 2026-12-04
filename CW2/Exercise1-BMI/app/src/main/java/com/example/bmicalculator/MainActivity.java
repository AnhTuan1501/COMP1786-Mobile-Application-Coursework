package com.example.bmicalculator;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_BMI = "bmi";

    private TextInputLayout weightLayout;
    private TextInputLayout heightLayout;
    private EditText weightInput;
    private EditText heightInput;
    private Spinner weightUnitSpinner;
    private Spinner heightUnitSpinner;
    private MaterialCardView resultCard;
    private TextView bmiValueText;
    private TextView categoryText;
    private TextView adviceText;

    // -1 means nothing has been calculated yet
    private double lastBmi = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        weightLayout = findViewById(R.id.weightLayout);
        heightLayout = findViewById(R.id.heightLayout);
        weightInput = findViewById(R.id.weightInput);
        heightInput = findViewById(R.id.heightInput);
        weightUnitSpinner = findViewById(R.id.weightUnitSpinner);
        heightUnitSpinner = findViewById(R.id.heightUnitSpinner);
        resultCard = findViewById(R.id.resultCard);
        bmiValueText = findViewById(R.id.bmiValueText);
        categoryText = findViewById(R.id.categoryText);
        adviceText = findViewById(R.id.adviceText);
        Button calculateButton = findViewById(R.id.calculateButton);
        Button clearButton = findViewById(R.id.clearButton);

        setUpSpinner(weightUnitSpinner, R.array.weight_units);
        setUpSpinner(heightUnitSpinner, R.array.height_units);

        calculateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculate();
            }
        });

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAll();
            }
        });

        // Show the last result again after the screen is rotated
        if (savedInstanceState != null) {
            lastBmi = savedInstanceState.getDouble(KEY_BMI, -1);
            if (lastBmi > 0) {
                showResult(lastBmi);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putDouble(KEY_BMI, lastBmi);
    }

    private void setUpSpinner(Spinner spinner, int arrayId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        // When the unit changes, the old error messages no longer apply
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                weightLayout.setError(null);
                heightLayout.setError(null);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void calculate() {
        hideKeyboard();
        weightLayout.setError(null);
        heightLayout.setError(null);

        int weightUnit = weightUnitSpinner.getSelectedItemPosition();
        int heightUnit = heightUnitSpinner.getSelectedItemPosition();
        String[] weightUnits = getResources().getStringArray(R.array.weight_units);
        String[] heightUnits = getResources().getStringArray(R.array.height_units);

        // Read and check the weight
        double weight = readNumber(weightInput, weightLayout, R.string.error_empty_weight);
        boolean weightOk = weight > 0;
        if (weightOk && !BmiCalculator.isWeightInRange(weight, weightUnit)) {
            weightLayout.setError(getString(R.string.error_weight_range,
                    formatNumber(BmiCalculator.MIN_WEIGHT[weightUnit]),
                    formatNumber(BmiCalculator.MAX_WEIGHT[weightUnit]),
                    weightUnits[weightUnit]));
            weightOk = false;
        }

        // Read and check the height
        double height = readNumber(heightInput, heightLayout, R.string.error_empty_height);
        boolean heightOk = height > 0;
        if (heightOk && !BmiCalculator.isHeightInRange(height, heightUnit)) {
            heightLayout.setError(getString(R.string.error_height_range,
                    formatNumber(BmiCalculator.MIN_HEIGHT[heightUnit]),
                    formatNumber(BmiCalculator.MAX_HEIGHT[heightUnit]),
                    heightUnits[heightUnit]));
            heightOk = false;
        }

        if (!weightOk || !heightOk) {
            hideResult();
            return;
        }

        double weightKg = BmiCalculator.convertWeightToKg(weight, weightUnit);
        double heightMetres = BmiCalculator.convertHeightToMetres(height, heightUnit);
        double bmi = BmiCalculator.calculateBmi(weightKg, heightMetres);

        if (Double.isNaN(bmi) || Double.isInfinite(bmi)) {
            heightLayout.setError(getString(R.string.error_calculation));
            hideResult();
            return;
        }

        lastBmi = bmi;
        showResult(bmi);
    }

    /**
     * Reads a number from a text box.
     * Returns -1 and shows an error if the box is empty or not a valid number.
     */
    private double readNumber(EditText input, TextInputLayout layout, int emptyErrorId) {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) {
            layout.setError(getString(emptyErrorId));
            return -1;
        }

        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            layout.setError(getString(R.string.error_not_number));
            return -1;
        }

        if (value <= 0 || Double.isNaN(value) || Double.isInfinite(value)) {
            layout.setError(getString(R.string.error_not_positive));
            return -1;
        }
        return value;
    }

    private void showResult(double bmi) {
        int category = BmiCalculator.getCategory(bmi);
        int nameId;
        int adviceId;
        int colourId;

        if (category == BmiCalculator.UNDERWEIGHT) {
            nameId = R.string.category_underweight;
            adviceId = R.string.advice_underweight;
            colourId = R.color.bmi_underweight;
        } else if (category == BmiCalculator.NORMAL) {
            nameId = R.string.category_normal;
            adviceId = R.string.advice_normal;
            colourId = R.color.bmi_normal;
        } else if (category == BmiCalculator.OVERWEIGHT) {
            nameId = R.string.category_overweight;
            adviceId = R.string.advice_overweight;
            colourId = R.color.bmi_overweight;
        } else {
            nameId = R.string.category_obese;
            adviceId = R.string.advice_obese;
            colourId = R.color.bmi_obese;
        }

        int colour = ContextCompat.getColor(this, colourId);
        bmiValueText.setText(String.format(Locale.UK, "%.1f", bmi));
        bmiValueText.setTextColor(colour);
        categoryText.setText(nameId);
        categoryText.setBackgroundColor(colour);
        adviceText.setText(adviceId);
        resultCard.setStrokeColor(colour);
        resultCard.setVisibility(View.VISIBLE);
    }

    private void hideResult() {
        lastBmi = -1;
        resultCard.setVisibility(View.GONE);
    }

    private void clearAll() {
        weightInput.setText("");
        heightInput.setText("");
        weightLayout.setError(null);
        heightLayout.setError(null);
        weightUnitSpinner.setSelection(0);
        heightUnitSpinner.setSelection(0);
        hideResult();
        weightInput.requestFocus();
    }

    // Shows 0.5 as "0.5" but 20.0 as "20"
    private String formatNumber(double number) {
        if (number == Math.floor(number)) {
            return String.valueOf((int) number);
        }
        return String.valueOf(number);
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
