<?php
/**
 * Lab 12 — Localisation GPS
 * Partie 2 : Backend PHP
 *
 * Database.php — Connexion PDO à MySQL (Singleton)
 *
 * ⚠️ Modifier les constantes ci-dessous selon votre configuration XAMPP/WAMP
 */
class Database {

    // ─── Configuration ────────────────────────────────────────────────────
    private $host     = "localhost";
    private $db_name  = "gps_db";
    private $username = "root";
    private $password = "";          // Laisser vide pour XAMPP par défaut
    private $charset  = "utf8mb4";

    private $conn = null;

    // ─── Connexion PDO ────────────────────────────────────────────────────

    /**
     * Retourne la connexion PDO (crée si nécessaire).
     * @return PDO|null
     */
    public function getConnection(): ?PDO {
        if ($this->conn !== null) {
            return $this->conn;
        }

        $dsn = "mysql:host={$this->host};dbname={$this->db_name};charset={$this->charset}";

        $options = [
            PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES   => false,
        ];

        try {
            $this->conn = new PDO($dsn, $this->username, $this->password, $options);
        } catch (PDOException $e) {
            // En production, ne pas exposer le message d'erreur complet
            error_log("Erreur connexion BDD : " . $e->getMessage());
            $this->conn = null;
        }

        return $this->conn;
    }
}
