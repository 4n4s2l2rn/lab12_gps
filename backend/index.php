<?php
/**
 * Lab 12 — Page d'accueil de l'API
 * http://[IP]/lab12/
 */
header("Content-Type: application/json; charset=UTF-8");

echo json_encode([
    "api"     => "Lab 12 — GPS Tracker API",
    "version" => "1.0",
    "cours"   => "Programmation Mobile Android avec Java — MLIAEdu",
    "endpoints" => [
        ["method" => "GET",    "url" => "/api/get_positions.php",               "description" => "Toutes les positions"],
        ["method" => "GET",    "url" => "/api/get_positions.php?device_id=X",   "description" => "Positions d'un device"],
        ["method" => "GET",    "url" => "/api/get_latest.php?device_id=X",      "description" => "Dernière position"],
        ["method" => "POST",   "url" => "/api/save_position.php",               "description" => "Enregistrer une position"],
        ["method" => "DELETE", "url" => "/api/delete_position.php?id=N",        "description" => "Supprimer par ID"],
        ["method" => "DELETE", "url" => "/api/delete_position.php?device_id=X", "description" => "Supprimer par device"],
    ],
    "status" => "running"
], JSON_UNESCAPED_UNICODE | JSON_PRETTY_PRINT);
