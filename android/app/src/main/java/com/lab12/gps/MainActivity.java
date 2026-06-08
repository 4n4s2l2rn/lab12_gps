package com.lab12.gps;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.snackbar.Snackbar;
import com.lab12.gps.api.ApiClient;
import com.lab12.gps.models.Position;
import com.lab12.gps.utils.GpsUtils;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Partie 3 — GPS + Volley
 *
 * - FusedLocationProviderClient : meilleure combinaison GPS + réseau
 * - Envoi automatique des coordonnées au serveur PHP via Volley (POST)
 * - Affichage temps réel des coordonnées dans l'UI
 * - Gestion des permissions runtime (ACCESS_FINE_LOCATION)
 * - Bouton pour lancer MapsActivity
 */
public class MainActivity extends AppCompatActivity {

    // ─── Constantes ───────────────────────────────────────────────────────
    private static final int    PERMISSION_REQUEST_CODE = 1001;
    private static final long   UPDATE_INTERVAL_MS      = 5000;   // 5 secondes
    private static final long   FASTEST_INTERVAL_MS     = 2000;   // 2 secondes min
    private static final float  MIN_DISTANCE_METERS     = 5f;     // 5m de déplacement min

    // ─── Vues ─────────────────────────────────────────────────────────────
    private TextView tvLatitude, tvLongitude, tvAltitude;
    private TextView tvAccuracy, tvSpeed, tvTimestamp;
    private TextView tvStatus, tvDeviceId, tvSentCount;
    private Button   btnStartStop, btnOpenMaps, btnClearDb;
    private Switch   switchAutoSend;
    private View     cardGps, cardServer;

    // ─── GPS ──────────────────────────────────────────────────────────────
    private FusedLocationProviderClient fusedClient;
    private LocationRequest             locationRequest;
    private LocationCallback            locationCallback;
    private Location                    lastLocation;
    private boolean                     isTracking = false;

    // ─── API / Volley ─────────────────────────────────────────────────────
    private ApiClient apiClient;
    private String    deviceId;
    private int       sentCount  = 0;
    private boolean   autoSend   = true;

    // ─── Date formatter ───────────────────────────────────────────────────
    private final SimpleDateFormat sdf =
        new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

    // ─── Handler pour mises à jour périodiques ────────────────────────────
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    // ═══════════════════════════════════════════════════════════════════════

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        deviceId  = GpsUtils.getDeviceId(this);
        apiClient = ApiClient.getInstance(this);

        bindViews();
        initLocationClient();
        setupListeners();

