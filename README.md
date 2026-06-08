# Lab 12 — Localisation temps réel via GPS et Google Maps
**Cours : Programmation Mobile — Android avec Java**
**Plateforme : MLIAEdu**

---

## 📋 Vue d'ensemble

Application **full-stack** qui :
1. Récupère la position GPS de l'appareil Android en temps réel
2. Envoie les coordonnées à un **serveur PHP/MySQL** via l'API REST (Volley)
3. Affiche toutes les positions enregistrées sur **Google Maps** avec des marqueurs

---

## 🏗️ Architecture globale

```
┌─────────────────┐     HTTP/JSON      ┌──────────────────────┐
│  Android App    │ ──────────────────▶│  PHP Backend (XAMPP) │
│  GPS + Volley   │ ◀────────────────── │  REST API            │
│  Google Maps    │                    └──────────┬───────────┘
└─────────────────┘                               │ SQL
                                       ┌──────────▼───────────┐
                                       │  MySQL Database      │
                                       │  gps_db / positions  │
                                       └──────────────────────┘
```

---

## 📁 Structure du projet

```
Lab12_GPS_GoogleMaps/
├── README.md
├── backend/
│   ├── config/
│   │   └── Database.php          ← Connexion PDO MySQL
│   ├── classes/
│   │   ├── Position.php          ← Modèle + CRUD positions
│   │   └── User.php              ← Modèle utilisateur (optionnel)
│   ├── api/
│   │   ├── save_position.php     ← POST : enregistrer une position
│   │   ├── get_positions.php     ← GET  : toutes les positions
│   │   ├── get_latest.php        ← GET  : dernière position
│   │   └── delete_position.php   ← DELETE : supprimer
│   ├── sql/
│   │   └── gps_db.sql            ← Script de création BDD
│   └── index.php                 ← Page d'accueil API
├── android/
│   └── app/src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/lab12/gps/
│       │   ├── MainActivity.java       ← GPS + envoi Volley
│       │   ├── MapsActivity.java       ← Google Maps + marqueurs
│       │   ├── models/
│       │   │   └── Position.java       ← POJO position
│       │   ├── api/
│       │   │   └── ApiClient.java      ← Singleton Volley
│       │   └── utils/
│       │       └── GpsUtils.java       ← Utilitaires GPS
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml
│           │   └── activity_maps.xml
│           ├── values/
│           │   ├── strings.xml
│           │   ├── colors.xml
│           │   └── google_maps_api.xml ← Clé API Maps ⚠️
│           └── xml/
│               └── network_security_config.xml  ← HTTP local autorisé
└── docs/
    └── rapport_lab12.md
```

---

## ⚙️ Prérequis

### Serveur
- XAMPP / WAMP / LAMP installé
- PHP ≥ 7.4, MySQL ≥ 5.7
- Module `pdo_mysql` activé dans `php.ini`

### Android
- Android Studio Hedgehog+
- SDK Android min : **API 23 (Android 6.0)**
- SDK cible : **API 34**
- Java 8+
- **GPS activé** sur le téléphone / émulateur
- Téléphone et PC sur le **même réseau Wi-Fi ou hotspot**

### Google Maps
- Compte Google Cloud Platform
- API **Maps SDK for Android** activée
- Clé API générée et placée dans `google_maps_api.xml`

---

## 🚀 Installation pas à pas

### Étape 1 — Base de données MySQL

```sql
-- Dans phpMyAdmin ou MySQL CLI :
SOURCE backend/sql/gps_db.sql;
```

Ou manuellement :
```sql
CREATE DATABASE gps_db CHARACTER SET utf8mb4;
USE gps_db;
CREATE TABLE positions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(100) NOT NULL,
    latitude  DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    altitude  DOUBLE DEFAULT 0,
    accuracy  FLOAT  DEFAULT 0,
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

### Étape 2 — Backend PHP

1. Copier le dossier `backend/` dans `htdocs/lab12/` (XAMPP)
2. Modifier `backend/config/Database.php` si besoin :
   ```php
   private $host     = "localhost";
   private $db_name  = "gps_db";
   private $username = "root";
   private $password = "";      // Mot de passe XAMPP
   ```
3. Tester : `http://localhost/lab12/api/get_positions.php`

