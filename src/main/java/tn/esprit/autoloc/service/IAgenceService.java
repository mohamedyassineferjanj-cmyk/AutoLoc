package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceService {

    List<Agence> findAll();

    Agence findById(Long id);

    Agence create(Agence agence);

    Agence update(Long id, Agence agence);

    void deleteById(Long id);

    // ----- Atelier Keyword -----

    List<Agence> findByVille(String ville);                 // 4

    List<Agence> findByNomSeTerminantPar(String suffixe);   // 7

    // ----- Atelier JPQL -----

    List<Object[]> countVehiculesByAgence();   // 3
}
