# Rapport — Lab 12 : Localisation GPS temps réel via Google Maps

**Étudiant :** ___________________________
**Date :** ___________________________
**Cours :** Programmation Mobile — Android avec Java
**Plateforme :** MLIAEdu

---

## 1. Environnement de développement

| Critère | Valeur |
|---|---|
| Android Studio version | |
| XAMPP / WAMP version | |
| PHP version | |
| MySQL version | |
| IP serveur utilisée | 192.168. ___ . ___ |
| Appareil de test | ☐ Émulateur API ___  ☐ Appareil physique (modèle : ___) |
| Réseau | ☐ Wi-Fi domicile  ☐ Hotspot mobile  ☐ Réseau école |

---

## 2. Partie 1 — Base de données MySQL

- Script SQL exécuté sans erreur ? ☐ Oui ☐ Non
- Nom de la base : `gps_db`
- Tables créées :

| Table | Colonnes principales | Clé primaire |
|---|---|---|
| `positions` | device_id, latitude, longitude, altitude, accuracy, timestamp | id (AUTO_INCREMENT) |

**Capture phpMyAdmin (structure de la table) :** *[insérer ici]*

---

## 3. Partie 2 — Backend PHP

### Test des endpoints (cocher si fonctionnel)

| Endpoint | URL testée | Résultat |
|---|---|---|
| GET all positions | `http://[IP]/lab12/api/get_positions.php` | ☐ OK ☐ Erreur |
| GET by device | `?device_id=test_device_01` | ☐ OK ☐ Erreur |
| GET latest | `get_latest.php?device_id=test_device_01` | ☐ OK ☐ Erreur |
| POST save | Body JSON via Postman/curl | ☐ OK ☐ Erreur |
| DELETE | `?id=1` | ☐ OK ☐ Erreur |

**Réponse JSON obtenue pour GET all :**
```json
[Coller la réponse ici]
```

**Problèmes rencontrés et solutions :**
```
[Réponse ici]
```

---

## 4. Partie 3 — Android GPS + Volley

**Q1 : Quelle est la différence entre `ACCESS_FINE_LOCATION` et `ACCESS_COARSE_LOCATION` ?**
```
[Réponse ici]
```

**Q2 : Pourquoi utilise-t-on `FusedLocationProviderClient` plutôt que `LocationManager` directement ?**
```
[Réponse ici]
```

**Q3 : Que signifie `SENSOR_DELAY_HIGH_ACCURACY` dans LocationRequest ?**
```
[Réponse ici]
```

**Q4 : À quelle fréquence les positions sont-elles envoyées ? Pourquoi cette valeur ?**
- Intervalle configuré : ______ ms
- Raison du choix :
```
[Réponse ici]
```

**Capture écran — MainActivity avec coordonnées en cours :** *[insérer ici]*

---

## 5. Partie 4 — Google Maps

**Clé API configurée ?** ☐ Oui ☐ Non (utilisation de l'émulateur sans clé)

**Q5 : Quelle est la différence entre `MAP_TYPE_NORMAL`, `SATELLITE` et `HYBRID` ?**
```
[Réponse ici]
```

**Q6 : Comment avez-vous centré automatiquement la carte sur toutes les positions ?**
```
[Réponse ici — mentionner LatLngBounds]
```

**Q7 : Pourquoi le marqueur rouge est-il différent des autres ?**
```
[Réponse ici]
```

**Nombre de positions affichées lors du test :** ______
**Capture écran — MapsActivity avec marqueurs :** *[insérer ici]*

---

## 6. Réseau local — HTTP

**Problème HTTP cleartext rencontré ?** ☐ Oui, résolu via `network_security_config.xml` ☐ Non

**IP du serveur XAMPP utilisée :** `192.168. ___ . ___`

**Comment avez-vous trouvé l'IP de votre PC ?**
```
[Réponse ici]
```

---

## 7. Cycle de vie Android

**Q8 : Que se passe-t-il si on ne stoppe pas les mises à jour GPS dans `onStop()` ?**
```
[Réponse ici]
```

**Q9 : Pourquoi annule-t-on les requêtes Volley dans `onStop()` ?**
```
[Réponse ici]
```

---

## 8. Difficultés rencontrées

| Difficulté | Solution |
|---|---|
| | |
| | |

---

## 9. Conclusion

```
[Bilan personnel — 5 à 10 lignes]
```

---

*MLIAEdu — Lab 12 — Rapport à déposer sur la plateforme*
