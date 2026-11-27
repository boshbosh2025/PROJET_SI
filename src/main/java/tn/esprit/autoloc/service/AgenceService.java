package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface AgenceService {

    /** Q4 : agences situées dans une ville donnée. */
    List<Agence> findByVille(String ville);

    Agence create(Agence agence);

    List<Agence> findAll();

    Agence findById(Long id);

    Agence update(Long id, Agence agence);

    void delete(Long id);
}