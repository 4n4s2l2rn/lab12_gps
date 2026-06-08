<?php
/**
 * Lab 12 — Localisation GPS
 * Partie 2 : Backend PHP — Classe métier Position
 *
 * Encapsule toutes les opérations CRUD sur la table `positions`.
 */
class Position {

    private PDO $conn;
    private string $table = "positions";

    // ─── Propriétés ───────────────────────────────────────────────────────
    public ?int    $id        = null;
    public string  $device_id = '';
    public float   $latitude  = 0.0;
    public float   $longitude = 0.0;
    public float   $altitude  = 0.0;
    public float   $accuracy  = 0.0;
    public float   $speed     = 0.0;
    public ?string $timestamp = null;

    public function __construct(PDO $db) {
        $this->conn = $db;
    }

    // ─── CREATE ───────────────────────────────────────────────────────────

    /**
     * Enregistre une nouvelle position GPS.
     * @return bool true si succès
     */
    public function save(): bool {
        $sql = "INSERT INTO {$this->table}
                    (device_id, latitude, longitude, altitude, accuracy, speed)
                VALUES
                    (:device_id, :latitude, :longitude, :altitude, :accuracy, :speed)";

        $stmt = $this->conn->prepare($sql);

        // Nettoyage des entrées
        $this->device_id = htmlspecialchars(strip_tags($this->device_id));

        $stmt->bindParam(':device_id', $this->device_id);
        $stmt->bindParam(':latitude',  $this->latitude);
        $stmt->bindParam(':longitude', $this->longitude);
        $stmt->bindParam(':altitude',  $this->altitude);
        $stmt->bindParam(':accuracy',  $this->accuracy);
        $stmt->bindParam(':speed',     $this->speed);

        if ($stmt->execute()) {
            $this->id = (int) $this->conn->lastInsertId();
            return true;
        }
        return false;
    }

    // ─── READ ALL ─────────────────────────────────────────────────────────

    /**
     * Retourne toutes les positions (ou d'un device en particulier).
     * @param string|null $device_id  Filtrer par device (null = tous)
     * @param int         $limit      Nombre max de résultats
     * @return array
     */
    public function getAll(?string $device_id = null, int $limit = 100): array {
        if ($device_id !== null) {
            $sql = "SELECT * FROM {$this->table}
                    WHERE device_id = :device_id
                    ORDER BY timestamp DESC
                    LIMIT :lim";
            $stmt = $this->conn->prepare($sql);
            $stmt->bindParam(':device_id', $device_id);
            $stmt->bindParam(':lim', $limit, PDO::PARAM_INT);
        } else {
            $sql = "SELECT * FROM {$this->table}
                    ORDER BY timestamp DESC
                    LIMIT :lim";
            $stmt = $this->conn->prepare($sql);
            $stmt->bindParam(':lim', $limit, PDO::PARAM_INT);
        }

        $stmt->execute();
        return $stmt->fetchAll();
    }

    // ─── READ LATEST ──────────────────────────────────────────────────────

    /**
     * Retourne la dernière position d'un device.
     * @param string $device_id
     * @return array|null
     */
    public function getLatest(string $device_id): ?array {
        $sql = "SELECT * FROM {$this->table}
                WHERE device_id = :device_id
                ORDER BY timestamp DESC
                LIMIT 1";

        $stmt = $this->conn->prepare($sql);
        $stmt->bindParam(':device_id', $device_id);
        $stmt->execute();

        $row = $stmt->fetch();
        return $row ?: null;
    }

    // ─── READ BY ID ───────────────────────────────────────────────────────

    public function getById(int $id): ?array {
        $sql  = "SELECT * FROM {$this->table} WHERE id = :id LIMIT 1";
        $stmt = $this->conn->prepare($sql);
        $stmt->bindParam(':id', $id, PDO::PARAM_INT);
        $stmt->execute();
        $row = $stmt->fetch();
        return $row ?: null;
    }

    // ─── DELETE ───────────────────────────────────────────────────────────

    /**
     * Supprime une position par son ID.
     */
    public function delete(int $id): bool {
        $sql  = "DELETE FROM {$this->table} WHERE id = :id";
        $stmt = $this->conn->prepare($sql);
        $stmt->bindParam(':id', $id, PDO::PARAM_INT);
        return $stmt->execute();
    }

    /**
     * Supprime toutes les positions d'un device.
     */
    public function deleteByDevice(string $device_id): bool {
        $sql  = "DELETE FROM {$this->table} WHERE device_id = :device_id";
        $stmt = $this->conn->prepare($sql);
        $stmt->bindParam(':device_id', $device_id);
        return $stmt->execute();
    }

    // ─── STATS ────────────────────────────────────────────────────────────

    /**
     * Retourne la liste des devices distincts.
     */
    public function getDevices(): array {
        $sql  = "SELECT device_id, COUNT(*) as nb, MAX(timestamp) as last_seen
                 FROM {$this->table}
                 GROUP BY device_id
                 ORDER BY last_seen DESC";
        $stmt = $this->conn->prepare($sql);
        $stmt->execute();
        return $stmt->fetchAll();
    }
}
