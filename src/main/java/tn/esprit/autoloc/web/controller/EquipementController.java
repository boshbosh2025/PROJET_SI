package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.EquipementService;
import tn.esprit.autoloc.service.VehiculeService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Équipements", description = "Gestion des équipements et installation sur les véhicules")
public class EquipementController {

    private final EquipementService equipementService;
    private final VehiculeService vehiculeService;

    // ---------- CRUD ----------

    @Operation(summary = "Lister tous les équipements")
    @ApiResponse(responseCode = "200", description = "Liste des équipements")
    @GetMapping("/equipements")
    public List<Equipement> getAll() {
        return equipementService.findAll();
    }

    @Operation(summary = "Récupérer un équipement par son id")
    @ApiResponse(responseCode = "200", description = "Équipement trouvé")
    @ApiResponse(responseCode = "404", description = "Équipement introuvable", content = @Content)
    @GetMapping("/equipements/{id}")
    public Equipement getById(@PathVariable Long id) {
        return equipementService.findById(id);
    }

    @Operation(summary = "Créer un équipement")
    @ApiResponse(responseCode = "201", description = "Équipement créé")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    @PostMapping("/equipements")
    public ResponseEntity<Equipement> create(@Valid @RequestBody Equipement equipement) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipementService.create(equipement));
    }

    @Operation(summary = "Modifier un équipement")
    @ApiResponse(responseCode = "200", description = "Équipement modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    @ApiResponse(responseCode = "404", description = "Équipement introuvable", content = @Content)
    @PutMapping("/equipements/{id}")
    public Equipement update(@PathVariable Long id, @Valid @RequestBody Equipement equipement) {
        return equipementService.update(id, equipement);
    }

    @Operation(summary = "Supprimer un équipement")
    @ApiResponse(responseCode = "204", description = "Équipement supprimé")
    @ApiResponse(responseCode = "404", description = "Équipement introuvable", content = @Content)
    @DeleteMapping("/equipements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        equipementService.delete(id);
    }

    // ---------- Affectations (@ManyToMany Vehicule <-> Equipement), URLs inchangées ----------

    @Operation(summary = "Installer un équipement sur un véhicule",
            description = "Ex. : un client demande un siège bébé, l'agent l'installe sur le véhicule.")
    @ApiResponse(responseCode = "200", description = "Équipement installé")
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable", content = @Content)
    @ApiResponse(responseCode = "409", description = "Équipement déjà installé sur ce véhicule", content = @Content)
    @PutMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public Vehicule affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return vehiculeService.affecterEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Retirer un équipement d'un véhicule",
            description = "Ex. : l'agent retire le siège bébé au retour du véhicule.")
    @ApiResponse(responseCode = "200", description = "Équipement retiré")
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable", content = @Content)
    @ApiResponse(responseCode = "409", description = "Équipement non installé sur ce véhicule", content = @Content)
    @DeleteMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public Vehicule desaffecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return vehiculeService.desaffecterEquipement(idVehicule, idEquipement);
    }
}