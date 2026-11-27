package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EmployeRepository;
import tn.esprit.autoloc.service.EmployeService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeServiceImpl implements EmployeService {

    private final EmployeRepository employeRepository;
    private final AgenceRepository agenceRepository;

    @Override
    public Employe create(Employe employe) {
        employe.setIdEmploye(null);
        employe.setAgence(resolveAgence(employe.getAgence()));
        return employeRepository.save(employe);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employe> findAll() {
        return employeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Employe findById(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employé", id));
    }

    @Override
    public Employe update(Long id, Employe employe) {
        Employe existant = findById(id);
        existant.setNom(employe.getNom());
        existant.setPrenom(employe.getPrenom());
        existant.setRole(employe.getRole());
        existant.setAgence(resolveAgence(employe.getAgence()));
        return employeRepository.save(existant);
    }

    @Override
    public void delete(Long id) {
        employeRepository.delete(findById(id));
    }

    @Override
    public Employe desaffecterEmploye(Long idEmploye) {
        Employe employe = findById(idEmploye);
        if (employe.getAgence() == null) {
            throw new IllegalStateException("L'employé " + idEmploye + " n'est affecté à aucune agence");
        }
        employe.setAgence(null);
        return employeRepository.save(employe);
    }

    @Override
    public Employe affecterEmploye(Long idEmploye, Long idAgence) {
        Employe employe = findById(idEmploye);
        if (employe.getAgence() != null) {
            throw new IllegalStateException("Déjà affecté : il faut d'abord le désaffecter");
        }
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
        employe.setAgence(agence);
        return employeRepository.save(employe);
    }

    /** L'agence est facultative : un employé peut être créé sans agence. */
    private Agence resolveAgence(Agence agence) {
        if (agence == null || agence.getIdAgence() == null) {
            return null;
        }
        return agenceRepository.findById(agence.getIdAgence())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agence.getIdAgence()));
    }
}
