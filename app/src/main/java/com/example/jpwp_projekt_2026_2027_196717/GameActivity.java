package com.example.jpwp_projekt_2026_2027_196717;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class GameActivity extends AppCompatActivity {

    private GameState gameState;

    private TextView tvBudget;
    private TextView tvCO2;
    private TextView tvHappiness;
    private TextView tvCityHeader;
    private TextView tvPowerDemand;
    private TextView tvCleanliness;
    private TextView tvCurrentProduction;
    private TextView tvPowerReserve;
    private TextView tvStatusDesc;
    private TextView tvEventDesc;
    private LinearLayout containerShopPlants;
    private Button btnPause;
    private Button btnNextDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();

        boolean resetGame = getIntent().getBooleanExtra("RESET_GAME", false);

        if (resetGame) {
            gameState = new GameState();
            FileManager.saveGame(this, gameState);
        } else {
            gameState = FileManager.loadGame(this);
            if (gameState == null) {
                gameState = new GameState();
                FileManager.saveGame(this, gameState);
            }
        }

        btnPause.setOnClickListener(v -> showPauseDialog());
        btnNextDay.setOnClickListener(v -> processNextDayTransition());

        updateUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gameState != null) {
            GameState loaded = FileManager.loadGame(this);
            if (loaded != null) {
                gameState = loaded;
            }
            updateUI();
        }
    }

    private void initViews() {
        tvBudget = findViewById(R.id.textViewBudget);
        tvCO2 = findViewById(R.id.textViewCO2);
        tvHappiness = findViewById(R.id.textViewHappiness);
        tvCityHeader = findViewById(R.id.textViewCityHeader);
        tvPowerDemand = findViewById(R.id.textViewPowerDemand);
        tvCleanliness = findViewById(R.id.textViewCleanliness);
        tvCurrentProduction = findViewById(R.id.textViewCurrentProduction);
        tvPowerReserve = findViewById(R.id.textViewPowerReserve);
        tvStatusDesc = findViewById(R.id.textViewStatusDesc);
        tvEventDesc = findViewById(R.id.textViewEventDesc);
        containerShopPlants = findViewById(R.id.containerShopPlants);
        btnPause = findViewById(R.id.buttonPause);
        btnNextDay = findViewById(R.id.buttonNextDay);
    }

    private void updateUI() {
        if (gameState == null) return;

        tvBudget.setText("Budżet: " + gameState.getBudget() + "$");
        tvCO2.setText("CO2: " + gameState.getCo2Level() + "/100%");
        tvHappiness.setText("Radość: " + gameState.getHappiness() + "%");

        tvCityHeader.setText("MIASTO GDAŃSK (DZIEŃ " + gameState.getDay() + ")");
        tvPowerDemand.setText("Pobór prądu: " + gameState.getPowerDemand() + " MW");
        tvCurrentProduction.setText("Obecna produkcja: " + gameState.calculateProduction() + " MW");

        int reserve = gameState.calculateReserve();
        if (reserve < 0) {
            int penalty = Math.max(1, Math.abs(reserve) / 5);
            tvPowerReserve.setText("Rezerwa prądu: " + reserve + " MW (-" + penalty + "% Radość, +0$)");
            tvPowerReserve.setTextColor(Color.parseColor("#D32F2F"));
        } else {
            int income = reserve * 30;
            int happinessBonus = Math.max(0, reserve / 20);
            tvPowerReserve.setText("Rezerwa prądu: +" + reserve + " MW (+" + happinessBonus + "% Radość, +" + income + "$)");
            tvPowerReserve.setTextColor(Color.parseColor("#2E7D32"));
        }

        if (gameState.getCo2Level() < 100) {
            tvCleanliness.setText("Czystość: CO2 < 100% (+1% Radość)");
            tvCleanliness.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            tvCleanliness.setText("Czystość: CO2 = 100% (-5% Radość)");
            tvCleanliness.setTextColor(Color.parseColor("#D32F2F"));
        }

        tvStatusDesc.setText(gameState.getCurrentStatus());
        tvEventDesc.setText(gameState.getCurrentEvent());

        populateShop();
    }

    private void populateShop() {
        containerShopPlants.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        List<PowerPlant> plants = gameState.getPowerPlants();

        LinearLayout currentRow = null;
        for (int i = 0; i < plants.size(); i++) {
            if (i % 2 == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                currentRow.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
                containerShopPlants.addView(currentRow);
            }

            PowerPlant plant = plants.get(i);
            View plantCard = inflater.inflate(R.layout.item_power_plant, currentRow, false);

            TextView tvName = plantCard.findViewById(R.id.textViewPlantName);
            TextView tvCost = plantCard.findViewById(R.id.textViewPlantCost);
            TextView tvEnergy = plantCard.findViewById(R.id.textViewPlantEnergy);
            TextView tvEmissions = plantCard.findViewById(R.id.textViewPlantEmissions);
            Button btnAction = plantCard.findViewById(R.id.buttonPlantAction);

            tvName.setText(plant.getName());
            tvEnergy.setText("Energia: +" + plant.getEnergyOutput() + " MW");
            tvEmissions.setText("Emisje: " + plant.getCo2Emissions() + "% CO2/d");

            if (!plant.isPurchased()) {
                tvCost.setText("Koszt: " + plant.getBuyCost() + " $");
                btnAction.setText("Kupić");
                btnAction.setBackgroundResource(R.drawable.bg_button_buy);
                btnAction.setOnClickListener(v -> {
                    if (gameState.getBudget() >= plant.getBuyCost()) {
                        gameState.setBudget(gameState.getBudget() - plant.getBuyCost());
                        plant.setPurchased(true);
                        plant.setEnabled(true);
                        FileManager.saveGame(GameActivity.this, gameState);
                        Toast.makeText(GameActivity.this, "Zakupiono: " + plant.getName(), Toast.LENGTH_SHORT).show();
                        updateUI();
                    } else {
                        Toast.makeText(GameActivity.this, "Za mało funduszy!", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                tvCost.setText("Koszt: SPRZEDANY");
                if (plant.isEnabled()) {
                    btnAction.setText("Włączony");
                    btnAction.setBackgroundResource(R.drawable.bg_button_on);
                    btnAction.setOnClickListener(v -> {
                        plant.setEnabled(false);
                        FileManager.saveGame(GameActivity.this, gameState);
                        updateUI();
                    });
                } else {
                    btnAction.setText("Wyłączony");
                    btnAction.setBackgroundResource(R.drawable.bg_button_off);
                    btnAction.setOnClickListener(v -> {
                        plant.setEnabled(true);
                        FileManager.saveGame(GameActivity.this, gameState);
                        updateUI();
                    });
                }
            }

            currentRow.addView(plantCard);
        }
    }

    private void showPauseDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Pauza")
                .setMessage("Gra została automatycznie zapisana.")
                .setPositiveButton("Kontynuuj", (dialog, which) -> dialog.dismiss())
                .setNegativeButton("Wyjdź do menu", (dialog, which) -> {
                    FileManager.saveGame(GameActivity.this, gameState);
                    finish();
                })
                .show();
    }

    private void processNextDayTransition() {
        gameState.processNextDay();
        FileManager.saveGame(this, gameState);

        Intent intent = new Intent(GameActivity.this, ResultActivity.class);
        startActivity(intent);
    }
}
