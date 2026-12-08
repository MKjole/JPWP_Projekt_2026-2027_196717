package com.example.jpwp_projekt_2026_2027_196717;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ResultActivity extends AppCompatActivity {

    private GameState gameState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        gameState = FileManager.loadGame(this);
        if (gameState == null) {
            gameState = new GameState();
        }

        TextView tvBudget = findViewById(R.id.textViewResultBudget);
        TextView tvCO2 = findViewById(R.id.textViewResultCO2);
        TextView tvHappiness = findViewById(R.id.textViewResultHappiness);

        TextView tvTitle = findViewById(R.id.textViewEndDayTitle);
        TextView tvIncome = findViewById(R.id.textViewIncome);
        TextView tvCO2Change = findViewById(R.id.textViewCO2Change);
        TextView tvHappinessChange = findViewById(R.id.textViewHappinessChange);
        Button btnStartNextDay = findViewById(R.id.buttonStartNextDay);

        tvBudget.setText("Budżet: " + gameState.getBudget() + "$");
        tvCO2.setText("CO2: " + gameState.getCo2Level() + "/100%");
        tvHappiness.setText("Radość: " + gameState.getHappiness() + "%");

        if (gameState.isGameOver()) {
            tvTitle.setText("KONIEC GRY (PRZEGRANA)");
            tvTitle.setTextColor(Color.parseColor("#D32F2F"));
            tvIncome.setText("Radość mieszkańców spadła do 0%!");
            tvCO2Change.setText("Mieszkańcy opuścili miasto.");
            tvHappinessChange.setText("Koniec gry.");
            btnStartNextDay.setText("MENU GŁÓWNE");
            btnStartNextDay.setOnClickListener(v -> {
                FileManager.deleteSaveGame(ResultActivity.this);
                Intent intent = new Intent(ResultActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        } else if (gameState.isVictory()) {
            tvTitle.setText("WYGRANA!");
            tvTitle.setTextColor(Color.parseColor("#2E7D32"));
            tvIncome.setText("Osiągnięto 100% Radości!");
            tvCO2Change.setText("Gdańsk jest najczystszym miastem!");
            tvHappinessChange.setText("Gratulacje!");
            btnStartNextDay.setText("MENU GŁÓWNE");
            btnStartNextDay.setOnClickListener(v -> {
                FileManager.deleteSaveGame(ResultActivity.this);
                Intent intent = new Intent(ResultActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        } else {
            tvTitle.setText("KONIEC DZIEŃ " + (gameState.getDay() - 1));
            tvIncome.setText("Dochód: +" + gameState.getLastIncome() + "$");

            int co2Delta = gameState.getLastCo2Delta();
            tvCO2Change.setText("CO2: " + (co2Delta >= 0 ? "+" : "") + co2Delta + "%");
            if (co2Delta > 0) {
                tvCO2Change.setTextColor(Color.parseColor("#E65100"));
            } else {
                tvCO2Change.setTextColor(Color.parseColor("#2E7D32"));
            }

            int happinessDelta = gameState.getLastHappinessDelta();
            tvHappinessChange.setText("Radość: " + (happinessDelta >= 0 ? "+" : "") + happinessDelta + "%");
            if (happinessDelta < 0) {
                tvHappinessChange.setTextColor(Color.parseColor("#D32F2F"));
            } else {
                tvHappinessChange.setTextColor(Color.parseColor("#3F51B5"));
            }

            btnStartNextDay.setText("START DZIEŃ " + gameState.getDay());
            btnStartNextDay.setOnClickListener(v -> finish());
        }
    }
}
