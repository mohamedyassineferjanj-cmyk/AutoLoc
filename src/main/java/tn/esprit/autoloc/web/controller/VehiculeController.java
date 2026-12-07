package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDto;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    public List<Vehicule> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    public Vehicule findById(@PathVariable("id") Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@RequestBody Vehicule vehicule) {
        return vehiculeService.create(vehicule);
    }

    @PutMapping("/{id}")
    public Vehicule update(@PathVariable("id") Long id, @RequestBody Vehicule vehicule) {
        return vehiculeService.update(id, vehicule);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") Long id) {
        vehiculeService.deleteById(id);
    }

    // PUT /api/vehicules/5/agence/2
    @PutMapping("/{id}/agence/{idAgence}")
    public Vehicule affecterVehicule(@PathVariable("id") Long idVehicule,
                                     @PathVariable("idAgence") Long idAgence) {
        return vehiculeService.affecterVehicule(idVehicule, idAgence);
    }

    // PUT /api/vehicules/5/equipements/1
    @PutMapping("/{id}/equipements/{idEquipement}")
    public Vehicule affecterEquipement(@PathVariable("id") Long idVehicule,
                                       @PathVariable("idEquipement") Long idEquipement) {
        return vehiculeService.affecterEquipement(idVehicule, idEquipement);
    }

    // DELETE /api/vehicules/5/equipements/1
    @DeleteMapping("/{id}/equipements/{idEquipement}")
    public Vehicule desaffecterEquipement(@PathVariable("id") Long idVehicule,
                                          @PathVariable("idEquipement") Long idEquipement) {
        return vehiculeService.desaffecterEquipement(idVehicule, idEquipement);
    }

    // ======================= Atelier Keyword =======================
    // Toutes les recherches sont sous /api/vehicules/recherche/... (paramètres en ?cle=valeur)

    // 1. GET /api/vehicules/recherche/marque?marque=Citroen
    @GetMapping("/recherche/marque")
    public List<Vehicule> findByMarque(@RequestParam("marque") String marque) {
        return vehiculeService.findByMarque(marque);
    }

    // 2. GET /api/vehicules/recherche/categorie?categorie=SUV
    @GetMapping("/recherche/categorie")
    public List<Vehicule> findByCategorie(@RequestParam("categorie") CategorieVehicule categorie) {
        return vehiculeService.findByCategorie(categorie);
    }

    // 3. GET /api/vehicules/recherche/disponibles
    @GetMapping("/recherche/disponibles")
    public List<Vehicule> findDisponibles() {
        return vehiculeService.findDisponibles();
    }

    // 5. GET /api/vehicules/recherche/marque-contient?fragment=eug
    @GetMapping("/recherche/marque-contient")
    public List<Vehicule> findByMarqueContenant(@RequestParam("fragment") String fragment) {
        return vehiculeService.findByMarqueContenant(fragment);
    }

    // 6. GET /api/vehicules/recherche/modele-commence?prefixe=C
    @GetMapping("/recherche/modele-commence")
    public List<Vehicule> findByModeleCommencantPar(@RequestParam("prefixe") String prefixe) {
        return vehiculeService.findByModeleCommencantPar(prefixe);
    }

    // 8. GET /api/vehicules/recherche/tarif-superieur?tarif=100
    @GetMapping("/recherche/tarif-superieur")
    public List<Vehicule> findByTarifSuperieurA(@RequestParam(name = "tarif", defaultValue = "100") BigDecimal tarif) {
        return vehiculeService.findByTarifSuperieurA(tarif);
    }

    // 9. GET /api/vehicules/recherche/tarif-inferieur?tarif=50
    @GetMapping("/recherche/tarif-inferieur")
    public List<Vehicule> findByTarifInferieurA(@RequestParam(name = "tarif", defaultValue = "50") BigDecimal tarif) {
        return vehiculeService.findByTarifInferieurA(tarif);
    }

    // 10. GET /api/vehicules/recherche/tarif-min?tarif=80
    @GetMapping("/recherche/tarif-min")
    public List<Vehicule> findByTarifSuperieurOuEgalA(@RequestParam(name = "tarif", defaultValue = "80") BigDecimal tarif) {
        return vehiculeService.findByTarifSuperieurOuEgalA(tarif);
    }

    // 11. GET /api/vehicules/recherche/disponibles-marque?marque=Peugeot
    @GetMapping("/recherche/disponibles-marque")
    public List<Vehicule> findDisponiblesParMarque(@RequestParam("marque") String marque) {
        return vehiculeService.findDisponiblesParMarque(marque);
    }

    // 12. GET /api/vehicules/recherche/categorie-ou?categorie1=SUV&categorie2=BERLINE
    @GetMapping("/recherche/categorie-ou")
    public List<Vehicule> findByCategorieOu(
            @RequestParam(name = "categorie1", defaultValue = "SUV") CategorieVehicule categorie1,
            @RequestParam(name = "categorie2", defaultValue = "BERLINE") CategorieVehicule categorie2) {
        return vehiculeService.findByCategorieOu(categorie1, categorie2);
    }

    // 13. GET /api/vehicules/recherche/marque-tarif-inferieur?marque=Citroen&tarif=100
    @GetMapping("/recherche/marque-tarif-inferieur")
    public List<Vehicule> findByMarqueEtTarifInferieurA(
            @RequestParam("marque") String marque,
            @RequestParam(name = "tarif", defaultValue = "100") BigDecimal tarif) {
        return vehiculeService.findByMarqueEtTarifInferieurA(marque, tarif);
    }

    // 17. GET /api/vehicules/recherche/disponibles-tarif-croissant
    @GetMapping("/recherche/disponibles-tarif-croissant")
    public List<Vehicule> findDisponiblesTriesParTarifCroissant() {
        return vehiculeService.findDisponiblesTriesParTarifCroissant();
    }

    // 18. GET /api/vehicules/recherche/tarif-decroissant
    @GetMapping("/recherche/tarif-decroissant")
    public List<Vehicule> findAllTriesParTarifDecroissant() {
        return vehiculeService.findAllTriesParTarifDecroissant();
    }

    // ======================= Atelier JPQL =======================

    // 1. GET /api/vehicules/jpql/agence/1
    @GetMapping("/jpql/agence/{idAgence}")
    public List<VehiculeDto> getVehiculesByAgence(@PathVariable("idAgence") Long idAgence) {
        return vehiculeService.getVehiculesByAgence(idAgence);
    }
}