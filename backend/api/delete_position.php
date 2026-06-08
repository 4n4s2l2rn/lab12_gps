<?php
/**
 * Lab 12 — API : Supprimer une position
 * Méthode : DELETE
 * URL     : http://[IP]/lab12/api/delete_position.php?id=5
 *           http://[IP]/lab12/api/delete_position.php?device_id=pixel6_aourik  (toutes)
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200); exit();
}

require_once '../config/Database.php';
require_once '../classes/Position.php';

$database = new Database();
$db       = $database->getConnection();

if ($db === null) {
    http_response_code(503);
    echo json_encode(["status" => "error", "message" => "Connexion BDD impossible."]);
    exit();
}

$positionModel = new Position($db);

// ─── Suppression par ID ───────────────────────────────────────
if (isset($_GET['id'])) {
    $id      = (int) $_GET['id'];
    $success = $positionModel->delete($id);
    if ($success) {
        echo json_encode(["status" => "success", "message" => "Position ID {$id} supprimée."]);
    } else {
        http_response_code(404);
        echo json_encode(["status" => "error", "message" => "Position ID {$id} introuvable."]);
    }

// ─── Suppression par device ───────────────────────────────────
} elseif (isset($_GET['device_id'])) {
    $device_id = htmlspecialchars($_GET['device_id']);
    $success   = $positionModel->deleteByDevice($device_id);
    echo json_encode([
        "status"    => "success",
        "message"   => "Toutes les positions du device '{$device_id}' supprimées.",
        "device_id" => $device_id
    ]);

} else {
    http_response_code(400);
    echo json_encode([
        "status"  => "error",
        "message" => "Paramètre requis : ?id=N  ou  ?device_id=XXX"
    ]);
}
