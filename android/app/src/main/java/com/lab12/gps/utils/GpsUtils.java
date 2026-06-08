package com.lab12.gps.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.provider.Settings;
import androidx.core.content.ContextCompat;

/**
 * Lab 12 — Utilitaires GPS et réseau
 */
public class GpsUtils {

    private GpsUtils() {}

    // ─── Permissions ──────────────────────────────────────────────────────

    /** Vérifie si la permission ACCESS_FINE_LOCATION est accordée */
    public static boolean hasLocationPermission(Context context) {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    // ─── GPS activé ───────────────────────────────────────────────────────

    /** Vérifie si le GPS hardware est activé dans les paramètres */
    public static boolean isGpsEnabled(Context context) {
        LocationManager lm = (LocationManager)
            context.getSystemService(Context.LOCATION_SERVICE);
        return lm != null && lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    /** Vérifie si la localisation réseau est activée */
    public static boolean isNetworkLocationEnabled(Context context) {
        LocationManager lm = (LocationManager)
            context.getSystemService(Context.LOCATION_SERVICE);
        return lm != null && lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    // ─── Réseau ───────────────────────────────────────────────────────────

    /** Vérifie si l'appareil est connecté à un réseau (Wi-Fi ou données) */
    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager)
            context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

    // ─── Formatage ────────────────────────────────────────────────────────

    /** Formate les coordonnées en chaîne lisible */
    public static String formatCoords(double lat, double lon) {
        return String.format("%.6f° %s, %.6f° %s",
            Math.abs(lat),  lat  >= 0 ? "N" : "S",
            Math.abs(lon),  lon  >= 0 ? "E" : "O");
    }

    /** Formate la précision */
    public static String formatAccuracy(float accuracy) {
        if (accuracy <= 0) return "N/A";
        return String.format("±%.0f m", accuracy);
    }

    /** Formate l'altitude */
    public static String formatAltitude(double altitude) {
        return String.format("%.1f m", altitude);
    }

    /** Formate la vitesse (m/s → km/h) */
    public static String formatSpeed(float speedMs) {
        float kmh = speedMs * 3.6f;
        return String.format("%.1f km/h", kmh);
    }

    // ─── Calcul de distance ───────────────────────────────────────────────

    /**
     * Calcule la distance en mètres entre deux points GPS.
     * Utilise la formule de Haversine via Location.distanceBetween().
     */
    public static float distanceBetween(double lat1, double lon1,
                                        double lat2, double lon2) {
        float[] result = new float[1];
        Location.distanceBetween(lat1, lon1, lat2, lon2, result);
        return result[0];
    }

    /**
     * Détermine si une position est "meilleure" qu'une autre.
     * Critères : fraîcheur (< 2 min) et précision.
     */
    public static boolean isBetterLocation(Location newLocation,
                                           Location currentBestLocation) {
        if (currentBestLocation == null) return true;

        long timeDelta = newLocation.getTime() - currentBestLocation.getTime();
        final long TWO_MINUTES = 1000 * 60 * 2;

        boolean isSignificantlyNewer  = timeDelta > TWO_MINUTES;
        boolean isSignificantlyOlder  = timeDelta < -TWO_MINUTES;
        boolean isNewer               = timeDelta > 0;

        if (isSignificantlyNewer) return true;
        if (isSignificantlyOlder) return false;

        float accuracyDelta = newLocation.getAccuracy() - currentBestLocation.getAccuracy();
        boolean isMoreAccurate        = accuracyDelta < 0;
        boolean isSignificantlyLessAccurate = accuracyDelta > 200;

        if (isMoreAccurate)               return true;
        if (isNewer && !isSignificantlyLessAccurate) return true;

        return false;
    }

    /**
     * Génère un identifiant unique pour l'appareil (basé sur l'ID Android).
     * Préfixe avec "device_" pour la lisibilité.
     */
    public static String getDeviceId(Context context) {
        String androidId = Settings.Secure.getString(
            context.getContentResolver(),
            Settings.Secure.ANDROID_ID
        );
        return "device_" + (androidId != null ? androidId.substring(0, 8) : "unknown");
    }
}
