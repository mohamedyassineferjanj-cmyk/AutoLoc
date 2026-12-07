# Atelier JPQL — requêtes @Query

Différence avec l'atelier Keyword : ici la requête est **écrite** dans `@Query`, en JPQL.
JPQL interroge les **entités** et leurs **attributs Java** (`v.agence.idAgence`),
pas les tables et colonnes SQL (`vehicule.agence_id`).

| N° | Besoin | Repository | Requête JPQL | Endpoint |
|---|---|---|---|---|
| 1 | Véhicules d'une agence | `IVehiculeRepository.getVehiculesByAgence(Long)` | `SELECT v FROM Vehicule v WHERE v.agence.idAgence = :idAgence` | `GET /api/vehicules/jpql/agence/{idAgence}` |
| 2 | Réservations d'un client | `IReservationRepository.getReservationsByClient(Long)` | `SELECT r FROM Reservation r JOIN FETCH r.client c LEFT JOIN FETCH r.vehicule WHERE c.idClient = :idClient` | `GET /api/reservations/jpql/client/{idClient}` |
| 3 | Nombre de véhicules par agence | `IAgenceRepository.countVehiculesByAgence()` | `SELECT a.idAgence, a.nom, COUNT(v) FROM Agence a LEFT JOIN a.vehicules v GROUP BY a.idAgence, a.nom` | `GET /api/agences/jpql/nb-vehicules` |
| 4 | Nombre de réservations par client | `IClientRepository.countReservationsByClient()` | `SELECT c.idClient, c.nom, c.prenom, COUNT(r) FROM Client c LEFT JOIN c.reservations r GROUP BY c.idClient, c.nom, c.prenom` | `GET /api/clients/jpql/nb-reservations` |

## Points à savoir expliquer

- **`:idAgence` + `@Param("idAgence")`** : paramètre nommé ; la valeur est liée par Spring, jamais
  collée dans la chaîne (pas d'injection SQL).
- **`JOIN FETCH` (requête 2)** : charge le client et le véhicule de chaque réservation **dans la même
  requête**. Sans lui : 1 requête pour les réservations + 1 par réservation pour son client (problème N+1).
- **`LEFT JOIN` (requêtes 3 et 4)** : une agence sans véhicule (ou un client sans réservation) apparaît
  avec **0**. Avec un `JOIN` simple, elle disparaîtrait du résultat.
- **`COUNT` + `GROUP BY`** : un comptage par groupe ; tout attribut du `SELECT` qui n'est pas compté
  doit être dans le `GROUP BY`.
- **`List<Object[]>`** : chaque ligne est un tableau `[id, nom, …, nombre]`. En JSON, Swagger affiche
  donc des tableaux : `[[1, "AutoLoc Tunis", 2], [2, "AutoLoc Sfax", 1]]`.
  (Une amélioration possible serait un DTO à la place d'`Object[]`, mais l'énoncé impose `Object[]`.)
- **Requête 2 vs activité DTO** : `GET /api/reservations/client/{idClient}` utilise la méthode **dérivée**
  `findByClient_IdClient` ; `GET /api/reservations/jpql/client/{idClient}` utilise la requête **JPQL**.
  Même résultat, deux techniques.
- Agence ou client inexistant (requêtes 1 et 2) → **404**, plutôt qu'une liste vide trompeuse.

## Tests Swagger

| N° | Appel | Attendu |
|---|---|---|
| 1 | `GET /api/vehicules/jpql/agence/1` | les véhicules rattachés à l'agence 1 |
| 1 bis | `GET /api/vehicules/jpql/agence/999` | **404** « Agence introuvable » |
| 2 | `GET /api/reservations/jpql/client/1` | les réservations de Leila, avec `nomClient`, `marqueVehicule`… |
| 3 | `GET /api/agences/jpql/nb-vehicules` | une ligne par agence, **y compris celles à 0** |
| 4 | `GET /api/clients/jpql/nb-reservations` | `[1, "Mansour", "Leila", 2]`, `[2, "Jebali", "Omar", 0]` |

Si les véhicules n'ont pas d'agence, la requête 1 renvoie `[]` et la requête 3 des 0 :
rattache-les d'abord avec `PUT /api/vehicules/{id}/agence/{idAgence}` (atelier affectations).

Dans la console, avec `spring.jpa.show-sql=true`, on voit le SQL que Hibernate génère à partir du JPQL.
