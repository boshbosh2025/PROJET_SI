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
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.service.EmployeService;

import java.util.List;

@RestController
@RequestMapping("/api/employes")
@RequiredArgsConstructor
@Tag(name = "Employés", description = "Gestion des employés et mutations entre agences")
public class EmployeController {

    private final EmployeService employeService;

    @Operation(summary = "Lister tous les employés")
    @ApiResponse(responseCode = "200", description = "Liste des employés")
    @GetMapping
    public List<Employe> getAll() {
        return employeService.findAll();
    }

    @Operation(summary = "Récupérer un employé par son id")
    @ApiResponse(responseCode = "200", description = "Employé trouvé")
    @ApiResponse(responseCode = "404", description = "Employé introuvable", content = @Content)
    @GetMapping("/{id}")
    public Employe getById(@PathVariable Long id) {
        return employeService.findById(id);
    }

    @Operation(summary = "Créer un employé",
            description = "L'agence est facultative : {\"agence\": {\"idAgence\": 1}}.")
    @ApiResponse(responseCode = "201", description = "Employé créé")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    @ApiResponse(responseCode = "404", description = "Agence introuvable", content = @Content)
    @PostMapping
    public ResponseEntity<Employe> create(@Valid @RequestBody Employe employe) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeService.create(employe));
    }

    @Operation(summary = "Modifier un employé")
    @ApiResponse(responseCode = "200", description = "Employé modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    @ApiResponse(responseCode = "404", description = "Employé ou agence introuvable", content = @Content)
    @PutMapping("/{id}")
    public Employe update(@PathVariable Long id, @Valid @RequestBody Employe employe) {
        return employeService.update(id, employe);
    }

    @Operation(summary = "Supprimer un employé")
    @ApiResponse(responseCode = "204", description = "Employé supprimé")
    @ApiResponse(responseCode = "404", description = "Employé introuvable", content = @Content)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        employeService.delete(id);
    }

    // ---------- Mutation d'un employé (@ManyToOne Employe -> Agence) ----------

    @Operation(summary = "Désaffecter un employé de son agence",
            description = "Étape obligatoire avant une mutation : l'employé n'appartient plus à aucune agence.")
    @ApiResponse(responseCode = "200", description = "Employé désaffecté")
    @ApiResponse(responseCode = "404", description = "Employé introuvable", content = @Content)
    @ApiResponse(responseCode = "409", description = "L'employé n'est affecté à aucune agence", content = @Content)
    @PutMapping("/{idEmploye}/desaffecter")
    public Employe desaffecter(@PathVariable Long idEmploye) {
        return employeService.desaffecterEmploye(idEmploye);
    }

    @Operation(summary = "Affecter un employé libre à une agence",
            description = "Refusé si l'employé est déjà affecté : il faut d'abord le désaffecter.")
    @ApiResponse(responseCode = "200", description = "Employé affecté")
    @ApiResponse(responseCode = "404", description = "Employé ou agence introuvable", content = @Content)
    @ApiResponse(responseCode = "409", description = "L'employé est déjà affecté à une agence", content = @Content)
    @PutMapping("/{idEmploye}/affecter/{idAgence}")
    public Employe affecter(@PathVariable Long idEmploye, @PathVariable Long idAgence) {
        return employeService.affecterEmploye(idEmploye, idAgence);
    }
}
