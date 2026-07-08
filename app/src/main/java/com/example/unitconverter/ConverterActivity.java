package com.example.unitconverter;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import java.util.HashMap;
import java.util.Map;

public class ConverterActivity extends AppCompatActivity {

    private String category;
    private AutoCompleteTextView spinnerFrom, spinnerTo;
    private TextInputEditText etValue;
    private TextView tvResult;
    private ImageView btnSwap;

    private final Map<String, Double> lengthUnits = new HashMap<String, Double>() {{
        put("Meter", 1.0);
        put("Kilometer", 1000.0);
        put("Centimeter", 0.01);
        put("Millimeter", 0.001);
        put("Mile", 1609.34);
        put("Yard", 0.9144);
        put("Foot", 0.3048);
        put("Inch", 0.0254);
    }};

    private final Map<String, Double> weightUnits = new HashMap<String, Double>() {{
            put("Kilogram", 1.0);
            put("Gram", 0.001);
            put("Milligram", 0.000001);
            put("Pound", 0.453592);
            put("Ounce", 0.0283495);
        }};

    private final Map<String, Double> volumeUnits = new HashMap<String, Double>() {{
        put("Liter", 1.0);
        put("Milliliter", 0.001);
        put("Gallon", 3.78541);
        put("Quart", 0.946353);
        put("Pint", 0.473176);
        put("Cup", 0.236588);
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_converter);

        category = getIntent().getStringExtra("CATEGORY");
        if (category == null) category = "Length";

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(category + " Converter");
        toolbar.setNavigationOnClickListener(v -> finish());

        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        etValue = findViewById(R.id.etValue);
        tvResult = findViewById(R.id.tvResult);
        btnSwap = findViewById(R.id.btnSwap);

        setupSpinners();

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                convert();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };

        etValue.addTextChangedListener(textWatcher);
        spinnerFrom.setOnItemClickListener((parent, view, position, id) -> convert());
        spinnerTo.setOnItemClickListener((parent, view, position, id) -> convert());

        btnSwap.setOnClickListener(v -> {
            String from = spinnerFrom.getText().toString();
            String to = spinnerTo.getText().toString();
            spinnerFrom.setText(to, false);
            spinnerTo.setText(from, false);
            convert();
        });
    }

    private void setupSpinners() {
        String[] units;
        switch (category) {
            case "Weight":
                units = weightUnits.keySet().toArray(new String[0]);
                break;
            case "Temperature":
                units = new String[]{"Celsius", "Fahrenheit", "Kelvin"};
                break;
            case "Volume":
                units = volumeUnits.keySet().toArray(new String[0]);
                break;
            default:
                units = lengthUnits.keySet().toArray(new String[0]);
                break;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, units);
        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);

        if (units.length >= 2) {
            spinnerFrom.setText(units[0], false);
            spinnerTo.setText(units[1], false);
        }
    }

    private void convert() {
        String fromUnit = spinnerFrom.getText().toString();
        String toUnit = spinnerTo.getText().toString();
        String valueStr = etValue.getText().toString();

        if (valueStr.isEmpty() || valueStr.equals(".")) {
            tvResult.setText("0.00");
            return;
        }

        double value = Double.parseDouble(valueStr);
        double result = 0;

        if (category.equals("Temperature")) {
            result = convertTemperature(value, fromUnit, toUnit);
        } else {
            Map<String, Double> unitsMap = getUnitsMap();
            if (unitsMap != null && unitsMap.containsKey(fromUnit) && unitsMap.containsKey(toUnit)) {
                double baseValue = value * unitsMap.get(fromUnit);
                result = baseValue / unitsMap.get(toUnit);
            }
        }

        tvResult.setText(String.format("%.4f", result));
    }

    private Map<String, Double> getUnitsMap() {
        switch (category) {
            case "Weight": return weightUnits;
            case "Volume": return volumeUnits;
            case "Length": return lengthUnits;
            default: return null;
        }
    }

    private double convertTemperature(double value, String from, String to) {
        if (from.equals(to)) return value;

        double celsius;
        // Convert to Celsius first
        if (from.equals("Celsius")) celsius = value;
        else if (from.equals("Fahrenheit")) celsius = (value - 32) * 5 / 9;
        else celsius = value - 273.15;

        // Convert Celsius to target
        if (to.equals("Celsius")) return celsius;
        else if (to.equals("Fahrenheit")) return (celsius * 9 / 5) + 32;
        else return celsius + 273.15;
    }
}
