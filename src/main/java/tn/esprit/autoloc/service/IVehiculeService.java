package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDto;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService {

    List<Vehicule> findAll();

    Vehicule findById(Long id);

    Vehicule create(Vehicule vehicule);

    Vehicule update(Long id, Vehicule vehicule);

    void deleteById(Long id);

    // ----- @ManyToOne Vehicule -> Agence -----

    /** Rattache un véhicule à une agence (remplace l'agence précédente s'il en avait une). */
    Vehicule affecterVehicule(Long idVehicule, Long idAgence);

    // ----- @ManyToMany Vehicule <-> Equipement -----

    /** Installe un équipement sur le véhicule (ligne ajoutée dans vehicule_equipement). */
    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);

    /** Retire l'équipement du véhicule (ligne supprimée de vehicule_equipement). */
    Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);

    // ----- Atelier Keyword -----

    List<Vehicule> findByMarque(String marque);                                     // 1

    List<Vehicule> findByCategorie(CategorieVehicule categorie);                    // 2

    List<Vehicule> findDisponibles();                                                // 3

    List<Vehicule> findByMarqueContenant(String fragment);                           // 5

    List<Vehicule> findByModeleCommencantPar(String prefixe);                        // 6

    List<Vehicule> findByTarifSuperieurA(BigDecimal tarif);                          // 8

    List<Vehicule> findByTarifInferieurA(BigDecimal tarif);                          // 9

    List<Vehicule> findByTarifSuperieurOuEgalA(BigDecimal tarif);                    // 10

    List<Vehicule> findDisponiblesParMarque(String marque);                          // 11

    List<Vehicule> findByCategorieOu(CategorieVehicule c1, CategorieVehicule c2);    // 12

    List<Vehicule> findByMarqueEtTarifInferieurA(String marque, BigDecimal tarif);   // 13

    List<Vehicule> findDisponiblesTriesParTarifCroissant();                          // 17

    List<Vehicule> findAllTriesParTarifDecroissant();                                // 18

    // ----- Atelier JPQL -----

    List<VehiculeDto> getVehiculesByAgence(Long idAgence);   // 1
}