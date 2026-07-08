package com.example.unitconverter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialCardView cardLength = findViewById(R.id.cardLength);
        MaterialCardView cardWeight = findViewById(R.id.cardWeight);
        MaterialCardView cardTemperature = findViewById(R.id.cardTemperature);
        MaterialCardView cardVolume = findViewById(R.id.cardVolume);

        cardLength.setOnClickListener(v -> openConverter("Length"));
        cardWeight.setOnClickListener(v -> openConverter("Weight"));
        cardTemperature.setOnClickListener(v -> openConverter("Temperature"));
        cardVolume.setOnClickListener(v -> openConverter("Volume"));
    }

    private void openConverter(String category) {
        Intent intent = new Intent(this, ConverterActivity.class);
        intent.putExtra("CATEGORY", category);
        startActivity(intent);
    }
}
