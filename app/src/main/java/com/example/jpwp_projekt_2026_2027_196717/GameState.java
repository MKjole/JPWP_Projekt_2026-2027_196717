package com.example.jpwp_projekt_2026_2027_196717;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameState {
    private int budget;
    private int day;
    private int co2Level;
    private int happiness;
    private int powerDemand;
    private List<PowerPlant> powerPlants;
    private String currentStatus;
    private String currentEvent;
    private int lastIncome;
    private int lastCo2Delta;
    private int lastHappinessDelta;
    private boolean gameOver;
    private boolean victory;

    public GameState() {
        initDefaultState();
    }

    public void initDefaultState() {
        this.budget = 5000;
        this.day = 1;
        this.co2Level = 10;
        this.happiness = 50;
        this.powerDemand = 30;
        this.currentStatus = "Stabilny. Mieszkańcy są zadowoleni z czystego powietrza.";
        this.currentEvent = "Brak wydarzeń";
        this.lastIncome = 0;
        this.lastCo2Delta = 0;
        this.lastHappinessDelta = 0;
        this.gameOver = false;
        this.victory = false;

        this.powerPlants = new ArrayList<>();
        powerPlants.add(new PowerPlant("coal", "Elektrownia węglowa", 3000, 50, 15, false, false));
        powerPlants.add(new PowerPlant("wind", "Turbina wiatrowa", 3000, 20, 0, false, false));
        powerPlants.add(new PowerPlant("solar", "Panel słoneczny", 5000, 25, 0, false, false));
        powerPlants.add(new PowerPlant("nuclear", "Elektrownia atomowa", 8000, 80, 5, false, false));
    }

    public int calculateProduction() {
        int total = 0;
        for (PowerPlant plant : powerPlants) {
            if (plant.isPurchased() && plant.isEnabled()) {
                total += plant.getEnergyOutput();
            }
        }
        return total;
    }

    public int calculateReserve() {
        return calculateProduction() - powerDemand;
    }

    // TODO: Добавить диалоговое окно с выбором решения игроком во время сбоя
    // TODO: Необходимо сбалансировать растущий спрос на электроэнергию в ближайшие дни
    public void processNextDay() {
        int reserve = calculateReserve();

        int reserveHappinessDelta;
        if (reserve < 0) {
            lastIncome = 0;
            int deficitPenalty = Math.max(1, Math.abs(reserve) / 5);
            reserveHappinessDelta = -deficitPenalty;
        } else {
            lastIncome = reserve * 30;
            reserveHappinessDelta = Math.max(0, reserve / 20);
        }

        int totalEmissions = 0;
        for (PowerPlant plant : powerPlants) {
            if (plant.isPurchased() && plant.isEnabled()) {
                totalEmissions += plant.getCo2Emissions();
            }
        }

        int co2Change = totalEmissions;
        if (totalEmissions == 0 && co2Level > 0) {
            co2Change = -10;
        }

        int cleanlinessHappinessDelta;
        if (co2Level + co2Change < 100) {
            cleanlinessHappinessDelta = 1;
        } else {
            cleanlinessHappinessDelta = -5;
        }

        Random random = new Random();
        int eventHappinessDelta = 0;
        if (random.nextInt(100) < 30) {
            int eventType = random.nextInt(4);
            switch (eventType) {
                case 0:
                    currentEvent = "Awaria! (+30% CO2)";
                    co2Change += 30;
                    break;
                case 1:
                    currentEvent = "Słoneczny dzień! (+600$)";
                    lastIncome += 600;
                    break;
                case 2:
                    currentEvent = "Wiatr! (+300$ z wiatraków)";
                    lastIncome += 300;
                    break;
                case 3:
                    currentEvent = "Festiwal ekologiczny! (+5% Radości)";
                    eventHappinessDelta += 5;
                    break;
            }
        } else {
            currentEvent = "Brak wydarzeń";
        }

        this.lastCo2Delta = co2Change;
        this.co2Level = Math.max(0, Math.min(100, this.co2Level + co2Change));

        this.lastHappinessDelta = reserveHappinessDelta + cleanlinessHappinessDelta + eventHappinessDelta;
        this.happiness = Math.max(0, Math.min(100, this.happiness + lastHappinessDelta));

        this.budget += lastIncome;
        this.day++;

        if (day % 3 == 0) {
            this.powerDemand += 2;
        }

        if (this.co2Level < 50) {
            this.currentStatus = "Stabilny. Mieszkańcy są zadowoleni z czystego powietrza.";
        } else if (this.co2Level < 80) {
            this.currentStatus = "Uwaga: Wysokie stężenie CO2 w powietrzu!";
        } else {
            this.currentStatus = "KRYZYS: Krytyczny poziom zanieczyszczenia powietrza!";
        }

        if (this.happiness <= 0) {
            this.gameOver = true;
        } else if (this.happiness >= 100) {
            this.victory = true;
        }
    }

    public int getBudget() { return budget; }
    public void setBudget(int budget) { this.budget = budget; }

    public int getDay() { return day; }

    public int getCo2Level() { return co2Level; }

    public int getHappiness() { return happiness; }

    public int getPowerDemand() { return powerDemand; }

    public List<PowerPlant> getPowerPlants() { return powerPlants; }

    public String getCurrentStatus() { return currentStatus; }
    public String getCurrentEvent() { return currentEvent; }

    public int getLastIncome() { return lastIncome; }
    public int getLastCo2Delta() { return lastCo2Delta; }
    public int getLastHappinessDelta() { return lastHappinessDelta; }

    public boolean isGameOver() { return gameOver; }
    public boolean isVictory() { return victory; }

    public JSONObject toJSONObject() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("budget", budget);
        json.put("day", day);
        json.put("co2Level", co2Level);
        json.put("happiness", happiness);
        json.put("powerDemand", powerDemand);
        json.put("currentStatus", currentStatus);
        json.put("currentEvent", currentEvent);
        json.put("lastIncome", lastIncome);
        json.put("lastCo2Delta", lastCo2Delta);
        json.put("lastHappinessDelta", lastHappinessDelta);
        json.put("gameOver", gameOver);
        json.put("victory", victory);

        JSONArray plantsArray = new JSONArray();
        for (PowerPlant plant : powerPlants) {
            plantsArray.put(plant.toJSONObject());
        }
        json.put("powerPlants", plantsArray);

        return json;
    }

    public static GameState fromJSONObject(JSONObject json) throws JSONException {
        GameState state = new GameState();
        state.budget = json.getInt("budget");
        state.day = json.getInt("day");
        state.co2Level = json.getInt("co2Level");
        state.happiness = json.getInt("happiness");
        state.powerDemand = json.getInt("powerDemand");
        state.currentStatus = json.getString("currentStatus");
        state.currentEvent = json.getString("currentEvent");
        state.lastIncome = json.getInt("lastIncome");
        state.lastCo2Delta = json.getInt("lastCo2Delta");
        state.lastHappinessDelta = json.getInt("lastHappinessDelta");
        state.gameOver = json.getBoolean("gameOver");
        state.victory = json.getBoolean("victory");

        JSONArray plantsArray = json.getJSONArray("powerPlants");
        state.powerPlants = new ArrayList<>();
        for (int i = 0; i < plantsArray.length(); i++) {
            state.powerPlants.add(PowerPlant.fromJSONObject(plantsArray.getJSONObject(i)));
        }

        return state;
    }
}