### Étape 3 — Android

1. Ouvrir le projet dans Android Studio
2. Dans `res/values/google_maps_api.xml` :
   ```xml
   <string name="google_maps_key">VOTRE_CLE_API_ICI</string>
   ```
3. Dans `MainActivity.java`, mettre l'IP de votre PC :
   ```java
   private static final String SERVER_IP = "192.168.X.X"; // IP Wi-Fi du PC
   ```
4. Synchroniser Gradle et lancer l'app

---

## 🔌 Endpoints API

| Méthode | URL | Description | Body |
|---|---|---|---|
| `GET` | `/api/get_positions.php` | Toutes les positions | — |
| `GET` | `/api/get_positions.php?device_id=X` | Positions d'un device | — |
| `GET` | `/api/get_latest.php?device_id=X` | Dernière position | — |
| `POST` | `/api/save_position.php` | Enregistrer position | JSON |
| `DELETE` | `/api/delete_position.php?id=X` | Supprimer | — |

### Exemple POST (save_position)
```json
{
  "device_id": "pixel6_aourik",
  "latitude": 31.6295,
  "longitude": -7.9811,
  "altitude": 480.5,
  "accuracy": 8.0
}
```

### Exemple réponse GET
```json
{
  "status": "success",
  "count": 3,
  "data": [
    {
      "id": "1",
      "device_id": "pixel6_aourik",
      "latitude": "31.6295",
      "longitude": "-7.9811",
      "altitude": "480.5",
      "accuracy": "8.0",
      "timestamp": "2026-06-08 10:30:00"
    }
  ]
}
```

---

## 📱 Fonctionnalités Android

| Fonctionnalité | Implémentation |
|---|---|
| Récupération GPS | `FusedLocationProviderClient` (Google Play Services) |
| Requêtes HTTP | `Volley` (RequestQueue singleton) |
| Affichage carte | `Google Maps SDK` + `GoogleMap.addMarker()` |
| Permission runtime | `ActivityCompat.requestPermissions()` |
| Mises à jour continues | `LocationRequest` avec intervalle configurable |
| Indicateur réseau | `Snackbar` + état de connexion |

---

## 🗺️ Google Maps — Clé API

1. Aller sur [console.cloud.google.com](https://console.cloud.google.com)
2. Créer un projet → Activer **Maps SDK for Android**
3. Créer une clé API → Restreindre au package `com.lab12.gps`
4. Coller dans `google_maps_api.xml` :
```xml
<string name="google_maps_key" templateMergeStrategy="preserve"
    translatable="false">AIzaSy...VOTRE_CLE</string>
```

---

## ⚠️ Réseau local — HTTP non HTTPS

Android bloque le HTTP en clair depuis API 28.
Le fichier `network_security_config.xml` est configuré pour autoriser votre IP locale.
**Modifier l'IP dans le fichier si nécessaire.**

---

## 📊 Barème de validation

| Critère | Points |
|---|---|
| BDD MySQL créée et fonctionnelle | 10 |
| API PHP — save_position OK | 15 |
| API PHP — get_positions OK | 10 |
| Android — permission GPS runtime | 10 |
| Android — FusedLocationProvider | 15 |
| Android — envoi Volley au serveur | 15 |
| Google Maps — marqueurs affichés | 15 |
| Gestion erreurs réseau / GPS | 10 |
| **Total** | **100** |

---

## 📝 Rapport

Voir `docs/rapport_lab12.md` pour le template à compléter.

---

*MLIAEdu — Programmation Mobile Android avec Java — Lab 12*
