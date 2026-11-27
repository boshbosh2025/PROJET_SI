package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Employe;

import java.util.List;

public interface EmployeService {

    Employe create(Employe employe);

    List<Employe> findAll();

    Employe findById(Long id);

    Employe update(Long id, Employe employe);

    void delete(Long id);
    /**mutation d'un employé*/
    /** Retire l'employé de son agence (étape obligatoire avant une mutation). */
    Employe desaffecterEmploye(Long idEmploye);

    /** Affecte un employé libre à une agence. */
    Employe affecterEmploye(Long idEmploye, Long idAgence);
}