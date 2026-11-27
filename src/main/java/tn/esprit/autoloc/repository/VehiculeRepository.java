package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    boolean existsByImmatriculation(String immatriculation);

    /** Q3 : véhicules ayant un statut donné (ex. DISPONIBLE). */
    List<Vehicule> findByStatut(StatutVehicule statut);

    /** Q1 : véhicules d'une marque précise. */
    List<Vehicule> findByMarque(String marque);

    /** Q2 : véhicules d'une catégorie donnée. */
    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    /** Q5 : véhicules dont la marque contient la chaîne saisie (insensible à la casse). */
    List<Vehicule> findByMarqueContainingIgnoreCase(String marque);

    /** Q8 : véhicules dont le tarif journalier est strictement supérieur au montant donné. */
    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);

    /** Q11 : véhicules d'une marque donnée ET ayant un statut donné. */
    List<Vehicule> findByMarqueAndStatut(String marque, StatutVehicule statut);

    List<Vehicule> findByAgenceIdAgence(Long idAgence);
}