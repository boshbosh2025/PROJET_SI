package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.AgenceService;
import tn.esprit.autoloc.service.ReservationService;
import tn.esprit.autoloc.service.VehiculeService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Atelier Keywords : toutes les recherches (méthodes dérivées Spring Data JPA)
 * sont regroupées ici, dans une section Swagger dédiée.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Recherches", description = "Atelier Keywords - recherches par méthodes dérivées Spring Data JPA")
public class RechercheController {

    private final VehiculeService vehiculeService;
    private final AgenceService agenceService;
    private final ReservationService reservationService;

    @Operation(summary = "Q1 - Véhicules d'une marque précise", description = "Ex. : /api/vehicules/marque/Renault")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping("/vehicules/marque/{marque}")
    public List<Vehicule> getByMarque(@PathVariable String marque) {
        return vehiculeService.findByMarque(marque);
    }

    @Operation(summary = "Q2 - Véhicules d'une catégorie", description = "Valeurs : CITADINE, BERLINE, SUV, UTILITAIRE")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping("/vehicules/categorie/{categorie}")
    public List<Vehicule> getByCategorie(@PathVariable CategorieVehicule categorie) {
        return vehiculeService.findByCategorie(categorie);
    }

    @Operation(summary = "Q3 - Véhicules au statut DISPONIBLE")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping("/vehicules/disponibles")
    public List<Vehicule> getDisponibles() {
        return vehiculeService.findDisponibles();
    }

    @Operation(summary = "Q4 - Agences situées dans une ville", description = "Ex. : /api/agences/ville/Sfax")
    @ApiResponse(responseCode = "200", description = "Liste des agences")
    @GetMapping("/agences/ville/{ville}")
    public List<Agence> getAgencesByVille(@PathVariable String ville) {
        return agenceService.findByVille(ville);
    }

    @Operation(summary = "Q5 - Véhicules dont la marque contient une chaîne",
            description = "Ex. : /api/vehicules/recherche?marque=eno trouve Renault (insensible à la casse).")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping("/vehicules/recherche")
    public List<Vehicule> rechercherParMarque(@RequestParam String marque) {
        return vehiculeService.findByMarqueContaining(marque);
    }

    @Operation(summary = "Q8 - Véhicules dont le tarif journalier est supérieur à un montant",
            description = "Par défaut 100 DT : /api/vehicules/tarif-superieur?valeur=100")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping("/vehicules/tarif-superieur")
    public List<Vehicule> getTarifSuperieur(@RequestParam(defaultValue = "100") BigDecimal valeur) {
        return vehiculeService.findByTarifSuperieurA(valeur);
    }

    @Operation(summary = "Q11 - Véhicules DISPONIBLES d'une marque donnée")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping("/vehicules/marque/{marque}/disponibles")
    public List<Vehicule> getDisponiblesByMarque(@PathVariable String marque) {
        return vehiculeService.findDisponiblesByMarque(marque);
    }

    @Operation(summary = "Q14 - Réservations dont la date de début est postérieure à une date",
            description = "Ex. : /api/reservations/debut-apres?date=2026-01-15")
    @ApiResponse(responseCode = "200", description = "Liste des réservations")
    @GetMapping("/reservations/debut-apres")
    public List<Reservation> getDebutApres(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reservationService.findByDateDebutApres(date);
    }
}