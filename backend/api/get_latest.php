<?php
/**
 * Lab 12 — API : Dernière position d'un device
 * Méthode : GET
 * URL     : http://[IP]/lab12/api/get_latest.php?device_id=pixel6_aourik
 *
 * Utilisé pour le tracking en temps réel :
 * Android interroge cet endpoint toutes les N secondes
 * pour afficher la position la plus récente sur la carte.
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, OPTIONS");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200); exit();
}

require_once '../config/Database.php';
require_once '../classes/Position.php';

// ─── Paramètre obligatoire ────────────────────────────────────
if (empty($_GET['device_id'])) {
    http_response_code(400);
    echo json_encode([
        "status"  => "error",
        "message" => "Paramètre device_id requis. Ex: ?device_id=pixel6_aourik"
    ]);
    exit();
}

$device_id = htmlspecialchars($_GET['device_id']);

// ─── Connexion ────────────────────────────────────────────────
$database = new Database();
$db       = $database->getConnection();

if ($db === null) {
    http_response_code(503);
    echo json_encode(["status" => "error", "message" => "Connexion BDD impossible."]);
    exit();
}

// ─── Récupération ─────────────────────────────────────────────
$positionModel = new Position($db);
$latest        = $positionModel->getLatest($device_id);

if ($latest === null) {
    http_response_code(404);
    echo json_encode([
        "status"    => "error",
        "message"   => "Aucune position trouvée pour le device : {$device_id}",
        "device_id" => $device_id
    ]);
    exit();
}

http_response_code(200);
echo json_encode([
    "status"    => "success",
    "device_id" => $device_id,
    "data"      => $latest
], JSON_UNESCAPED_UNICODE | JSON_PRETTY_PRINT);
