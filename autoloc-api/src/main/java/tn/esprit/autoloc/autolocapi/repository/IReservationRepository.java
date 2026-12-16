package tn.esprit.autoloc.autolocapi.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
  List<Reservation> findByStatutAndDateFinLessThan(StatutReservation statut, LocalDate dateFin);

  boolean existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
    Long idVehicule,
    StatutReservation statut,
    LocalDate dateDebut,
    LocalDate dateFin
  );

  List<Reservation> findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
    Long clientId,
    Long vehiculeId,
    LocalDate dateDebut,
    LocalDate dateFin
  );

  @Query("""
    select new tn.esprit.autoloc.autolocapi.web.dto.ClientReservationCountDTO(
      c.idClient, c.nom, c.prenom, count(r)
    )
    from Client c
    left join c.reservations r
    group by c.idClient, c.nom, c.prenom
    order by count(r) desc, c.idClient asc
    """)
  List<tn.esprit.autoloc.autolocapi.web.dto.ClientReservationCountDTO> findTopClientsByReservationCount(
    org.springframework.data.domain.Pageable pageable
  );
}
