<?php
/**
 * Lab 12 — API : Récupérer les positions GPS
 * Méthode : GET
 * URL     : http://[IP]/lab12/api/get_positions.php
 *           http://[IP]/lab12/api/get_positions.php?device_id=pixel6_aourik
 *           http://[IP]/lab12/api/get_positions.php?device_id=X&limit=50
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, OPTIONS");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200); exit();
}

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);
    echo json_encode(["status" => "error", "message" => "Méthode non autorisée."]);
    exit();
}

require_once '../config/Database.php';
require_once '../classes/Position.php';

// ─── Paramètres de requête ────────────────────────────────────
$device_id = isset($_GET['device_id']) ? htmlspecialchars($_GET['device_id']) : null;
$limit     = isset($_GET['limit'])     ? min((int) $_GET['limit'], 500)       : 100;

// ─── Connexion ────────────────────────────────────────────────
$database = new Database();
$db       = $database->getConnection();

if ($db === null) {
    http_response_code(503);
    echo json_encode(["status" => "error", "message" => "Connexion BDD impossible."]);
    exit();
}

// ─── Récupération ─────────────────────────────────────────────
$position  = new Position($db);
$positions = $position->getAll($device_id, $limit);

// ─── Réponse ──────────────────────────────────────────────────
http_response_code(200);
echo json_encode([
    "status"    => "success",
    "count"     => count($positions),
    "device_id" => $device_id,
    "limit"     => $limit,
    "data"      => $positions
], JSON_UNESCAPED_UNICODE | JSON_PRETTY_PRINT);
