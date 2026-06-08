package com.lab12.gps.api;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

/**
 * Lab 12 — Partie 3 : Client API avec Volley
 *
 * Singleton qui centralise la RequestQueue Volley.
 * Utilisation :
 *   ApiClient.getInstance(context).addToRequestQueue(myRequest);
 *
 * ─── Configuration serveur ──────────────────────────────────
 * Modifier SERVER_IP avec l'adresse IP locale de votre PC XAMPP.
 * Pour trouver votre IP : cmd → ipconfig (Windows) / ifconfig (Linux/Mac)
 */
public class ApiClient {

    // ────────────────────────────────────────────────────────────────────
    // ⚠️ MODIFIER ICI : IP de votre PC serveur XAMPP sur le réseau local
    // ────────────────────────────────────────────────────────────────────
    private static final String SERVER_IP   = "192.168.1.100";   // ← Changer
    private static final String SERVER_PORT = "80";               // 80 pour XAMPP standard
    private static final String BASE_PATH   = "/lab12/api";

    public static final String BASE_URL =
        "http://" + SERVER_IP + ":" + SERVER_PORT + BASE_PATH;

    // ─── URLs des endpoints ───────────────────────────────────────────────
    public static final String URL_SAVE_POSITION  = BASE_URL + "/save_position.php";
    public static final String URL_GET_POSITIONS  = BASE_URL + "/get_positions.php";
    public static final String URL_GET_LATEST     = BASE_URL + "/get_latest.php";
    public static final String URL_DELETE         = BASE_URL + "/delete_position.php";

    // ─── Tag pour annuler les requêtes ────────────────────────────────────
    public static final String TAG = "VolleyTag";

    // ─── Singleton ────────────────────────────────────────────────────────
    private static ApiClient instance;
    private RequestQueue requestQueue;
    private final Context ctx;

    private ApiClient(Context context) {
        // Utiliser le contexte applicatif pour éviter les fuites mémoire
        ctx = context.getApplicationContext();
        requestQueue = getRequestQueue();
    }

    public static synchronized ApiClient getInstance(Context context) {
        if (instance == null) {
            instance = new ApiClient(context);
        }
        return instance;
    }

    public RequestQueue getRequestQueue() {
        if (requestQueue == null) {
            requestQueue = Volley.newRequestQueue(ctx);
        }
        return requestQueue;
    }

    /**
     * Ajoute une requête à la queue avec le tag par défaut.
     */
    public <T> void addToRequestQueue(Request<T> req) {
        req.setTag(TAG);
        getRequestQueue().add(req);
    }

    /**
     * Annule toutes les requêtes portant le tag par défaut.
     * Appeler dans onStop() / onDestroy() de l'Activity.
     */
    public void cancelAll() {
        getRequestQueue().cancelAll(TAG);
    }
}
