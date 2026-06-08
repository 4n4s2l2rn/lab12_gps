package com.lab12.gps;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.lab12.gps.api.ApiClient;
import com.lab12.gps.models.Position;
import com.lab12.gps.utils.GpsUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Partie 4 — Affichage Google Maps
 *
 * Récupère toutes les positions depuis le serveur PHP et les affiche :
 *  - Marqueurs individuels sur la carte
 *  - Polyline reliant les positions dans l'ordre chronologique
 *  - Marqueur rouge pour la position la plus récente
 *  - Marqueur vert pour la plus ancienne
 *  - Zoom automatique pour afficher toutes les positions
 *  - Filtre par device via ChipGroup
 */
public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    // ─── Vues ─────────────────────────────────────────────────────────────
    private GoogleMap         googleMap;
    private ProgressBar       progressBar;
    private TextView          tvInfo, tvCount;
    private Button            btnRefresh, btnClearMarkers;
    private ChipGroup         chipGroupFilter;
    private View              rootView;

    // ─── Données ──────────────────────────────────────────────────────────
    private final List<Position> positions = new ArrayList<>();
    private final List<Marker>   markers   = new ArrayList<>();
    private Polyline             polyline;
    private ApiClient            apiClient;
    private String               currentFilter = null;  // null = tous les devices

    // ─── Rafraîchissement automatique ─────────────────────────────────────
    private static final long REFRESH_INTERVAL_MS = 10_000;  // 10 secondes
    private final android.os.Handler autoRefreshHandler =
        new android.os.Handler(android.os.Looper.getMainLooper());
    private boolean autoRefreshEnabled = false;

    // ═══════════════════════════════════════════════════════════════════════

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        apiClient = ApiClient.getInstance(this);
        bindViews();
        setupMap();
        setupListeners();
    }

    // ─── Binding ──────────────────────────────────────────────────────────

    private void bindViews() {
        rootView        = findViewById(R.id.rootLayout);
        progressBar     = findViewById(R.id.progressBar);
        tvInfo          = findViewById(R.id.tvInfo);
        tvCount         = findViewById(R.id.tvCount);
        btnRefresh      = findViewById(R.id.btnRefresh);
        btnClearMarkers = findViewById(R.id.btnClearMarkers);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
    }

    // ─── Initialisation de la carte ───────────────────────────────────────

    private void setupMap() {
        SupportMapFragment mapFragment = (SupportMapFragment)
            getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;

        // Style et paramètres de la carte
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(false);

        // Clic sur un marqueur → afficher info dans Snackbar
        googleMap.setOnMarkerClickListener(marker -> {
            String snippet = marker.getSnippet();
            if (snippet != null) {
                Snackbar.make(rootView, snippet, Snackbar.LENGTH_LONG).show();
            }
            return false;  // false = comportement par défaut (InfoWindow)
        });

        // Charger les positions depuis l'API
        loadPositions();
    }

    // ─── Listeners ────────────────────────────────────────────────────────

    private void setupListeners() {
        btnRefresh.setOnClickListener(v -> loadPositions());

        btnClearMarkers.setOnClickListener(v -> {
            clearMapOverlays();
            positions.clear();
            tvCount.setText("0 position(s)");
            tvInfo.setText("Carte vidée");
        });
    }

    // ─── Récupération des positions (GET Volley) ──────────────────────────

    private void loadPositions() {
        if (googleMap == null) return;

        showLoading(true);

        // Construire l'URL avec filtre optionnel
        String url = ApiClient.URL_GET_POSITIONS + "?limit=200";
        if (currentFilter != null && !currentFilter.isEmpty()) {
            url += "&device_id=" + currentFilter;
        }

        JsonObjectRequest req = new JsonObjectRequest(
            url,
            null,
            response -> {
                showLoading(false);
                try {
                    if ("success".equals(response.getString("status"))) {
                        JSONArray data = response.getJSONArray("data");
                        parseAndDisplayPositions(data);
                    } else {
                        showError("Erreur API : " + response.optString("message"));
                    }
                } catch (Exception e) {
                    showError("Erreur parsing JSON : " + e.getMessage());
                }
            },
            error -> {
                showLoading(false);
                showError("Erreur réseau. Vérifiez que le serveur est accessible.\n"
                    + "URL : " + ApiClient.BASE_URL);
            }
        );

        apiClient.addToRequestQueue(req);
    }

    // ─── Parsing JSON → Positions → Marqueurs ─────────────────────────────

    private void parseAndDisplayPositions(JSONArray data) throws Exception {
        positions.clear();

        for (int i = 0; i < data.length(); i++) {
            JSONObject obj = data.getJSONObject(i);
            Position pos   = Position.fromJson(obj);
            if (pos.isValid()) {
                positions.add(pos);
            }
        }

        tvCount.setText(positions.size() + " position(s)");
        tvInfo.setText("Dernière mise à jour : " +
            new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                .format(new java.util.Date()));

        clearMapOverlays();
        displayPositionsOnMap();
        buildDeviceFilters();
    }

    // ─── Affichage sur la carte ───────────────────────────────────────────

    private void displayPositionsOnMap() {
        if (positions.isEmpty()) {
            tvInfo.setText("Aucune position à afficher");
            return;
        }

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        List<LatLng> polylinePoints = new ArrayList<>();

        // Positions sont en ordre DESC depuis l'API (plus récente en premier)
        // On inverse pour la polyline (du plus ancien au plus récent)
        List<Position> ordered = new ArrayList<>(positions);
        java.util.Collections.reverse(ordered);

        for (int i = 0; i < ordered.size(); i++) {
            Position pos     = ordered.get(i);
            LatLng  latLng   = new LatLng(pos.getLatitude(), pos.getLongitude());
            polylinePoints.add(latLng);
            boundsBuilder.include(latLng);

            boolean isFirst  = (i == 0);
            boolean isLast   = (i == ordered.size() - 1);

            // Personnalisation des marqueurs
            MarkerOptions opts = new MarkerOptions()
                .position(latLng)
                .title("Position #" + pos.getId() + " — " + pos.getDeviceId())
                .snippet(String.format("📍 %s\n⏱ %s\n🎯 %s",
                    GpsUtils.formatCoords(pos.getLatitude(), pos.getLongitude()),
                    pos.getTimestamp(),
                    GpsUtils.formatAccuracy(pos.getAccuracy())));

            if (isLast) {
                // Marqueur rouge = position la plus récente
                opts.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
                opts.zIndex(10f);
            } else if (isFirst) {
                // Marqueur vert = position de départ
                opts.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
                opts.zIndex(5f);
            } else {
                // Marqueurs intermédiaires : bleu clair
                opts.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE));
            }

            Marker marker = googleMap.addMarker(opts);
            if (marker != null) markers.add(marker);
        }

        // Tracer la polyline reliant les positions
        if (polylinePoints.size() > 1) {
            PolylineOptions polylineOpts = new PolylineOptions()
                .addAll(polylinePoints)
                .color(Color.parseColor("#1565C0"))
                .width(6f)
                .geodesic(true);
            polyline = googleMap.addPolyline(polylineOpts);
        }

        // Zoom automatique pour englober tous les marqueurs
        LatLngBounds bounds = boundsBuilder.build();
        int padding = 120; // pixels de marge
        try {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
        } catch (Exception e) {
            // Si un seul point, zoom simple
            LatLng first = new LatLng(
                ordered.get(ordered.size()-1).getLatitude(),
                ordered.get(ordered.size()-1).getLongitude());
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(first, 15f));
        }
    }

    // ─── Filtres par device ───────────────────────────────────────────────

    private void buildDeviceFilters() {
        chipGroupFilter.removeAllViews();

        // Chip "Tous"
        Chip chipAll = new Chip(this);
        chipAll.setText("Tous");
        chipAll.setCheckable(true);
        chipAll.setChecked(currentFilter == null);
        chipAll.setOnClickListener(v -> {
            currentFilter = null;
            loadPositions();
        });
        chipGroupFilter.addView(chipAll);

        // Récupérer les devices distincts
        java.util.Set<String> devices = new java.util.LinkedHashSet<>();
        for (Position p : positions) devices.add(p.getDeviceId());

        for (String device : devices) {
            Chip chip = new Chip(this);
            chip.setText(device.length() > 15 ? device.substring(0, 15) + "…" : device);
            chip.setCheckable(true);
            chip.setChecked(device.equals(currentFilter));
            chip.setOnClickListener(v -> {
                currentFilter = device;
                loadPositions();
            });
            chipGroupFilter.addView(chip);
        }
    }

    // ─── Nettoyage de la carte ────────────────────────────────────────────

    private void clearMapOverlays() {
        for (Marker m : markers) m.remove();
        markers.clear();
        if (polyline != null) { polyline.remove(); polyline = null; }
    }

    // ─── Rafraîchissement automatique ─────────────────────────────────────

    private final Runnable autoRefreshRunnable = new Runnable() {
        @Override
        public void run() {
            if (autoRefreshEnabled) {
                loadPositions();
                autoRefreshHandler.postDelayed(this, REFRESH_INTERVAL_MS);
            }
        }
    };

    public void setAutoRefresh(boolean enabled) {
        autoRefreshEnabled = enabled;
        if (enabled) autoRefreshHandler.post(autoRefreshRunnable);
        else         autoRefreshHandler.removeCallbacks(autoRefreshRunnable);
    }

    // ─── Helpers UI ───────────────────────────────────────────────────────

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnRefresh.setEnabled(!show);
    }

    private void showError(String msg) {
        tvInfo.setText("⚠ " + msg);
        Snackbar.make(rootView, msg, Snackbar.LENGTH_LONG).show();
    }

    // ─── Cycle de vie ─────────────────────────────────────────────────────

    @Override
    protected void onStop() {
        super.onStop();
        apiClient.cancelAll();
        setAutoRefresh(false);
    }
}
