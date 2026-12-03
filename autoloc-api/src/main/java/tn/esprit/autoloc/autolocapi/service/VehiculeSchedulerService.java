package tn.esprit.autoloc.autolocapi.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;
import tn.esprit.autoloc.autolocapi.repository.IVehiculeRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

  private final IReservationRepository reservationRepository;
  private final IVehiculeRepository vehiculeRepository;

  @Scheduled(cron = "0 0 1 * * *")
  @Transactional
  public void terminerLocationsEtLibererVehicules() {
    LocalDate aujourdHui = LocalDate.now();
    List<Reservation> reservations = reservationRepository.findByStatutAndDateFinLessThanEqual(
        StatutReservation.CONFIRMEE, aujourdHui);
    Map<Long, Vehicule> vehiculesTermines = new LinkedHashMap<>();

    reservations.forEach(reservation -> {
      reservation.setStatut(StatutReservation.TERMINEE);
      Vehicule vehicule = reservation.getVehicule();
      if (vehicule != null) {
        vehiculesTermines.put(vehicule.getIdVehicule(), vehicule);
      }
    });
    reservationRepository.saveAll(reservations);

    List<Long> vehiculesLiberes = new ArrayList<>();
    vehiculesTermines.forEach((idVehicule, vehicule) -> {
      boolean autreLocationEnCours = reservationRepository
          .existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThan(
              idVehicule, StatutReservation.CONFIRMEE, aujourdHui, aujourdHui);
      if (!autreLocationEnCours && vehicule.getStatut() == StatutVehicule.LOUE) {
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeRepository.save(vehicule);
        vehiculesLiberes.add(idVehicule);
      }
    });

    log.info("{} location(s) terminée(s); {} véhicule(s) libéré(s).",
        reservations.size(), vehiculesLiberes.size());
  }
}
