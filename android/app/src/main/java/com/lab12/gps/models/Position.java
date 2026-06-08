package com.lab12.gps.models;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Lab 12 — Partie 3 & 4
 * Modèle de données : Position GPS
 *
 * POJO qui représente une position enregistrée en base de données.
 * Utilisé pour désérialiser les réponses JSON de l'API PHP.
 */
public class Position {

    private int    id;
    private String deviceId;
    private double latitude;
    private double longitude;
    private double altitude;
    private float  accuracy;
    private float  speed;
    private String timestamp;

    // ─── Constructeurs ────────────────────────────────────────────────────

    public Position() {}

    public Position(double latitude, double longitude) {
        this.latitude  = latitude;
        this.longitude = longitude;
    }

    public Position(String deviceId, double latitude, double longitude,
                    double altitude, float accuracy) {
        this.deviceId  = deviceId;
        this.latitude  = latitude;
        this.longitude = longitude;
        this.altitude  = altitude;
        this.accuracy  = accuracy;
    }

    // ─── Désérialisation JSON ─────────────────────────────────────────────

    /**
     * Construit un objet Position depuis un JSONObject de l'API.
     * @param json objet JSON de l'API
     * @return Position hydratée
     */
    public static Position fromJson(JSONObject json) throws JSONException {
        Position p = new Position();
        p.id        = json.optInt("id", 0);
        p.deviceId  = json.optString("device_id", "");
        p.latitude  = json.optDouble("latitude",  0.0);
        p.longitude = json.optDouble("longitude", 0.0);
        p.altitude  = json.optDouble("altitude",  0.0);
        p.accuracy  = (float) json.optDouble("accuracy", 0.0);
        p.speed     = (float) json.optDouble("speed",    0.0);
        p.timestamp = json.optString("timestamp", "");
        return p;
    }

    // ─── Sérialisation JSON ───────────────────────────────────────────────

    /**
     * Convertit en JSONObject pour l'envoi POST à l'API.
     */
    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("device_id", deviceId);
        json.put("latitude",  latitude);
        json.put("longitude", longitude);
        json.put("altitude",  altitude);
        json.put("accuracy",  accuracy);
        json.put("speed",     speed);
        return json;
    }

    // ─── Utilitaires ──────────────────────────────────────────────────────

    /**
     * Représentation texte lisible pour affichage dans l'UI.
     */
    public String toDisplayString() {
        return String.format("%.6f, %.6f (±%.0fm)", latitude, longitude, accuracy);
    }

    /**
     * Vérifie si les coordonnées sont valides.
     */
    public boolean isValid() {
        return latitude != 0.0 && longitude != 0.0
            && latitude >= -90  && latitude <= 90
            && longitude >= -180 && longitude <= 180;
    }

    // ─── Getters / Setters ────────────────────────────────────────────────

    public int    getId()        { return id; }
    public String getDeviceId()  { return deviceId; }
    public double getLatitude()  { return latitude; }
    public double getLongitude() { return longitude; }
    public double getAltitude()  { return altitude; }
    public float  getAccuracy()  { return accuracy; }
    public float  getSpeed()     { return speed; }
    public String getTimestamp() { return timestamp; }

    public void setDeviceId(String deviceId)   { this.deviceId  = deviceId; }
    public void setLatitude(double latitude)   { this.latitude  = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setAltitude(double altitude)   { this.altitude  = altitude; }
    public void setAccuracy(float accuracy)    { this.accuracy  = accuracy; }
    public void setSpeed(float speed)          { this.speed     = speed; }

    @Override
    public String toString() {
        return "Position{id=" + id + ", device=" + deviceId
            + ", lat=" + latitude + ", lon=" + longitude
            + ", ts=" + timestamp + "}";
    }
}