        tvDeviceId.setText("ID : " + deviceId);
        updateStatus("GPS arrêté", false);
    }

    // ─── Binding des vues ─────────────────────────────────────────────────

    private void bindViews() {
        tvLatitude    = findViewById(R.id.tvLatitude);
        tvLongitude   = findViewById(R.id.tvLongitude);
        tvAltitude    = findViewById(R.id.tvAltitude);
        tvAccuracy    = findViewById(R.id.tvAccuracy);
        tvSpeed       = findViewById(R.id.tvSpeed);
        tvTimestamp   = findViewById(R.id.tvTimestamp);
        tvStatus      = findViewById(R.id.tvStatus);
        tvDeviceId    = findViewById(R.id.tvDeviceId);
        tvSentCount   = findViewById(R.id.tvSentCount);
        btnStartStop  = findViewById(R.id.btnStartStop);
        btnOpenMaps   = findViewById(R.id.btnOpenMaps);
        btnClearDb    = findViewById(R.id.btnClearDb);
        switchAutoSend= findViewById(R.id.switchAutoSend);
        cardGps       = findViewById(R.id.cardGps);
        cardServer    = findViewById(R.id.cardServer);
    }

    // ─── Initialisation FusedLocationProvider ────────────────────────────

    private void initLocationClient() {
        fusedClient = LocationServices.getFusedLocationProviderClient(this);

        // Paramètres de précision et fréquence
        locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                UPDATE_INTERVAL_MS)
            .setMinUpdateIntervalMillis(FASTEST_INTERVAL_MS)
            .setMinUpdateDistanceMeters(MIN_DISTANCE_METERS)
            .build();

        // Callback appelé à chaque nouvelle position
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                Location location = result.getLastLocation();
                if (location != null) {
                    lastLocation = location;
                    updateLocationUI(location);
                    if (autoSend) {
                        sendPositionToServer(location);
                    }
                }
            }
        };
    }

    // ─── Listeners des boutons ────────────────────────────────────────────

    private void setupListeners() {
        btnStartStop.setOnClickListener(v -> {
            if (isTracking) stopTracking();
            else            startTracking();
        });

        btnOpenMaps.setOnClickListener(v ->
            startActivity(new Intent(this, MapsActivity.class)));

        btnClearDb.setOnClickListener(v ->
            new AlertDialog.Builder(this)
                .setTitle("Confirmer")
                .setMessage("Supprimer toutes les positions de ce device ?")
                .setPositiveButton("Supprimer", (d, w) -> clearDevicePositions())
                .setNegativeButton("Annuler", null)
                .show());

        switchAutoSend.setOnCheckedChangeListener((v, checked) -> {
            autoSend = checked;
            Snackbar.make(cardGps,
                checked ? "Envoi automatique activé" : "Envoi automatique désactivé",
                Snackbar.LENGTH_SHORT).show();
        });
    }

    // ─── Démarrer le GPS ─────────────────────────────────────────────────

    private void startTracking() {
        if (!GpsUtils.hasLocationPermission(this)) {
            requestLocationPermission();
            return;
        }
        if (!GpsUtils.isGpsEnabled(this)) {
            showEnableGpsDialog();
            return;
        }
        if (!GpsUtils.isNetworkAvailable(this)) {
            Snackbar.make(cardGps, "⚠ Pas de connexion réseau !", Snackbar.LENGTH_LONG).show();
        }

        try {
            fusedClient.requestLocationUpdates(
                locationRequest, locationCallback, Looper.getMainLooper());
            isTracking = true;
            btnStartStop.setText("⏹ Arrêter");
            btnStartStop.setBackgroundColor(getColor(R.color.stop_color));
            updateStatus("GPS en cours...", true);

        } catch (SecurityException e) {
            updateStatus("Erreur permission GPS", false);
        }
    }

    // ─── Arrêter le GPS ───────────────────────────────────────────────────

    private void stopTracking() {
        fusedClient.removeLocationUpdates(locationCallback);
        isTracking = false;
        btnStartStop.setText("▶ Démarrer GPS");
        btnStartStop.setBackgroundColor(getColor(R.color.start_color));
        updateStatus("GPS arrêté", false);
    }

    // ─── Mise à jour UI avec nouvelle position ────────────────────────────

    private void updateLocationUI(Location loc) {
        tvLatitude.setText(String.format(Locale.US, "%.6f°", loc.getLatitude()));
        tvLongitude.setText(String.format(Locale.US, "%.6f°", loc.getLongitude()));
        tvAltitude.setText(GpsUtils.formatAltitude(loc.getAltitude()));
        tvAccuracy.setText(GpsUtils.formatAccuracy(loc.getAccuracy()));
        tvSpeed.setText(loc.hasSpeed() ? GpsUtils.formatSpeed(loc.getSpeed()) : "—");
        tvTimestamp.setText(sdf.format(new Date(loc.getTime())));
    }

    // ─── Envoi de la position au serveur PHP via Volley ───────────────────

    private void sendPositionToServer(Location loc) {
        if (!GpsUtils.isNetworkAvailable(this)) return;

        try {
            // Construire le JSON à envoyer
            Position pos = new Position(deviceId,
                loc.getLatitude(), loc.getLongitude(),
                loc.getAltitude(), loc.getAccuracy());
            if (loc.hasSpeed()) pos.setSpeed(loc.getSpeed());

            JSONObject body = pos.toJson();

            // Requête POST Volley
            JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiClient.URL_SAVE_POSITION,
                body,
                // ✅ Succès
                response -> {
                    sentCount++;
                    tvSentCount.setText("Envois : " + sentCount);
                    cardServer.setBackgroundColor(getColor(R.color.success_bg));
                    uiHandler.postDelayed(
                        () -> cardServer.setBackgroundColor(getColor(R.color.card_bg)),
                        800);
                },
                // ❌ Erreur
                error -> {
                    cardServer.setBackgroundColor(getColor(R.color.error_bg));
                    uiHandler.postDelayed(
                        () -> cardServer.setBackgroundColor(getColor(R.color.card_bg)),
                        1500);
                    Snackbar.make(cardGps, "Erreur serveur : " + error.getMessage(),
                        Snackbar.LENGTH_SHORT).show();
                }
            );

            apiClient.addToRequestQueue(request);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ─── Supprimer les positions de ce device ─────────────────────────────

    private void clearDevicePositions() {
        String url = ApiClient.URL_DELETE + "?device_id=" + deviceId;

        JsonObjectRequest req = new JsonObjectRequest(
            Request.Method.DELETE, url, null,
            response -> {
                sentCount = 0;
                tvSentCount.setText("Envois : 0");
                Snackbar.make(cardGps, "Positions supprimées ✓", Snackbar.LENGTH_SHORT).show();
            },
            error -> Snackbar.make(cardGps, "Erreur suppression", Snackbar.LENGTH_SHORT).show()
        );
        apiClient.addToRequestQueue(req);
    }

    // ─── Permissions ──────────────────────────────────────────────────────

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            },
            PERMISSION_REQUEST_CODE
        );
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startTracking();
            } else {
                Snackbar.make(cardGps,
                    "Permission GPS refusée. Activez-la dans Paramètres.",
                    Snackbar.LENGTH_LONG)
                    .setAction("Paramètres", v ->
                        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)))
                    .show();
            }
        }
    }

    private void showEnableGpsDialog() {
        new AlertDialog.Builder(this)
            .setTitle("GPS désactivé")
            .setMessage("Activer le GPS dans les paramètres de localisation ?")
            .setPositiveButton("Paramètres",
                (d, w) -> startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
            .setNegativeButton("Annuler", null)
            .show();
    }

    // ─── Utilitaire UI ────────────────────────────────────────────────────

    private void updateStatus(String message, boolean active) {
        tvStatus.setText(message);
        tvStatus.setTextColor(getColor(active ? R.color.accent : R.color.text_secondary));
    }

    // ─── Cycle de vie ─────────────────────────────────────────────────────

    @Override
    protected void onStop() {
        super.onStop();
        // Annuler les requêtes en cours
        apiClient.cancelAll();
        // Arrêter les mises à jour GPS si l'app passe en arrière-plan
        if (isTracking) {
            fusedClient.removeLocationUpdates(locationCallback);
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        // Reprendre le tracking si on revient sur l'app
        if (isTracking && GpsUtils.hasLocationPermission(this)) {
            try {
                fusedClient.requestLocationUpdates(
                    locationRequest, locationCallback, Looper.getMainLooper());
            } catch (SecurityException e) { /* ignoré */ }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        uiHandler.removeCallbacksAndMessages(null);
    }
}
