package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface VehiculeService {

    Vehicule create(Vehicule vehicule);

    List<Vehicule> findAll();

    Vehicule findById(Long id);

    Vehicule update(Long id, Vehicule vehicule);

    void delete(Long id);

    // ---------- Recherches (Atelier Keywords) ----------

    /** Q1 */
    List<Vehicule> findByMarque(String marque);

    /** Q2 */
    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    /** Q3 */
    List<Vehicule> findDisponibles();

    /** Q5 */
    List<Vehicule> findByMarqueContaining(String texte);

    /** Q8 */
    List<Vehicule> findByTarifSuperieurA(BigDecimal tarif);

    /** Q11 */
    List<Vehicule> findDisponiblesByMarque(String marque);

    /** Rattache un véhicule (par ex. un véhicule neuf) à une agence. */
    Vehicule affecterVehicule(Long idVehicule, Long idAgence);

    /** Installe un équipement sur un véhicule. */
    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);

    /** Retire un équipement d'un véhicule. */
    Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);
}