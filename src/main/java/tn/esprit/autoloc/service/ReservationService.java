package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface ReservationService {

    /** Q14 : réservations dont la date de début est postérieure à la date donnée. */
    List<Reservation> findByDateDebutApres(LocalDate date);

    Reservation create(Reservation reservation);

    List<Reservation> findAll();

    Reservation findById(Long id);

    Reservation update(Long id, Reservation reservation);

    void delete(Long id);
}