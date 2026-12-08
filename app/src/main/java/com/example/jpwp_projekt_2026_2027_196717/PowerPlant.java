package com.example.jpwp_projekt_2026_2027_196717;

import org.json.JSONException;
import org.json.JSONObject;

public class PowerPlant {
    private String id;
    private String name;
    private int buyCost;
    private int energyOutput; // in MW
    private int co2Emissions; // % per day
    private boolean purchased;
    private boolean enabled;

    public PowerPlant(String id, String name, int buyCost, int energyOutput, int co2Emissions, boolean purchased, boolean enabled) {
        this.id = id;
        this.name = name;
        this.buyCost = buyCost;
        this.energyOutput = energyOutput;
        this.co2Emissions = co2Emissions;
        this.purchased = purchased;
        this.enabled = enabled;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBuyCost() {
        return buyCost;
    }

    public int getEnergyOutput() {
        return energyOutput;
    }

    public int getCo2Emissions() {
        return co2Emissions;
    }

    public boolean isPurchased() {
        return purchased;
    }

    public void setPurchased(boolean purchased) {
        this.purchased = purchased;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public JSONObject toJSONObject() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("name", name);
        json.put("buyCost", buyCost);
        json.put("energyOutput", energyOutput);
        json.put("co2Emissions", co2Emissions);
        json.put("purchased", purchased);
        json.put("enabled", enabled);
        return json;
    }

    public static PowerPlant fromJSONObject(JSONObject json) throws JSONException {
        return new PowerPlant(
                json.getString("id"),
                json.getString("name"),
                json.getInt("buyCost"),
                json.getInt("energyOutput"),
                json.getInt("co2Emissions"),
                json.getBoolean("purchased"),
                json.getBoolean("enabled")
        );
    }
}
