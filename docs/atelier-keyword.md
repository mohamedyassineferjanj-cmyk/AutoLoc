# Atelier Keyword — méthodes dérivées Spring Data JPA

Contraintes respectées : aucune `@Query`, aucun SQL natif. Toutes les requêtes sont
générées par Spring Data à partir du **nom** de la méthode. Types de retour : `List<…>`
(une recherche peut renvoyer 0, 1 ou plusieurs résultats, donc ni `Optional` ni objet seul).

## 1. Analyse des 18 scénarios

| N° | Entité | Attribut(s) | Keyword(s) | Méthode du Repository | Endpoint |
|---|---|---|---|---|---|
| 1 | Vehicule | marque | *(égalité)* | `findByMarque(String)` | `GET /api/vehicules/recherche/marque?marque=` |
| 2 | Vehicule | categorie | *(égalité)* | `findByCategorie(CategorieVehicule)` | `GET /api/vehicules/recherche/categorie?categorie=` |
| 3 | Vehicule | statut | *(égalité)* | `findByStatut(StatutVehicule)` appelée avec `DISPONIBLE` | `GET /api/vehicules/recherche/disponibles` |
| 4 | Agence | ville | *(égalité)* | `findByVille(String)` | `GET /api/agences/recherche/ville?ville=` |
| 5 | Vehicule | marque | `Containing`, `IgnoreCase` | `findByMarqueContainingIgnoreCase(String)` | `GET /api/vehicules/recherche/marque-contient?fragment=` |
| 6 | Vehicule | modele | `StartingWith` | `findByModeleStartingWith(String)` | `GET /api/vehicules/recherche/modele-commence?prefixe=` |
| 7 | Agence | nom | `EndingWith` | `findByNomEndingWith(String)` | `GET /api/agences/recherche/nom-termine?suffixe=` |
| 8 | Vehicule | tarifJournalier | `GreaterThan` | `findByTarifJournalierGreaterThan(BigDecimal)` | `GET /api/vehicules/recherche/tarif-superieur?tarif=100` |
| 9 | Vehicule | tarifJournalier | `LessThan` | `findByTarifJournalierLessThan(BigDecimal)` | `GET /api/vehicules/recherche/tarif-inferieur?tarif=50` |
| 10 | Vehicule | tarifJournalier | `GreaterThanEqual` | `findByTarifJournalierGreaterThanEqual(BigDecimal)` | `GET /api/vehicules/recherche/tarif-min?tarif=80` |
| 11 | Vehicule | marque, statut | `And` | `findByMarqueAndStatut(String, StatutVehicule)` | `GET /api/vehicules/recherche/disponibles-marque?marque=` |
| 12 | Vehicule | categorie | `Or` | `findByCategorieOrCategorie(CategorieVehicule, CategorieVehicule)` | `GET /api/vehicules/recherche/categorie-ou?categorie1=SUV&categorie2=BERLINE` |
| 13 | Vehicule | marque, tarifJournalier | `And`, `LessThan` | `findByMarqueAndTarifJournalierLessThan(String, BigDecimal)` | `GET /api/vehicules/recherche/marque-tarif-inferieur?marque=&tarif=100` |
| 14 | Reservation | dateDebut | `After` | `findByDateDebutAfter(LocalDate)` | `GET /api/reservations/recherche/debut-apres?date=` |
| 15 | Reservation | dateFin | `Before` | `findByDateFinBefore(LocalDate)` | `GET /api/reservations/recherche/fin-avant?date=` |
| 16 | Maintenance | dateFin | `Between` | `findByDateFinBetween(LocalDate, LocalDate)` | `GET /api/maintenances/recherche/date-fin-entre?debut=&fin=` |
| 17 | Vehicule | statut, tarifJournalier | `OrderBy…Asc` | `findByStatutOrderByTarifJournalierAsc(StatutVehicule)` | `GET /api/vehicules/recherche/disponibles-tarif-croissant` |
| 18 | Vehicule | tarifJournalier | `OrderBy…Desc` | `findAllByOrderByTarifJournalierDesc()` | `GET /api/vehicules/recherche/tarif-decroissant` |

