package tn.esprit.autoloc.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeDto;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicule findById(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vehicule introuvable : id = " + id));
    }

    @Override
    public Vehicule create(Vehicule vehicule) {
        vehicule.setIdVehicule(null); // id null -> save() fait un persist (INSERT), jamais un merge
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule update(Long id, Vehicule vehicule) {
        Vehicule existing = findById(id);
        // Seuls les champs simples sont copiés : les associations ne sont pas écrasées
        // (un merge de l'objet reçu viderait par exemple les listes non renseignées).
        existing.setImmatriculation(vehicule.getImmatriculation());
        existing.setMarque(vehicule.getMarque());
        existing.setModele(vehicule.getModele());
        existing.setCategorie(vehicule.getCategorie());
        existing.setTarifJournalier(vehicule.getTarifJournalier());
        existing.setStatut(vehicule.getStatut());
        return existing; // entité gérée : l'UPDATE part au commit (dirty checking)
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new EntityNotFoundException("Vehicule introuvable : id = " + id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    public Vehicule affecterVehicule(Long idVehicule, Long idAgence) {
        Vehicule vehicule = findById(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new EntityNotFoundException("Agence introuvable : id = " + idAgence));
        if (vehicule.getAgence() != null) {
            vehicule.getAgence().getVehicules().remove(vehicule); // quitte l'ancienne agence
        }
        vehicule.setAgence(agence);                // côté propriétaire : écrit agence_id
        agence.getVehicules().add(vehicule);       // côté inverse
        return vehicule;                           // UPDATE vehicule SET agence_id = ? au commit
    }

    @Override
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findById(idVehicule);
        Equipement equipement = findEquipement(idEquipement);
        if (!vehicule.getEquipements().add(equipement)) {   // Set : add() renvoie false si déjà présent
            throw new IllegalStateException("L'équipement " + idEquipement
                    + " est déjà installé sur le véhicule " + idVehicule);
        }
        equipement.getVehicules().add(vehicule);           // côté inverse (mappedBy)
        return vehicule;                                   // INSERT INTO vehicule_equipement au commit
    }

    @Override
    public Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findById(idVehicule);
        Equipement equipement = findEquipement(idEquipement);
        if (!vehicule.getEquipements().remove(equipement)) {
            throw new IllegalStateException("L'équipement " + idEquipement
                    + " n'est pas installé sur le véhicule " + idVehicule);
        }
        equipement.getVehicules().remove(vehicule);
        return vehicule;                                   // DELETE FROM vehicule_equipement au commit
    }

    private Equipement findEquipement(Long idEquipement) {
        return equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new EntityNotFoundException("Equipement introuvable : id = " + idEquipement));
    }

    // ======================= Atelier Keyword =======================
    // Lecture seule : readOnly = true évite au contexte de persistance de surveiller les entités.

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByMarque(String marque) {
        return vehiculeRepository.findByMarque(marque);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByCategorie(CategorieVehicule categorie) {
        return vehiculeRepository.findByCategorie(categorie);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findDisponibles() {
        return vehiculeRepository.findByStatut(StatutVehicule.DISPONIBLE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByMarqueContenant(String fragment) {
        return vehiculeRepository.findByMarqueContainingIgnoreCase(fragment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByModeleCommencantPar(String prefixe) {
        return vehiculeRepository.findByModeleStartingWith(prefixe);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByTarifSuperieurA(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThan(tarif);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByTarifInferieurA(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierLessThan(tarif);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByTarifSuperieurOuEgalA(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThanEqual(tarif);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findDisponiblesParMarque(String marque) {
        return vehiculeRepository.findByMarqueAndStatut(marque, StatutVehicule.DISPONIBLE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByCategorieOu(CategorieVehicule c1, CategorieVehicule c2) {
        return vehiculeRepository.findByCategorieOrCategorie(c1, c2);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByMarqueEtTarifInferieurA(String marque, BigDecimal tarif) {
        return vehiculeRepository.findByMarqueAndTarifJournalierLessThan(marque, tarif);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findDisponiblesTriesParTarifCroissant() {
        return vehiculeRepository.findByStatutOrderByTarifJournalierAsc(StatutVehicule.DISPONIBLE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findAllTriesParTarifDecroissant() {
        return vehiculeRepository.findAllByOrderByTarifJournalierDesc();
    }

    // ======================= Atelier JPQL =======================

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> getVehiculesByAgence(Long idAgence) {
        if (!agenceRepository.existsById(idAgence)) {
            throw new EntityNotFoundException("Agence introuvable : id = " + idAgence); // 404, pas une liste vide
        }
        return vehiculeRepository.getVehiculesByAgence(idAgence);
    }
}