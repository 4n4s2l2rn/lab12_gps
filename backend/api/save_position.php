<?php
/**
 * Lab 12 — API : Enregistrer une position GPS
 * Méthode : POST
 * URL     : http://[IP]/lab12/api/save_position.php
 *
 * Body JSON attendu :
 * {
 *   "device_id" : "pixel6_aourik",
 *   "latitude"  : 31.6295,
 *   "longitude" : -7.9811,
 *   "altitude"  : 466.0,     (optionnel)
 *   "accuracy"  : 8.5,       (optionnel)
 *   "speed"     : 0.0        (optionnel)
 * }
 */

// ─── Headers CORS + JSON ─────────────────────────────────────
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

// Répondre au preflight OPTIONS
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

// ─── Vérification méthode ────────────────────────────────────
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(["status" => "error", "message" => "Méthode non autorisée. Utilisez POST."]);
    exit();
}

// ─── Inclure dépendances ─────────────────────────────────────
require_once '../config/Database.php';
require_once '../classes/Position.php';

// ─── Lire le corps JSON ──────────────────────────────────────
$body = file_get_contents("php://input");
$data = json_decode($body);

if ($data === null) {
    http_response_code(400);
    echo json_encode(["status" => "error", "message" => "Corps JSON invalide ou vide."]);
    exit();
}

// ─── Validation des champs obligatoires ──────────────────────
if (empty($data->device_id) || !isset($data->latitude) || !isset($data->longitude)) {
    http_response_code(400);
    echo json_encode([
        "status"  => "error",
        "message" => "Champs manquants : device_id, latitude et longitude sont requis."
    ]);
    exit();
}

// ─── Validation des coordonnées ──────────────────────────────
$lat = (float) $data->latitude;
$lon = (float) $data->longitude;

if ($lat < -90 || $lat > 90) {
    http_response_code(400);
    echo json_encode(["status" => "error", "message" => "Latitude invalide (doit être entre -90 et 90)."]);
    exit();
}
if ($lon < -180 || $lon > 180) {
    http_response_code(400);
    echo json_encode(["status" => "error", "message" => "Longitude invalide (doit être entre -180 et 180)."]);
    exit();
}

// ─── Connexion BDD ────────────────────────────────────────────
$database = new Database();
$db       = $database->getConnection();

if ($db === null) {
    http_response_code(503);
    echo json_encode(["status" => "error", "message" => "Impossible de se connecter à la base de données."]);
    exit();
}

// ─── Hydratation et sauvegarde ───────────────────────────────
$position             = new Position($db);
$position->device_id  = $data->device_id;
$position->latitude   = $lat;
$position->longitude  = $lon;
$position->altitude   = isset($data->altitude)  ? (float) $data->altitude  : 0.0;
$position->accuracy   = isset($data->accuracy)  ? (float) $data->accuracy  : 0.0;
$position->speed      = isset($data->speed)     ? (float) $data->speed     : 0.0;

if ($position->save()) {
    http_response_code(201);
    echo json_encode([
        "status"    => "success",
        "message"   => "Position enregistrée.",
        "id"        => $position->id,
        "device_id" => $position->device_id,
        "latitude"  => $position->latitude,
        "longitude" => $position->longitude,
        "timestamp" => date("Y-m-d H:i:s")
    ]);
} else {
    http_response_code(500);
    echo json_encode(["status" => "error", "message" => "Échec de l'enregistrement en base."]);
}