Remarques :
- **Scénario 3, 11 et 17** : le statut `DISPONIBLE` est fixé dans le **Service**, la méthode du
  Repository reste générale (`findByStatut`) et réutilisable pour `LOUE` ou `MAINTENANCE`.
- **Scénario 5** : `IgnoreCase` en plus de `Containing`, pour que « cit » trouve « Citroen ».
- **Scénario 12** : `findByCategorieIn(List<CategorieVehicule>)` donnerait le même résultat ;
  `Or` est utilisé parce que le scénario le formule ainsi.
- **Scénario 16** : `Between` inclut les deux bornes. Si la date de début est après la date de fin,
  le Service renvoie **400** au lieu d'une liste vide trompeuse.
- **Scénario 18** : `findAllBy` + `OrderBy` sans condition = tous les véhicules triés.
- **Scénarios 14-15** : les réservations sont renvoyées en `ReservationResponseDto` (activité DTO).

## 2. Données de test

En plus des véhicules déjà en base (C3 85 DT, 508 140 DT…), ajoute via `POST /api/vehicules`
deux véhicules qui rendent les tests parlants :

```json
{ "immatriculation": "230 TU 5005", "marque": "Fiat", "modele": "Panda", "categorie": "CITADINE", "tarifJournalier": 45.00, "statut": "DISPONIBLE" }
```
```json
{ "immatriculation": "235 TU 6006", "marque": "Citroen", "modele": "C5 Aircross", "categorie": "SUV", "tarifJournalier": 120.00, "statut": "LOUE" }
```

Et deux maintenances via `POST /api/maintenances` :
```json
{ "dateDebut": "2026-10-20", "dateFin": "2026-10-22", "description": "Vidange" }
```
```json
{ "dateDebut": "2026-11-10", "dateFin": "2026-11-15", "description": "Freins" }
```

Agences : s'il n'y en a pas, crée « AutoLoc Tunis » (ville Tunis), « AutoLoc Sfax » (ville Sfax).

## 3. Tests Swagger (résultats attendus avec les données ci-dessus)

| N° | Paramètres | Attendu |
|---|---|---|
| 1 | marque = `Citroen` | C3 et C5 Aircross |
| 2 | categorie = `SUV` | C5 Aircross (+ Sportage si présent) |
| 3 | — | tous sauf la C5 Aircross (LOUE) |
| 4 | ville = `Tunis` | AutoLoc Tunis |
| 5 | fragment = `eug` | Peugeot 508 |
| 6 | prefixe = `C` | C3 et C5 Aircross |
| 7 | suffixe = `Sfax` | AutoLoc Sfax |
| 8 | tarif = `100` | 508 (140), C5 Aircross (120) — pas un véhicule à 100 pile |
| 9 | tarif = `50` | Panda (45) |
| 10 | tarif = `80` | tous sauf la Panda (45) |
| 11 | marque = `Citroen` | C3 seulement (la C5 est LOUE) |
| 12 | SUV / BERLINE | 508, C5 Aircross (+ Sportage) |
| 13 | marque = `Citroen`, tarif = `100` | C3 seulement (C5 à 120) |
| 14 | date = `2026-12-05` | réservation du 10/12 |
| 15 | date = `2026-12-08` | réservation qui finit le 05/12 |
| 16 | debut = `2026-10-01`, fin = `2026-10-31` | maintenance « Vidange » |
| 16 bis | debut = `2026-12-01`, fin = `2026-10-01` | **400** (bornes inversées) |
| 17 | — | disponibles, du moins cher au plus cher : Panda 45, C3 85, … |
| 18 | — | tous, du plus cher au moins cher |
